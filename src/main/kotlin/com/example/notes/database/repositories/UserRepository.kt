package com.example.notes.database.repositories

import com.example.notes.database.models.User
import org.bson.types.ObjectId
import org.springframework.data.mongodb.repository.MongoRepository

interface UserRepository: MongoRepository<User, ObjectId> {
    fun findByUsername(username: String): User?
    fun findByEmail(email: String): User?
}