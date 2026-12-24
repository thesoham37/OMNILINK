package com.omnilink.app.data.connectivity

import com.omnilink.app.data.security.SessionSecurityManager
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.UUID

data class DesktopQrPayload(
    val version: Int,
    val sessionId: String,
    val host: String,
    val port: Int,
    val computerName: String,
    val osType: String,
    val pubKeyFingerprint: String,
    val expiresAtEpochMs: Long,
    val capabilities: List<String>,
    val nonce: String,
    val signature: String
)

sealed class DesktopQrParseResult {
    data class Valid(val payload: DesktopQrPayload) : DesktopQrParseResult()
    data class Expired(val payload: DesktopQrPayload, val reason: String) : DesktopQrParseResult()
    data class Invalid(val reason: String) : DesktopQrParseResult()
}

/**
 * Pure Kotlin encoder/decoder for `omnilink://pair?...` desktop companion QR codes.
 */
class DesktopQrProtocol(
    private val securityManager: SessionSecurityManager = SessionSecurityManager(),
    private val timeProvider: () -> Long = { System.currentTimeMillis() }
) {
    fun createPairingPayload(
        computerName: String,
        osType: String,
        host: String = "192.168.1.100",
        port: Int = 8443,
        capabilities: List<String> = listOf("clipboard_sync", "file_share", "monitoring"),
        ttlMs: Long = SessionSecurityManager.DEFAULT_PAIR_TTL_MS,
        signingSecret: String = DEFAULT_LOCAL_SIGNING_CONTEXT
    ): DesktopQrPayload {
        val now = timeProvider()
        val sessionId = "desk-${UUID.randomUUID().toString().take(8)}"
        val nonce = securityManager.generateSessionToken(12)
        val fingerprint = securityManager.computeDeviceFingerprint(sessionId, "$host:$port", computerName)
        val unsigned = canonicalString(
            version = PROTOCOL_VERSION,
            sessionId = sessionId,
            host = host,
            port = port,
            computerName = computerName,
            osType = osType,
            fingerprint = fingerprint,
            expiresAt = now + ttlMs,
            capabilities = capabilities,
            nonce = nonce
        )
        val signature = securityManager.signPayload(unsigned, signingSecret)
        return DesktopQrPayload(
            version = PROTOCOL_VERSION,
            sessionId = sessionId,
            host = host,
            port = port,
            computerName = computerName,
            osType = osType,
            pubKeyFingerprint = fingerprint,
            expiresAtEpochMs = now + ttlMs,
            capabilities = capabilities,
            nonce = nonce,
            signature = signature
        )
    }

    fun encode(payload: DesktopQrPayload): String {
        val params = linkedMapOf(
            "v" to payload.version.toString(),
            "sid" to payload.sessionId,
            "host" to payload.host,
            "port" to payload.port.toString(),
            "name" to payload.computerName,
            "os" to payload.osType,
            "fp" to payload.pubKeyFingerprint,
            "exp" to payload.expiresAtEpochMs.toString(),
            "caps" to payload.capabilities.joinToString(","),
            "nonce" to payload.nonce,
            "sig" to payload.signature
        )
        val query = params.entries.joinToString("&") { (k, v) ->
            "${enc(k)}=${enc(v)}"
        }
        return "$SCHEME://$AUTHORITY?$query"
    }

    fun decode(
        rawUri: String,
        signingSecret: String? = DEFAULT_LOCAL_SIGNING_CONTEXT,
        nowEpochMs: Long = timeProvider()
    ): DesktopQrParseResult {
        val trimmed = rawUri.trim()
        val prefix = "$SCHEME://$AUTHORITY?"
        if (!trimmed.startsWith(prefix)) {
            return DesktopQrParseResult.Invalid("URI must start with $prefix")
        }

        val queryPart = trimmed.removePrefix(prefix)
        if (queryPart.isBlank()) {
            return DesktopQrParseResult.Invalid("QR pairing URI has no parameters.")
        }

        val params = mutableMapOf<String, String>()
        for (pair in queryPart.split("&")) {
            val idx = pair.indexOf('=')
            if (idx <= 0) continue
            val key = dec(pair.substring(0, idx))
            val value = dec(pair.substring(idx + 1))
            params[key] = value
        }

        val version = params["v"]?.toIntOrNull()
            ?: return DesktopQrParseResult.Invalid("Missing or invalid protocol version.")
        if (version != PROTOCOL_VERSION) {
            return DesktopQrParseResult.Invalid("Unsupported QR protocol version: $version.")
        }

        val sessionId = params["sid"]?.takeIf { it.isNotBlank() }
            ?: return DesktopQrParseResult.Invalid("Missing session ID.")
        val host = params["host"]?.takeIf { it.isNotBlank() }
            ?: return DesktopQrParseResult.Invalid("Missing host address.")
        val port = params["port"]?.toIntOrNull()?.takeIf { it in 1..65535 }
            ?: return DesktopQrParseResult.Invalid("Missing or invalid port.")
        val computerName = params["name"]?.takeIf { it.isNotBlank() }
            ?: return DesktopQrParseResult.Invalid("Missing computer name.")
        val osType = params["os"]?.takeIf { it.isNotBlank() } ?: "Unknown OS"
        val fingerprint = params["fp"]?.takeIf { it.isNotBlank() }
            ?: return DesktopQrParseResult.Invalid("Missing public key fingerprint.")
        val expiresAt = params["exp"]?.toLongOrNull()
            ?: return DesktopQrParseResult.Invalid("Missing or invalid expiration timestamp.")
        val caps = params["caps"]
            ?.split(",")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?: emptyList()
        val nonce = params["nonce"]?.takeIf { it.isNotBlank() }
            ?: return DesktopQrParseResult.Invalid("Missing replay-protection nonce.")
        val signature = params["sig"]?.takeIf { it.isNotBlank() }
            ?: return DesktopQrParseResult.Invalid("Missing HMAC signature.")

        val payload = DesktopQrPayload(
            version = version,
            sessionId = sessionId,
            host = host,
            port = port,
            computerName = computerName,
            osType = osType,
            pubKeyFingerprint = fingerprint,
            expiresAtEpochMs = expiresAt,
            capabilities = caps,
            nonce = nonce,
            signature = signature
        )

        if (signingSecret != null) {
            val unsigned = canonicalString(
                version, sessionId, host, port, computerName, osType, fingerprint, expiresAt, caps, nonce
            )
            if (!securityManager.verifySignature(unsigned, signature, signingSecret)) {
                return DesktopQrParseResult.Invalid("QR signature verification failed.")
            }
        }

        if (securityManager.isExpired(expiresAt, nowEpochMs)) {
            return DesktopQrParseResult.Expired(payload, "QR pairing code expired.")
        }

        return DesktopQrParseResult.Valid(payload)
    }

    private fun canonicalString(
        version: Int,
        sessionId: String,
        host: String,
        port: Int,
        computerName: String,
        osType: String,
        fingerprint: String,
        expiresAt: Long,
        capabilities: List<String>,
        nonce: String
    ): String = listOf(
        version.toString(),
        sessionId,
        host,
        port.toString(),
        computerName,
        osType,
        fingerprint,
        expiresAt.toString(),
        capabilities.joinToString(","),
        nonce
    ).joinToString("|")

    private fun enc(value: String): String =
        URLEncoder.encode(value, StandardCharsets.UTF_8.name())

    private fun dec(value: String): String =
        URLDecoder.decode(value, StandardCharsets.UTF_8.name())

    companion object {
        const val SCHEME = "omnilink"
        const val AUTHORITY = "pair"
        const val PROTOCOL_VERSION = 1
        const val DEFAULT_LOCAL_SIGNING_CONTEXT = "omnilink-local-companion-v1"
    }
}
