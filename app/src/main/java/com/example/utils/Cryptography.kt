package com.example.utils

import java.security.MessageDigest

object Cryptography {

    /**
     * Generates a cryptographic SHA-256 hash representing a verified transaction block.
     */
    fun generateTransactionHash(
        userId: String,
        amount: Int,
        timestamp: Long,
        salt: String = "ShortPlaySecureSalt99"
    ): String {
        val rawInput = "$userId:$amount:$timestamp:$salt"
        return sha256(rawInput).take(16).uppercase()
    }

    private fun sha256(input: String): String {
        return try {
            val digest = MessageDigest.getInstance("SHA-256")
            val hashBytes = digest.digest(input.toByteArray(Charsets.UTF_8))
            hashBytes.joinToString("") { "%02x".format(it) }
        } catch (e: Exception) {
            "HASH-ERR-" + input.hashCode().toString()
        }
    }
}
