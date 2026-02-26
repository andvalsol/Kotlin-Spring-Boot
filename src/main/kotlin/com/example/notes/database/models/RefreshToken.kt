package com.example.notes.database.models

import org.bson.types.ObjectId
import org.springframework.data.mongodb.core.index.Indexed
import org.springframework.data.mongodb.core.mapping.Document
import java.time.Instant

@Document(collection = "refresh_tokens")
data class RefreshToken(
    val hashedToken: String,
    val userId: ObjectId,
    @Indexed(expireAfter = "0s") // This will automatically delete expired refresh tokens
    val expiresAt: Instant,
    val createdAt: Instant = Instant.now(),
)