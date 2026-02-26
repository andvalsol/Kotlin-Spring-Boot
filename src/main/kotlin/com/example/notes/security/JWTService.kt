package com.example.notes.security

import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import java.util.Date

@Service // This annotation under the hood is the same as the @Component, however, makes it more concise of what we're dealing with
class JWTService(
    @Value($$"${jwt_secret}") private val secretString: String,
) {
    private val secretKey = Keys.hmacShaKeyFor(secretString.toByteArray())

    private val accessTokenValidityInMs: Long = 15 * 60 * 1000 // 15 min
    val refreshTokenValidityInMs: Long = 14 * 24 * 60 * 60 * 1000 // 14 days

    fun generateAccessToken(userId: String): String =
        generateToken(userId, "access", accessTokenValidityInMs)

    fun generateRefreshToken(userId: String): String =
        generateToken(userId, "refresh", refreshTokenValidityInMs)

    fun validateAccessToken(token: String): Boolean {
        val claims = parseAllClaims(token) ?: return false
        val tokenType = claims["type"] as? String ?: return false
        return tokenType == "access"
    }

    fun validateRefreshToken(token: String): Boolean {
        val claims = parseAllClaims(token) ?: return false
        val tokenType = claims["type"] as? String ?: return false
        return tokenType == "refresh"
    }

    fun getUserIdFromToken(token: String): String {
        val claims = parseAllClaims(token) ?: throw Exception("Invalid JWT token")
        return claims.subject
    }

    private fun parseAllClaims(token: String): Claims? {
        val rawToken = token.replace("Bearer ", "")
        return try {
            Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(rawToken)
                .payload
        } catch (_: Exception) {
            null
        }
    }

    private fun generateToken(userId: String, type: String, expire: Long) =
        Jwts.builder()
            .subject(userId)
            .claim("type", type)
            .issuedAt(Date())
            .expiration(Date(Date().time + expire))
            .signWith(secretKey, Jwts.SIG.HS256)
            .compact()
}