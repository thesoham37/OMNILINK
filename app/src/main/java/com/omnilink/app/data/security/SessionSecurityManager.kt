package com.omnilink.app.data.security

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import java.util.concurrent.ConcurrentHashMap
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * Pure Kotlin session security utilities for SHA-256 device fingerprinting,
 * CSPRNG pairing codes, TTL expiration checks, HMAC signing, and token revocation.
 */
class SessionSecurityManager(
    private val timeProvider: () -> Long = { System.currentTimeMillis() }
) {
    private val random = SecureRandom()
    private val revokedTokens = ConcurrentHashMap.newKeySet<String>()
    private val usedNonces = ConcurrentHashMap.newKeySet<String>()

    fun sha256Hex(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun computeDeviceFingerprint(
        deviceId: String,
        hardwareAddress: String,
        publicKeyMaterial: String = ""
    ): String {
        val canonical = "${deviceId.trim()}|${hardwareAddress.trim().uppercase()}|$publicKeyMaterial"
        val full = sha256Hex(canonical)
        return full.chunked(4).take(8).joinToString(":").uppercase()
    }

    fun generatePairingCode(digits: Int = 6): String {
        val length = digits.coerceIn(4, 10)
        return buildString(length) {
            repeat(length) {
                append(random.nextInt(10))
            }
        }
    }

    fun generateSessionToken(byteLength: Int = 32): String {
        val bytes = ByteArray(byteLength.coerceAtLeast(16))
        random.nextBytes(bytes)
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    }

    fun signPayload(payload: String, secretKey: String): String {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(secretKey.toByteArray(Charsets.UTF_8), "HmacSHA256"))
        val raw = mac.doFinal(payload.toByteArray(Charsets.UTF_8))
        return Base64.getUrlEncoder().withoutPadding().encodeToString(raw)
    }

    fun verifySignature(payload: String, signature: String, secretKey: String): Boolean {
        val expected = signPayload(payload, secretKey)
        return MessageDigest.isEqual(
            expected.toByteArray(Charsets.UTF_8),
            signature.toByteArray(Charsets.UTF_8)
        )
    }

    fun isExpired(expiresAtEpochMs: Long, nowEpochMs: Long = timeProvider()): Boolean =
        nowEpochMs >= expiresAtEpochMs

    fun registerNonce(nonce: String): Boolean {
        if (nonce.isBlank()) return false
        return usedNonces.add(nonce)
    }

    fun revokeToken(token: String) {
        if (token.isNotBlank()) {
            revokedTokens.add(token)
        }
    }

    fun isTokenRevoked(token: String): Boolean = token in revokedTokens

    fun clearRevocations() {
        revokedTokens.clear()
        usedNonces.clear()
    }

    companion object {
        const val DEFAULT_PAIR_TTL_MS: Long = 5 * 60 * 1_000L
    }
}
