package com.example.notes.database.repositories

import com.example.notes.database.models.RefreshToken
import org.springframework.data.mongodb.repository.MongoRepository

interface RefreshTokenRepository: MongoRepository<RefreshToken, String> {
    fun findByUserIdAndHashedToken(userId: String, hashedToken: String): RefreshToken?
    fun deleteTokenByUserIdAndHashedToken(userId: String, hashedToken: String)
}