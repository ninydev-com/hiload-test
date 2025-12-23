package main

import (
	"fmt"
	"log"
	"net/http"
	"os"
	"strconv"
	"time"
)

func slowRpcHandler(w http.ResponseWriter, r *http.Request) {
	delayStr := r.URL.Query().Get("delay")
	delayMs := 5000 // default

	if delayStr != "" {
		if val, err := strconv.Atoi(delayStr); err == nil {
			delayMs = val
		}
	}

	time.Sleep(time.Duration(delayMs) * time.Millisecond)
	fmt.Fprintf(w, "OK: delayed by %dms\n", delayMs)
}

func main() {
	port := os.Getenv("MOCK_API_PORT")
	if port == "" {
		port = "8080"
	}

	mux := http.NewServeMux()
	mux.HandleFunc("/slow-rpc", slowRpcHandler)

	server := &http.Server{
		Addr:         ":" + port,
		Handler:      mux,
		ReadTimeout:  5 * time.Second,
		WriteTimeout: 30 * time.Second, // Should be more than max delay
		IdleTimeout:  120 * time.Second,
	}

	log.Printf("Starting Mock API server on port %s", port)
	if err := server.ListenAndServe(); err != nil {
		log.Fatalf("Server failed: %s", err)
	}
}
