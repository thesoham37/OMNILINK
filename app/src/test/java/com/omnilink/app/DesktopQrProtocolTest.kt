package com.omnilink.app

import com.omnilink.app.data.connectivity.DesktopQrParseResult
import com.omnilink.app.data.connectivity.DesktopQrProtocol
import com.omnilink.app.data.security.SessionSecurityManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DesktopQrProtocolTest {

    @Test
    fun encodeDecode_roundTripProducesValidPayload() {
        var now = 1_700_000_000_000L
        val security = SessionSecurityManager(timeProvider = { now })
        val protocol = DesktopQrProtocol(securityManager = security, timeProvider = { now })

        val created = protocol.createPairingPayload(
            computerName = "ASUS ROG Studio PC",
            osType = "Windows 11 Pro",
            host = "192.168.1.42",
            port = 8443,
            capabilities = listOf("clipboard_sync", "file_share", "remote_lock"),
            ttlMs = 300_000L,
            signingSecret = "unit-test-secret"
        )
        val encoded = protocol.encode(created)
        assertTrue(encoded.startsWith("omnilink://pair?"))

        now += 60_000L
        val result = protocol.decode(encoded, signingSecret = "unit-test-secret", nowEpochMs = now)
        assertTrue("Expected Valid result, got $result", result is DesktopQrParseResult.Valid)

        val decoded = (result as DesktopQrParseResult.Valid).payload
        assertEquals(created.version, decoded.version)
        assertEquals(created.sessionId, decoded.sessionId)
        assertEquals(created.host, decoded.host)
        assertEquals(created.port, decoded.port)
        assertEquals(created.computerName, decoded.computerName)
        assertEquals(created.osType, decoded.osType)
        assertEquals(created.pubKeyFingerprint, decoded.pubKeyFingerprint)
        assertEquals(created.expiresAtEpochMs, decoded.expiresAtEpochMs)
        assertEquals(created.capabilities, decoded.capabilities)
        assertEquals(created.nonce, decoded.nonce)
        assertEquals(created.signature, decoded.signature)
    }

    @Test
    fun decode_returnsExpiredAtAndAfterDeadline() {
        val start = 1_700_000_000_000L
        val protocol = DesktopQrProtocol(
            securityManager = SessionSecurityManager(timeProvider = { start }),
            timeProvider = { start }
        )
        val payload = protocol.createPairingPayload(
            computerName = "Linux Workstation",
            osType = "Ubuntu 24.04",
            ttlMs = 10_000L
        )
        val uri = protocol.encode(payload)

        val atBoundary = protocol.decode(uri, nowEpochMs = start + 10_000L)
        assertTrue(atBoundary is DesktopQrParseResult.Expired)

        val pastDeadline = protocol.decode(uri, nowEpochMs = start + 25_000L)
        assertTrue(pastDeadline is DesktopQrParseResult.Expired)
        assertEquals(payload.sessionId, (pastDeadline as DesktopQrParseResult.Expired).payload.sessionId)
    }

    @Test
    fun decode_rejectsTamperedSignatureTamperedFieldAndWrongSecret() {
        val start = 1_700_000_000_000L
        val protocol = DesktopQrProtocol(
            securityManager = SessionSecurityManager(timeProvider = { start }),
            timeProvider = { start }
        )
        val payload = protocol.createPairingPayload(
            computerName = "MacBook Pro",
            osType = "macOS 15",
            host = "192.168.1.15",
            port = 8443,
            signingSecret = "secret-a"
        )
        val uri = protocol.encode(payload)

        val tamperedSigUri = protocol.encode(payload.copy(signature = payload.signature + "x"))
        assertTrue(protocol.decode(tamperedSigUri, signingSecret = "secret-a", nowEpochMs = start) is DesktopQrParseResult.Invalid)

        val tamperedHostUri = uri.replace("192.168.1.15", "10.0.0.99")
        assertTrue(protocol.decode(tamperedHostUri, signingSecret = "secret-a", nowEpochMs = start) is DesktopQrParseResult.Invalid)

        assertTrue(protocol.decode(uri, signingSecret = "secret-b", nowEpochMs = start) is DesktopQrParseResult.Invalid)
        assertTrue(protocol.decode(uri, signingSecret = null, nowEpochMs = start) is DesktopQrParseResult.Valid)
    }

    @Test
    fun decode_rejectsMalformedUris() {
        val protocol = DesktopQrProtocol()
        val malformed = listOf(
            "",
            "https://example.com?v=1",
            "omnilink://pair?",
            "omnilink://pair?v=99&sid=1&host=1.1.1.1&port=8443&name=PC&fp=AA&exp=9999999999999&nonce=n&sig=s",
            "omnilink://pair?v=1&sid=1&host=1.1.1.1&port=99999&name=PC&fp=AA&exp=9999999999999&nonce=n&sig=s",
            "omnilink://pair?v=1&sid=1&host=1.1.1.1&port=0&name=PC&fp=AA&exp=9999999999999&nonce=n&sig=s",
            "omnilink://pair?v=1&host=1.1.1.1&port=8443&name=PC&fp=AA&exp=9999999999999&nonce=n&sig=s",
            "omnilink://pair?v=1&sid=1&host=1.1.1.1&port=8443&name=PC&fp=AA&exp=notanumber&nonce=n&sig=s",
            "omnilink://pair?v=1&sid=1&host=1.1.1.1&port=8443&name=PC&fp=AA&exp=9999999999999&sig=s"
        )

        malformed.forEach { uri ->
            val result = protocol.decode(uri)
            assertTrue("Expected Invalid for '$uri', got $result", result is DesktopQrParseResult.Invalid)
        }
    }

    @Test
    fun nonceReplayProtection_acceptsFirstUseAndRejectsReplay() {
        val now = 1_700_000_000_000L
        val security = SessionSecurityManager(timeProvider = { now })
        val protocol = DesktopQrProtocol(securityManager = security, timeProvider = { now })

        val payload = protocol.createPairingPayload(computerName = "DevBox", osType = "Linux")
        val uri = protocol.encode(payload)

        val first = protocol.decode(uri, nowEpochMs = now) as DesktopQrParseResult.Valid
        val replay = protocol.decode(uri, nowEpochMs = now) as DesktopQrParseResult.Valid

        assertTrue(security.registerNonce(first.payload.nonce))
        assertFalse(security.registerNonce(replay.payload.nonce))
    }
}
