package com.omnilink.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.omnilink.app.data.local.db.SeedData
import com.omnilink.app.domain.model.ConnectionState
import com.omnilink.app.domain.model.ConnectivityTechnology
import com.omnilink.app.domain.model.HardwareAvailability
import com.omnilink.app.domain.model.HardwareCheckItem
import com.omnilink.app.domain.model.MonitoringSnapshot
import com.omnilink.app.domain.model.RadioState
import com.omnilink.app.ui.components.OmniBottomNavBar
import com.omnilink.app.ui.screens.HomeDashboardScreen
import com.omnilink.app.ui.screens.SplashScreen
import com.omnilink.app.ui.theme.OmniTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OmniLinkUiSmokeTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun bottomNavBar_rendersAllFiveTabsAndNavigates() {
        val navigated = mutableListOf<String>()

        composeRule.setContent {
            OmniTheme(themeMode = "DARK") {
                OmniBottomNavBar(
                    selectedRoute = "home",
                    onNavigate = { navigated += it }
                )
            }
        }

        listOf("Home", "Discover", "Devices", "Monitor", "Settings").forEach { label ->
            composeRule.onNodeWithText(label).assertIsDisplayed()
        }

        composeRule.onNodeWithText("Discover").performClick()
        composeRule.onNodeWithText("Devices").performClick()
        composeRule.onNodeWithText("Monitor").performClick()
        composeRule.onNodeWithText("Settings").performClick()

        assertEquals(listOf("discovery", "devices", "monitoring", "settings"), navigated)
    }

    @Test
    fun bottomNavBar_rendersCleanlyInLightTheme() {
        composeRule.setContent {
            OmniTheme(themeMode = "LIGHT") {
                OmniBottomNavBar(
                    selectedRoute = "devices",
                    onNavigate = {}
                )
            }
        }

        composeRule.onNodeWithText("Devices").assertIsDisplayed()
        composeRule.onNodeWithText("Home").assertIsDisplayed()
    }

    @Test
    fun splashScreen_rendersBrandingAndSubtitle() {
        composeRule.mainClock.autoAdvance = false

        composeRule.setContent {
            OmniTheme(themeMode = "DARK") {
                SplashScreen(onFinished = {})
            }
        }

        composeRule.mainClock.advanceTimeBy(800L)
        composeRule.onNodeWithText("OMNILINK").assertIsDisplayed()
        composeRule.onNodeWithText("Universal Connectivity").assertIsDisplayed()
        composeRule.onNodeWithText("Connecting Your World...").assertIsDisplayed()
    }

    @Test
    fun homeDashboardScreen_rendersSummaryMetricsAndDemoDevices() {
        composeRule.mainClock.autoAdvance = false
        val demoDevices = SeedData.demoDevices(nowMs = 1_700_000_000_000L)
        val connectedCount = demoDevices.count { it.connectionState == ConnectionState.CONNECTED }
        val clickedDevices = mutableListOf<String>()
        var connectionsOpened = false

        val radioStates = mapOf(
            ConnectivityTechnology.WIFI to RadioState(ConnectivityTechnology.WIFI, true, true, "Connected"),
            ConnectivityTechnology.BLUETOOTH_CLASSIC to RadioState(ConnectivityTechnology.BLUETOOTH_CLASSIC, true, true, "On"),
            ConnectivityTechnology.CELLULAR_4G_5G to RadioState(ConnectivityTechnology.CELLULAR_4G_5G, true, true, "5G"),
            ConnectivityTechnology.NFC to RadioState(ConnectivityTechnology.NFC, false, true, "Off")
        )
        val snapshot = MonitoringSnapshot(
            timestampEpochMs = 1_700_000_000_000L,
            activeDeviceCount = connectedCount,
            avgLatencyMs = 12,
            speedMbps = 480f,
            signalPercent = 94,
            uptimeSeconds = 3600L,
            stabilityLabel = "Connection Stable",
            packetsPerSec = 1420,
            batteryImpactLabel = "Low"
        )
        val hardwareSummary = listOf(
            HardwareCheckItem(ConnectivityTechnology.WIFI, HardwareAvailability.AVAILABLE, "Wi-Fi ready")
        )

        composeRule.setContent {
            OmniTheme(themeMode = "DARK") {
                HomeDashboardScreen(
                    devices = demoDevices,
                    radioStates = radioStates,
                    monitoringSnapshot = snapshot,
                    hardwareSummary = hardwareSummary,
                    onNavigate = {},
                    onDeviceClick = { clickedDevices += it },
                    onOpenHardwareChecker = {},
                    onOpenConnections = { connectionsOpened = true },
                    onOpenSecurity = {},
                    onOpenComputer = {}
                )
            }
        }

        composeRule.mainClock.advanceTimeBy(400L)
        composeRule.onNodeWithText("OMNILINK").assertIsDisplayed()
        composeRule.onNodeWithText("System Ready").assertIsDisplayed()
        composeRule.onNodeWithText("$connectedCount Connected").assertIsDisplayed()
        composeRule.onNodeWithText("${demoDevices.size} Total Devices").assertIsDisplayed()

        composeRule.onNodeWithText("Wi-Fi").performClick()
        assertEquals(true, connectionsOpened)
        composeRule.onNodeWithText("Home").assertIsDisplayed()
    }
}
