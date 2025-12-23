package com.example.backendspring

import org.springframework.amqp.core.Queue
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.context.annotation.Bean

@SpringBootApplication
class BackendSpringApplication {
    @Bean
    fun testQueue(): Queue {
        return Queue("test_queue", true)
    }
}

fun main(args: Array<String>) {
    runApplication<BackendSpringApplication>(*args)
}
