package com.example.data

import java.security.MessageDigest
import java.security.SecureRandom

object CreatorPinSecurity {
    private val secureRandom = SecureRandom()

    fun isValidPin(pin: String): Boolean =
        pin.length in 4..6 && pin.all { it.isDigit() }

    fun generateSaltHex(byteCount: Int = 16): String {
        val bytes = ByteArray(byteCount)
        secureRandom.nextBytes(bytes)
        return bytes.toHex()
    }

    fun hashPin(pin: String, saltHex: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val input = "$saltHex:$pin".toByteArray(Charsets.UTF_8)
        return digest.digest(input).toHex()
    }

    fun verifyPin(pin: String, saltHex: String, expectedHashHex: String): Boolean {
        if (saltHex.isBlank() || expectedHashHex.isBlank() || !isValidPin(pin)) return false
        val actual = hashPin(pin, saltHex).toByteArray(Charsets.UTF_8)
        val expected = expectedHashHex.toByteArray(Charsets.UTF_8)
        return MessageDigest.isEqual(actual, expected)
    }

    private fun ByteArray.toHex(): String =
        joinToString("") { "%02x".format(it) }
}
