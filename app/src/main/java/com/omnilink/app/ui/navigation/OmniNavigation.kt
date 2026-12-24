package com.omnilink.app.ui.navigation

import android.net.Uri
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.omnilink.app.domain.model.CommunicationProtocol
import com.omnilink.app.domain.model.HardwareAvailability
import com.omnilink.app.domain.model.TrustLevel
import com.omnilink.app.ui.screens.ComputerIntegrationScreen
import com.omnilink.app.ui.screens.ConnectionMonitoringScreen
import com.omnilink.app.ui.screens.ConnectionsScreen
import com.omnilink.app.ui.screens.DeviceDetailsScreen
import com.omnilink.app.ui.screens.DeviceDiscoveryScreen
import com.omnilink.app.ui.screens.HardwareCheckerScreen
import com.omnilink.app.ui.screens.HomeDashboardScreen
import com.omnilink.app.ui.screens.MyDevicesScreen
import com.omnilink.app.ui.screens.OnboardingScreen
import com.omnilink.app.ui.screens.SecurityCentreScreen
import com.omnilink.app.ui.screens.SettingsScreen
import com.omnilink.app.ui.screens.SplashScreen
import com.omnilink.app.ui.theme.OmniTheme
import com.omnilink.app.ui.viewmodel.OmniLinkViewModel

object OmniRoutes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val HARDWARE_CHECKER = "hardware_checker"
    const val HOME = "home"
    const val DISCOVERY = "discovery"
    const val CONNECTIONS = "connections"
    const val DEVICES = "devices"
    const val DEVICE_DETAILS = "device_details/{deviceId}"
    const val MONITORING = "monitoring"
    const val COMPUTER = "computer"
    const val SETTINGS = "settings"
    const val SECURITY = "security"

    fun deviceDetails(deviceId: String): String = "device_details/${Uri.encode(deviceId)}"
}

private val bottomNavRoutes = setOf(
    OmniRoutes.HOME,
    OmniRoutes.DISCOVERY,
    OmniRoutes.DEVICES,
    OmniRoutes.MONITORING,
    OmniRoutes.SETTINGS
)

