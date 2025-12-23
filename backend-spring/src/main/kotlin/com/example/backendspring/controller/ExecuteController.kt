package com.example.backendspring.controller

import com.example.backendspring.entity.Log
import com.example.backendspring.repository.LogRepository
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.client.RestClient
import java.nio.file.Files
import java.nio.file.Paths
import java.nio.file.StandardOpenOption
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@RestController
class ExecuteController(
    private val logRepository: LogRepository,
    private val rabbitTemplate: RabbitTemplate,
    @Value("\${mock.api.url}") private val mockApiUrl: String
) {
    private val restClient = RestClient.create()

    @GetMapping("/execute")
    fun execute(): ResponseEntity<Map<String, Any>> {
        val startTime = System.currentTimeMillis()
        val startDateTime = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        
        // 1. HTTP Request to Mock API using RestClient
        try {
            restClient.get()
                .uri(mockApiUrl)
                .retrieve()
                .toBodilessEntity()
        } catch (e: Exception) {
            // Log error or ignore for load test
        }

        // 2. Database: insert log via JPA
        try {
            logRepository.save(Log(message = "Spring Virtual Threads request"))
        } catch (e: Exception) {
        }

        // 3. RabbitMQ: send message using RabbitTemplate
        try {
            rabbitTemplate.convertAndSend("test_queue", "Hello from Spring")
        } catch (e: Exception) {
        }

        // 4. File: write to logs/app.log using java.nio.file.Files
        try {
            val logDir = Paths.get("logs")
            if (!Files.exists(logDir)) {
                Files.createDirectories(logDir)
            }
            val logFile = logDir.resolve("app.log")
            val timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
            Files.write(
                logFile,
                (timestamp + System.lineSeparator()).toByteArray(),
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
            )
        } catch (e: Exception) {
        }

        val endTime = System.currentTimeMillis()
        val durationMs = endTime - startTime
        val endDateTime = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)

        return ResponseEntity.ok(
            mapOf(
                "status" to "ok",
                "source" to "spring-boot-3-virtual-threads",
                "start_time" to startDateTime,
                "end_time" to endDateTime,
                "duration_ms" to durationMs
            )
        )
    }
}
