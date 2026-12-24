package com.omnilink.app

import com.omnilink.app.data.security.SessionSecurityManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionSecurityManagerTest {

    @Test
    fun sha256Hex_matchesKnownVectorsAndIsDeterministic() {
        val manager = SessionSecurityManager()

        val emptyHash = manager.sha256Hex("")
        assertEquals("e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855", emptyHash)

        val helloHash = manager.sha256Hex("hello")
        assertEquals("2cf24dba5fb0a30e26e83b2ac5b9e29e1b161e5c1fa7425e73043362938b9824", helloHash)
        assertEquals(64, helloHash.length)
        assertEquals(helloHash, manager.sha256Hex("hello"))
    }

    @Test
    fun computeDeviceFingerprint_normalizesInputsAndFormatsAsColonGroups() {
        val manager = SessionSecurityManager()
        val fp1 = manager.computeDeviceFingerprint("dev-1", "aa:bb:cc:dd:ee:ff", "pub1")
        val fp2 = manager.computeDeviceFingerprint("  dev-1  ", "  AA:BB:CC:DD:EE:FF ", "pub1")
        val fp3 = manager.computeDeviceFingerprint("dev-1", "aa:bb:cc:dd:ee:ff", "pub2")

        assertEquals(fp1, fp2)
        assertNotEquals(fp1, fp3)
        assertTrue("Expected 8 groups of 4 uppercase hex chars, got '$fp1'", fp1.matches(Regex("^([0-9A-F]{4}:){7}[0-9A-F]{4}$")))
    }

    @Test
    fun generatePairingCode_respectsLengthBoundsAndDigitsOnly() {
        val manager = SessionSecurityManager()

        val defaultCode = manager.generatePairingCode()
        assertEquals(6, defaultCode.length)
        assertTrue(defaultCode.all { it.isDigit() })

        val minClamped = manager.generatePairingCode(1)
        assertEquals(4, minClamped.length)
        assertTrue(minClamped.all { it.isDigit() })

        val maxClamped = manager.generatePairingCode(25)
        assertEquals(10, maxClamped.length)
        assertTrue(maxClamped.all { it.isDigit() })
    }

    @Test
    fun generateSessionToken_returnsUrlSafeNonBlankUniqueTokens() {
        val manager = SessionSecurityManager()
        val tokenA = manager.generateSessionToken()
        val tokenB = manager.generateSessionToken()

        assertTrue(tokenA.length >= 22)
        assertFalse(tokenA.contains("="))
        assertFalse(tokenA.contains("+"))
        assertFalse(tokenA.contains("/"))
        assertNotEquals(tokenA, tokenB)
    }

    @Test
    fun signAndVerifyPayload_passesWhenValidAndFailsOnTamper() {
        val manager = SessionSecurityManager()
        val payload = "session-1|192.168.1.42:8443|nonce-abc"
        val secret = "super-secret-key"

        val sig = manager.signPayload(payload, secret)
        assertTrue(manager.verifySignature(payload, sig, secret))
        assertFalse(manager.verifySignature("$payload!", sig, secret))
        assertFalse(manager.verifySignature(payload, sig + "A", secret))
        assertFalse(manager.verifySignature(payload, sig, "wrong-secret"))
    }

    @Test
    fun isExpired_usesInjectedClockAndTreatsExactDeadlineAsExpired() {
        var now = 5_000L
        val manager = SessionSecurityManager(timeProvider = { now })

        assertFalse(manager.isExpired(expiresAtEpochMs = 10_000L))
        now = 10_000L
        assertTrue(manager.isExpired(expiresAtEpochMs = 10_000L))
        now = 12_000L
        assertTrue(manager.isExpired(expiresAtEpochMs = 10_000L))
    }

    @Test
    fun nonceReplayAndTokenRevocation_workAndClearCleanly() {
        val manager = SessionSecurityManager()

        assertFalse(manager.registerNonce(""))
        assertFalse(manager.registerNonce("   "))
        assertTrue(manager.registerNonce("nonce-1"))
        assertFalse(manager.registerNonce("nonce-1"))
        assertTrue(manager.registerNonce("nonce-2"))

        val token = "tok-xyz"
        assertFalse(manager.isTokenRevoked(token))
        manager.revokeToken("")
        manager.revokeToken(token)
        assertTrue(manager.isTokenRevoked(token))
        assertFalse(manager.isTokenRevoked("tok-other"))

        manager.clearRevocations()
        assertFalse(manager.isTokenRevoked(token))
        assertTrue(manager.registerNonce("nonce-1"))
    }
}