@Composable
fun OmniNavHost(
    viewModel: OmniLinkViewModel,
    onShareText: (String) -> Unit,
    onRequestPermissions: () -> Unit
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val devices by viewModel.devices.collectAsStateWithLifecycle()
    val radioStates by viewModel.radioStates.collectAsStateWithLifecycle()
    val scanState by viewModel.scanState.collectAsStateWithLifecycle()
    val discoveries by viewModel.discoveries.collectAsStateWithLifecycle()
    val monitoringSnapshot by viewModel.monitoringSnapshot.collectAsStateWithLifecycle()
    val waveformSamples by viewModel.waveformSamples.collectAsStateWithLifecycle()
    val sessions by viewModel.sessions.collectAsStateWithLifecycle()
    val securityEvents by viewModel.securityEvents.collectAsStateWithLifecycle()
    val pairSessions by viewModel.pairSessions.collectAsStateWithLifecycle()
    val hardwareItems by viewModel.hardwareItems.collectAsStateWithLifecycle()
    val expansionDescriptors by viewModel.expansionDescriptors.collectAsStateWithLifecycle()
    val auditItems by viewModel.auditItems.collectAsStateWithLifecycle()
    val currentQrSession by viewModel.currentQrSession.collectAsStateWithLifecycle()
    val selectedDeviceFilter by viewModel.selectedDeviceFilter.collectAsStateWithLifecycle()
    val deviceSearchQuery by viewModel.deviceSearchQuery.collectAsStateWithLifecycle()

    val latestOnboardingCompleted by rememberUpdatedState(preferences.onboardingCompleted)
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val isBottomBarScreen = currentRoute in bottomNavRoutes

    LaunchedEffect(viewModel) {
        viewModel.snackbarMessage.collect { message ->
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
        }
    }

    val navigateTab: (String) -> Unit = { targetRoute ->
        if (targetRoute in bottomNavRoutes) {
            navController.navigate(targetRoute) {
                popUpTo(OmniRoutes.HOME) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        } else {
            navController.navigate(targetRoute) {
                launchSingleTop = true
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = OmniRoutes.SPLASH,
            enterTransition = {
                fadeIn(animationSpec = tween(240)) +
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Start,
                        animationSpec = tween(240),
                        initialOffset = { it / 16 }
                    )
            },
            exitTransition = {
                fadeOut(animationSpec = tween(200))
            },
            popEnterTransition = {
                fadeIn(animationSpec = tween(220)) +
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.End,
                        animationSpec = tween(220),
                        initialOffset = { it / 16 }
                    )
            },
            popExitTransition = {
                fadeOut(animationSpec = tween(200))
            }
        ) {
            composable(OmniRoutes.SPLASH) {
                SplashScreen(
                    onFinished = {
                        val destination = if (latestOnboardingCompleted) {
                            OmniRoutes.HOME
                        } else {
                            OmniRoutes.ONBOARDING
                        }
                        navController.navigate(destination) {
                            popUpTo(OmniRoutes.SPLASH) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(OmniRoutes.ONBOARDING) {
                OnboardingScreen(
                    onGetStarted = {
                        viewModel.completeOnboarding()
                        navController.navigate(OmniRoutes.HARDWARE_CHECKER) {
                            popUpTo(OmniRoutes.ONBOARDING) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onSkip = {
                        viewModel.completeOnboarding()
                        navController.navigate(OmniRoutes.HOME) {
                            popUpTo(OmniRoutes.ONBOARDING) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(OmniRoutes.HARDWARE_CHECKER) {
                HardwareCheckerScreen(
                    hardwareItems = hardwareItems,
                    expansionDescriptors = expansionDescriptors,
                    onRefresh = {
                        val needsPermission = hardwareItems.any {
                            it.availability == HardwareAvailability.PERMISSION_REQUIRED
                        }
                        if (needsPermission) {
                            onRequestPermissions()
                        }
                        viewModel.refreshHardwareAndRadios()
                    },
                    onBack = {
                        if (!navController.popBackStack()) {
                            navController.navigate(OmniRoutes.HOME) {
                                launchSingleTop = true
                            }
                        }
                    },
                    onContinue = {
                        navController.navigate(OmniRoutes.HOME) {
                            popUpTo(OmniRoutes.HARDWARE_CHECKER) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(OmniRoutes.HOME) {
                HomeDashboardScreen(
                    devices = devices,
                    radioStates = radioStates,
                    monitoringSnapshot = monitoringSnapshot,
                    hardwareSummary = hardwareItems,
                    onNavigate = navigateTab,
                    onDeviceClick = { deviceId ->
                        navController.navigate(OmniRoutes.deviceDetails(deviceId)) {
                            launchSingleTop = true
                        }
                    },
                    onOpenHardwareChecker = {
                        navController.navigate(OmniRoutes.HARDWARE_CHECKER) {
                            launchSingleTop = true
                        }
                    },
                    onOpenConnections = {
                        navController.navigate(OmniRoutes.CONNECTIONS) {
                            launchSingleTop = true
                        }
                    },
                    onOpenSecurity = {
                        navController.navigate(OmniRoutes.SECURITY) {
                            launchSingleTop = true
                        }
                    },
                    onOpenComputer = {
                        navController.navigate(OmniRoutes.COMPUTER) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(OmniRoutes.DISCOVERY) {
                DeviceDiscoveryScreen(
                    scanState = scanState,
                    discoveries = discoveries,
                    onStartScan = {
                        onRequestPermissions()
                        viewModel.startScan()
                    },
                    onStopScan = { viewModel.stopScan() },
                    onSaveDiscovery = { event -> viewModel.saveDiscovery(event) },
                    onBack = { navController.popBackStack() },
                    onNavigate = navigateTab
                )
            }

            composable(OmniRoutes.CONNECTIONS) {
                ConnectionsScreen(
                    radioStates = radioStates,
                    hardwareItems = hardwareItems,
                    expansionDescriptors = expansionDescriptors,
                    protocols = CommunicationProtocol.entries,
                    onToggleTechnology = { tech, enable ->
                        if (radioStates[tech]?.requiresPermission == true) {
                            onRequestPermissions()
                        }
                        viewModel.toggleTechnology(tech, enable)
                    },
                    onRefresh = { viewModel.refreshHardwareAndRadios() },
                    onBack = { navController.popBackStack() },
                    onNavigate = navigateTab
                )
            }

            composable(OmniRoutes.DEVICES) {
                MyDevicesScreen(
                    devices = devices,
                    selectedFilter = selectedDeviceFilter,
                    searchQuery = deviceSearchQuery,
                    onFilterChange = { viewModel.setSelectedDeviceFilter(it) },
                    onSearchChange = { viewModel.setDeviceSearchQuery(it) },
                    onDeviceClick = { deviceId ->
                        navController.navigate(OmniRoutes.deviceDetails(deviceId)) {
                            launchSingleTop = true
                        }
                    },
                    onAddClick = { navigateTab(OmniRoutes.DISCOVERY) },
                    onNavigate = navigateTab
                )
            }

            composable(
                route = OmniRoutes.DEVICE_DETAILS,
                arguments = listOf(navArgument("deviceId") { type = NavType.StringType })
            ) { backStackEntry ->
                val rawDeviceId = backStackEntry.arguments?.getString("deviceId").orEmpty()
                val decodedId = remember(rawDeviceId) { Uri.decode(rawDeviceId) }
                val device = devices.firstOrNull { it.id == decodedId }
                val recommendation = remember(device, hardwareItems, preferences.strictEncryptionOnly, preferences.lowBatteryThrottle) {
                    device?.let { viewModel.recommendationFor(it) }
                }

                DeviceDetailsScreen(
                    device = device,
                    recommendation = recommendation,
                    onBack = { navController.popBackStack() },
                    onConnect = { viewModel.connectDevice(it) },
                    onDisconnect = { viewModel.disconnectDevice(it) },
                    onExecuteControl = { devId, controlId, value ->
                        viewModel.executeControl(devId, controlId, value)
                    },
                    onToggleTrust = { devId, trustLevel ->
                        viewModel.setTrustLevel(devId, trustLevel)
                    },
                    onDelete = { devId ->
                        viewModel.deleteDevice(devId)
                        navController.popBackStack()
                    },
                    onShare = { summary ->
                        onShareText(summary)
                    }
                )
            }

            composable(OmniRoutes.MONITORING) {
                ConnectionMonitoringScreen(
                    snapshot = monitoringSnapshot,
                    waveformSamples = waveformSamples,
                    sessions = sessions,
                    securityEvents = securityEvents,
                    onClearSessions = { viewModel.clearSessions() },
                    onNavigate = navigateTab
                )
            }

            composable(OmniRoutes.COMPUTER) {
                ComputerIntegrationScreen(
                    pairSessions = pairSessions,
                    currentQrSession = currentQrSession,
                    onGenerateQr = { viewModel.generateDesktopQr() },
                    onSimulatePair = { viewModel.simulateDesktopPair() },
                    onToggleOption = { sessionId, clipboard, files, remote ->
                        viewModel.updateDesktopPairToggles(sessionId, clipboard, files, remote)
                    },
                    onRevokeSession = { sessionId -> viewModel.revokeDesktopPair(sessionId) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(OmniRoutes.SETTINGS) {
                SettingsScreen(
                    preferences = preferences,
                    onThemeModeChange = { viewModel.setThemeMode(it) },
                    onAutoReconnectChange = { viewModel.setAutoReconnect(it) },
                    onStrictEncryptionChange = { viewModel.setStrictEncryptionOnly(it) },
                    onLowBatteryThrottleChange = { viewModel.setLowBatteryThrottle(it) },
                    onDemoCatalogChange = { viewModel.setDemoCatalogEnabled(it) },
                    onClipboardSyncChange = { viewModel.setClipboardSyncDefault(it) },
                    onClearDemoDevices = { viewModel.clearDemoDevices() },
                    onRestoreDemoDevices = { viewModel.restoreDemoDevices() },
                    onOpenHardwareChecker = {
                        navController.navigate(OmniRoutes.HARDWARE_CHECKER) { launchSingleTop = true }
                    },
                    onOpenSecurity = {
                        navController.navigate(OmniRoutes.SECURITY) { launchSingleTop = true }
                    },
                    onOpenComputer = {
                        navController.navigate(OmniRoutes.COMPUTER) { launchSingleTop = true }
                    },
                    onOpenConnections = {
                        navController.navigate(OmniRoutes.CONNECTIONS) { launchSingleTop = true }
                    },
                    onNavigate = navigateTab
                )
            }

            composable(OmniRoutes.SECURITY) {
                val trustedCount = remember(devices) {
                    devices.count {
                        it.trustLevel == TrustLevel.TRUSTED || it.trustLevel == TrustLevel.AUTHORISED
                    }
                }
                SecurityCentreScreen(
                    auditItems = auditItems,
                    securityEvents = securityEvents,
                    keystoreBacked = viewModel.isKeystoreBacked,
                    trustedDeviceCount = trustedCount,
                    onRunAudit = { viewModel.runSecurityAudit() },
                    onClearEvents = { viewModel.clearSecurityEvents() },
                    onBack = { navController.popBackStack() }
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    bottom = if (isBottomBarScreen) 84.dp else 20.dp
                )
        ) { snackbarData ->
            val omniColors = OmniTheme.colors
            Snackbar(
                snackbarData = snackbarData,
                shape = RoundedCornerShape(14.dp),
                containerColor = omniColors.surfaceElevated,
                contentColor = omniColors.textPrimary,
                actionColor = MaterialTheme.colorScheme.primary
            )
        }
    }
}
