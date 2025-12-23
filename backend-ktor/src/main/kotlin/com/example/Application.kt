package com.example

import io.ktor.client.*
import io.ktor.client.engine.cio.CIO as ClientCIO
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.*
import io.ktor.server.cio.CIO as ServerCIO
import io.ktor.server.engine.*
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation as ServerContentNegotiation
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation as ClientContentNegotiation
import io.vertx.core.Vertx
import io.vertx.core.buffer.Buffer
import io.vertx.core.json.JsonObject
import io.vertx.kotlin.coroutines.await
import io.vertx.pgclient.PgConnectOptions
import io.vertx.pgclient.PgPool
import io.vertx.rabbitmq.RabbitMQClient
import io.vertx.rabbitmq.RabbitMQOptions
import io.vertx.sqlclient.PoolOptions
import io.vertx.sqlclient.Tuple
import com.rabbitmq.client.AMQP
import kotlinx.serialization.Serializable
import org.slf4j.LoggerFactory
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Serializable
data class ExecuteResponse(
    val status: String,
    val source: String,
    val start_time: String,
    val end_time: String,
    val duration_ms: Long
)

val appLogger = LoggerFactory.getLogger("APP_LOG")

fun main() {
    val port = System.getenv("PORT")?.toInt() ?: 8080
    
    embeddedServer(ServerCIO, port = port) {
        module()
    }.start(wait = true)
}

fun Application.module() {
    install(ServerContentNegotiation) {
        json()
    }

    val mockApiPort = System.getenv("MOCK_API_PORT") ?: "8080"
    val dbHost = System.getenv("DB_HOST") ?: "postgres"
    val dbUser = System.getenv("POSTGRES_USER") ?: "user"
    val dbPassword = System.getenv("POSTGRES_PASSWORD") ?: "password"
    val dbName = System.getenv("POSTGRES_DB") ?: "hiload_db"
    val rabbitHost = System.getenv("RABBITMQ_HOST") ?: "rabbitmq"
    val rabbitUser = System.getenv("RABBITMQ_USER") ?: "user"
    val rabbitPass = System.getenv("RABBITMQ_PASSWORD") ?: "password"

    val vertx = Vertx.vertx()

    // Vert.x Postgres Client
    val connectOptions = PgConnectOptions()
        .setPort(5432)
        .setHost(dbHost)
        .setDatabase(dbName)
        .setUser(dbUser)
        .setPassword(dbPassword)

    val poolOptions = PoolOptions()
        .setMaxSize(50)

    val pgPool = PgPool.pool(vertx, connectOptions, poolOptions)

    // Vert.x RabbitMQ Client
    val rabbitOptions = RabbitMQOptions()
        .setHost(rabbitHost)
        .setUser(rabbitUser)
        .setPassword(rabbitPass)
        .setPort(5672)

    val rabbitClient = RabbitMQClient.create(vertx, rabbitOptions)
    
    rabbitClient.start().onSuccess {
        rabbitClient.queueDeclare("test_queue", true, false, false)
        log.info("RabbitMQ Client started and queue declared")
    }.onFailure {
        log.error("Failed to start RabbitMQ Client: ${it.message}")
    }

    val client = HttpClient(ClientCIO) {
        install(ClientContentNegotiation) {
            json()
        }
    }

    environment.monitor.subscribe(ApplicationStopped) {
        rabbitClient.stop()
        pgPool.close()
        client.close()
        vertx.close()
    }

    routing {
        get("/execute") {
            val startTime = System.currentTimeMillis()
            val startDateTime = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)

            // 1. HTTP Request to Mock API (Suspend)
            try {
                client.get("http://mock-api:$mockApiPort/slow-rpc?delay=2000").bodyAsText()
            } catch (e: Exception) {
                log.error("Mock API call failed: ${e.message}")
            }

            // 2. Database (Vert.x SQL Client - Async)
            try {
                pgPool.preparedQuery("INSERT INTO logs (message, created_at) VALUES ($1, CURRENT_TIMESTAMP)")
                    .execute(Tuple.of("Ktor Coroutines request"))
                    .await()
            } catch (e: Exception) {
                log.error("DB insert failed: ${e.message}")
            }

            // 3. RabbitMQ (Vert.x RabbitMQ Client - Async)
            try {
                rabbitClient.basicPublish("", "test_queue", AMQP.BasicProperties.Builder().build(), Buffer.buffer("Hello from Ktor"))
                    .await()
            } catch (e: Exception) {
                log.error("RabbitMQ send failed: ${e.message}")
            }

            // 4. File I/O (Async through Logback)
            try {
                appLogger.info("${LocalDateTime.now()}")
            } catch (e: Exception) {
                log.error("Logging failed: ${e.message}")
            }

            val endTime = System.currentTimeMillis()
            val durationMs = endTime - startTime
            val endDateTime = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)

            call.respond(
                ExecuteResponse(
                    status = "ok",
                    source = "ktor-coroutines",
                    start_time = startDateTime,
                    end_time = endDateTime,
                    duration_ms = durationMs
                )
            )
        }
    }
}
