package main

import (
	"context"
	"database/sql"
	"encoding/json"
	"fmt"
	"log"
	"net/http"
	"os"
	"path/filepath"
	"time"

	_ "github.com/lib/pq"
	amqp "github.com/rabbitmq/amqp091-go"
)

type ExecuteResponse struct {
	Status     string `json:"status"`
	Source     string `json:"source"`
	StartTime  string `json:"start_time"`
	EndTime    string `json:"end_time"`
	DurationMs int64  `json:"duration_ms"`
}

var (
	db          *sql.DB
	rabbitConn  *amqp.Connection
	rabbitChan  *amqp.Channel
	mockApiPort string
)

func main() {
	var err error

	// Env vars
	dbHost := os.Getenv("DB_HOST")
	dbUser := os.Getenv("POSTGRES_USER")
	dbPass := os.Getenv("POSTGRES_PASSWORD")
	dbName := os.Getenv("POSTGRES_DB")
	rabbitHost := os.Getenv("RABBITMQ_HOST")
	rabbitUser := os.Getenv("RABBITMQ_USER")
	rabbitPass := os.Getenv("RABBITMQ_PASSWORD")
	mockApiPort = os.Getenv("MOCK_API_PORT")

	// Database Init
	connStr := fmt.Sprintf("host=%s user=%s password=%s dbname=%s sslmode=disable", dbHost, dbUser, dbPass, dbName)
	db, err = sql.Open("postgres", connStr)
	if err != nil {
		log.Fatal(err)
	}
	db.SetMaxOpenConns(50)

	// RabbitMQ Init
	rabbitUrl := fmt.Sprintf("amqp://%s:%s@%s:5672/", rabbitUser, rabbitPass, rabbitHost)
	for i := 0; i < 10; i++ {
		rabbitConn, err = amqp.Dial(rabbitUrl)
		if err == nil {
			break
		}
		log.Printf("Failed to connect to RabbitMQ, retrying in 2s... (%d/10)", i+1)
		time.Sleep(2 * time.Second)
	}
	if err != nil {
		log.Fatal(err)
	}
	defer rabbitConn.Close()

	rabbitChan, err = rabbitConn.Channel()
	if err != nil {
		log.Fatal(err)
	}
	defer rabbitChan.Close()

	_, err = rabbitChan.QueueDeclare("test_queue", true, false, false, false, nil)
	if err != nil {
		log.Fatal(err)
	}

	http.HandleFunc("/execute", executeHandler)

	port := os.Getenv("PORT")
	if port == "" {
		port = "8080"
	}
	log.Printf("Go backend starting on port %s", port)
	if err := http.ListenAndServe(":"+port, nil); err != nil {
		log.Fatal(err)
	}
}

func executeHandler(w http.ResponseWriter, r *http.Request) {
	startTime := time.Now()

	// 1. HTTP Request to Mock API
	client := &http.Client{Timeout: 10 * time.Second}
	resp, err := client.Get(fmt.Sprintf("http://mock-api:%s/slow-rpc?delay=2000", mockApiPort))
	if err == nil {
		resp.Body.Close()
	}

	// 2. Database: insert log
	_, _ = db.Exec("INSERT INTO logs (message, created_at) VALUES ($1, $2)", "Go request", time.Now())

	// 3. RabbitMQ: send message
	_ = rabbitChan.PublishWithContext(context.Background(), "", "test_queue", false, false, amqp.Publishing{
		ContentType: "text/plain",
		Body:        []byte("Hello from Go"),
	})

	// 4. File: append to logs/app.log
	logPath := filepath.Join("logs", "app.log")
	_ = os.MkdirAll("logs", 0777)
	f, err := os.OpenFile(logPath, os.O_APPEND|os.O_CREATE|os.O_WRONLY, 0644)
	if err == nil {
		fmt.Fprintf(f, "%s\n", time.Now().Format(time.RFC3339))
		f.Close()
	}

	endTime := time.Now()
	durationMs := endTime.Sub(startTime).Milliseconds()

	response := ExecuteResponse{
		Status:     "ok",
		Source:     "go-std-http",
		StartTime:  startTime.Format(time.RFC3339Nano),
		EndTime:    endTime.Format(time.RFC3339Nano),
		DurationMs: durationMs,
	}

	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(response)
}
