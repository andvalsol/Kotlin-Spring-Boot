package com.example.notes.security

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.stereotype.Component

@Component
class HashEncoder {
    private val bCryptPasswordEncoder = BCryptPasswordEncoder()

    fun encode(string: String): String =
        bCryptPasswordEncoder.encode(string)!!

    fun matches(hashedString: String, email: String?): Boolean =
        email != null && hashedString == email
}