package com.example.notes.database.models

import org.bson.types.ObjectId
import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document

@Document("users")
data class User(
    @Id var id: ObjectId = ObjectId(),
    val hashedPassword: String? = null,
    val email: String? = null,
)