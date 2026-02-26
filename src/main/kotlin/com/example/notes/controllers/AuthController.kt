package com.example.notes.controllers

import com.example.notes.database.models.RefreshToken
import com.example.notes.security.AuthService
import com.example.notes.security.TokenPair
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController


data class AuthRequest(
    val email: String,
    val password: String
)

data class RefreshRequest(
    val refreshToken: String,
)

@RestController
@RequestMapping(path = ["/auth"])
class AuthController(
    private val authService: AuthService,
) {
    @PostMapping(path = ["/register"])
    fun register(
        @RequestBody request: AuthRequest
    ) {
        authService.register(request.email, request.password)
    }

    @PostMapping(path = ["/login"])
    fun login(
        @RequestBody request: AuthRequest
    ): TokenPair {
        return authService.login(request.email, request.password)
    }

    @PostMapping(path = ["/refresh"])
    fun refresh(
        @RequestBody request: RefreshRequest
    ): TokenPair {
        return authService.refresh(request.refreshToken)
    }
}