package com.example.backendspring.entity

import jakarta.persistence.*
import java.time.OffsetDateTime

@Entity
@Table(name = "logs")
class Log(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(nullable = false)
    val message: String,

    @Column(name = "created_at", nullable = false)
    val createdAt: OffsetDateTime = OffsetDateTime.now()
)
