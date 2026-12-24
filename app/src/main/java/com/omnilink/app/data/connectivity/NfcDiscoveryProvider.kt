package com.omnilink.app.data.connectivity

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.nfc.NdefMessage
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.os.Build
import com.omnilink.app.domain.engine.DeviceClassifier
import com.omnilink.app.domain.model.CommunicationProtocol
import com.omnilink.app.domain.model.ConnectivityTechnology
import com.omnilink.app.domain.model.DiscoveryEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class NfcDiscoveryProvider(
    private val context: Context
) : ConnectivityProvider {

    override val technology: ConnectivityTechnology = ConnectivityTechnology.NFC

    private val _tagEvents = MutableSharedFlow<DiscoveryEvent>(extraBufferCapacity = 8)

    override fun isHardwarePresent(): Boolean =
        context.packageManager.hasSystemFeature(PackageManager.FEATURE_NFC)

    override fun hasRequiredPermissions(): Boolean = true

    override fun isEnabled(): Boolean =
        runCatching { NfcAdapter.getDefaultAdapter(context)?.isEnabled == true }.getOrDefault(false)

    override fun discover(): Flow<DiscoveryEvent> = _tagEvents.asSharedFlow()

    override fun stop() = Unit

    /**
     * Parses an incoming NFC intent from MainActivity into a structured [DiscoveryEvent].
     */
    @Suppress("DEPRECATION")
    fun handleNfcIntent(intent: Intent?): DiscoveryEvent? {
        if (intent == null) return null
        val action = intent.action ?: return null
        if (action != NfcAdapter.ACTION_NDEF_DISCOVERED &&
            action != NfcAdapter.ACTION_TECH_DISCOVERED &&
            action != NfcAdapter.ACTION_TAG_DISCOVERED
        ) {
            return null
        }

        val tag: Tag? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(NfcAdapter.EXTRA_TAG, Tag::class.java)
        } else {
            intent.getParcelableExtra(NfcAdapter.EXTRA_TAG)
        }
        val uidHex = tag?.id?.joinToString(":") { "%02X".format(it) } ?: "UNKNOWN"

        val ndefMessages = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableArrayExtra(NfcAdapter.EXTRA_NDEF_MESSAGES, NdefMessage::class.java)
        } else {
            intent.getParcelableArrayExtra(NfcAdapter.EXTRA_NDEF_MESSAGES)
        }
        val firstPayload = ndefMessages
            ?.filterIsInstance<NdefMessage>()
            ?.firstOrNull()
            ?.records
            ?.firstOrNull()
            ?.payload
            ?.let { String(it, Charsets.UTF_8) }
            .orEmpty()

        val label = if (firstPayload.isNotBlank()) {
            "NFC Tag (${firstPayload.take(28)})"
        } else {
            "NFC Tag ($uidHex)"
        }

        val event = DiscoveryEvent(
            id = "nfc-$uidHex",
            deviceName = label,
            inferredCategory = DeviceClassifier.classify(name = label, deviceClassHint = "nfc"),
            technology = ConnectivityTechnology.NFC,
            protocol = CommunicationProtocol.MANUFACTURER_API,
            address = uidHex,
            rssiDbm = null,
            discoveredAtEpochMs = System.currentTimeMillis(),
            rawMetadata = mapOf("ndef" to firstPayload.take(120)),
            requiresExternalHardware = false
        )
        _tagEvents.tryEmit(event)
        return event
    }
}
