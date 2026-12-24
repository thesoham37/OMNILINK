package com.omnilink.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.usb.UsbManager
import android.nfc.NfcAdapter
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.omnilink.app.ui.navigation.OmniNavHost
import com.omnilink.app.ui.theme.OmniTheme
import com.omnilink.app.ui.viewmodel.OmniLinkViewModel

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: OmniLinkViewModel

    private val permissionsLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        viewModel.refreshHardwareAndRadios()
        val grantedCount = results.values.count { it }
        if (results.isNotEmpty() && grantedCount == results.size) {
            viewModel.notifyMessage("Radio permissions granted. Hardware status refreshed.")
        } else if (grantedCount > 0) {
            viewModel.notifyMessage("$grantedCount of ${results.size} permissions granted.")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as OmniLinkApplication
        viewModel = ViewModelProvider(
            this,
            OmniLinkViewModel.Factory(app)
        )[OmniLinkViewModel::class.java]

        handleIncomingIntent(intent)

        setContent {
            val preferences by viewModel.preferences.collectAsStateWithLifecycle()
            OmniTheme(themeMode = preferences.themeMode.name) {
                OmniNavHost(
                    viewModel = viewModel,
                    onShareText = ::sharePlainText,
                    onRequestPermissions = ::requestConnectivityPermissions
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return
        val action = intent.action ?: return
        runCatching {
            when (action) {
                NfcAdapter.ACTION_NDEF_DISCOVERED,
                NfcAdapter.ACTION_TECH_DISCOVERED,
                NfcAdapter.ACTION_TAG_DISCOVERED -> {
                    viewModel.handleNfcIntent(intent)
                }

                UsbManager.ACTION_USB_DEVICE_ATTACHED -> {
                    viewModel.refreshHardwareAndRadios()
                    viewModel.notifyMessage("USB device attached — refreshing hardware inventory.")
                }
            }
        }
    }

    private fun requestConnectivityPermissions() {
        val candidates = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                add(Manifest.permission.BLUETOOTH_SCAN)
                add(Manifest.permission.BLUETOOTH_CONNECT)
            } else {
                add(Manifest.permission.ACCESS_FINE_LOCATION)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.NEARBY_WIFI_DEVICES)
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        val missing = candidates.filter { perm ->
            ContextCompat.checkSelfPermission(this, perm) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isNotEmpty()) {
            runCatching {
                permissionsLauncher.launch(missing.toTypedArray())
            }
        } else {
            viewModel.refreshHardwareAndRadios()
        }
    }

    private fun sharePlainText(text: String) {
        if (text.isBlank()) return
        runCatching {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "OMNILINK Device Details")
                putExtra(Intent.EXTRA_TEXT, text)
            }
            val chooser = Intent.createChooser(sendIntent, "Share via")
            startActivity(chooser)
        }.onFailure {
            viewModel.notifyMessage("No compatible share target found on this device.")
        }
    }
}
