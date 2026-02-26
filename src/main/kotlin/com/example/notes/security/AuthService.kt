package com.example.notes.security

import com.example.notes.database.models.RefreshToken
import com.example.notes.database.models.User
import com.example.notes.database.repositories.RefreshTokenRepository
import com.example.notes.database.repositories.UserRepository
import org.bson.types.ObjectId
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.security.MessageDigest
import java.util.Base64
import java.time.Instant

data class TokenPair(
    val accessToken: String,
    val refreshToken: String
)

@Service
class AuthService(
    private val jwtService: JWTService,
    private val userRepository: UserRepository,
    private val hashEncoder: HashEncoder,
    private val refreshTokenRepository: RefreshTokenRepository
) {
    fun register(email: String, password: String): User {
        return userRepository.save(
            User(
                email = email,
                hashedPassword = hashEncoder.encode(password),
            )
        )
    }

    fun login(email: String, password: String): TokenPair {
        val user = userRepository.findByEmail(email) ?: throw BadCredentialsException("Invalid credentials")
        if (!hashEncoder.matches(password, user.hashedPassword))
            throw BadCredentialsException("Invalid credentials")

        // User credentials are valid by now
        val newAccessToken = jwtService.generateAccessToken(user.id.toHexString())
        val newRefreshToken = jwtService.generateRefreshToken(user.id.toHexString())
        storeRefreshToken(user.id, newRefreshToken)

        return TokenPair(
            accessToken = newAccessToken,
            refreshToken = newRefreshToken
        )
    }

    @Transactional
    fun refresh(refreshToken: String): TokenPair {
        if (!jwtService.validateRefreshToken(refreshToken))
            throw IllegalArgumentException("Invalid refresh token")

        val userId = jwtService.getUserIdFromToken(refreshToken)
        val user = userRepository.findById(ObjectId(userId)).orElseThrow { Exception("User not found") }
        val hashedToken = hashToken(refreshToken)
        with(refreshTokenRepository) {
            findByUserIdAndHashedToken(user.id.toHexString(), hashedToken) ?: throw IllegalArgumentException("Invalid credentials")
            deleteTokenByUserIdAndHashedToken(user.id.toHexString(), hashedToken)
        }
        val newAccessToken = jwtService.generateRefreshToken(user.id.toHexString())
        val newRefreshToken = jwtService.generateRefreshToken(user.id.toHexString())
        storeRefreshToken(user.id, newRefreshToken)

        return TokenPair(
            accessToken = newAccessToken,
            refreshToken = newRefreshToken
        )
    }

    private fun storeRefreshToken(userId: ObjectId, rawRefreshToken: String) {
        val hashedRefreshToken = hashToken(rawRefreshToken)
        val expiresAt = Instant.now().plusMillis(jwtService.refreshTokenValidityInMs)
        refreshTokenRepository.save(
            RefreshToken(
                userId = userId,
                expiresAt = expiresAt,
                hashedToken = hashedRefreshToken
            )
        )
    }

    private fun hashToken(token: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(token.toByteArray())
        return Base64.getEncoder().encodeToString(hash)
    }
}