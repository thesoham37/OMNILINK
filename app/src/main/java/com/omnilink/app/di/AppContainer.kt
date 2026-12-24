package com.omnilink.app.di

import android.content.Context
import com.omnilink.app.data.connectivity.BluetoothDiscoveryProvider
import com.omnilink.app.data.connectivity.ConnectionManagerImpl
import com.omnilink.app.data.connectivity.DesktopQrProtocol
import com.omnilink.app.data.connectivity.HardwareCapabilityChecker
import com.omnilink.app.data.connectivity.NfcDiscoveryProvider
import com.omnilink.app.data.connectivity.UsbHostDiscoveryProvider
import com.omnilink.app.data.connectivity.WifiServiceDiscoveryProvider
import com.omnilink.app.data.local.db.OmniLinkDatabase
import com.omnilink.app.data.local.db.SeedData
import com.omnilink.app.data.local.prefs.UserPreferencesStore
import com.omnilink.app.data.repository.DesktopPairRepositoryImpl
import com.omnilink.app.data.repository.DeviceRepositoryImpl
import com.omnilink.app.data.repository.DiscoveryRepositoryImpl
import com.omnilink.app.data.repository.MonitoringRepositoryImpl
import com.omnilink.app.data.repository.SecurityRepositoryImpl
import com.omnilink.app.data.security.KeystoreCryptoManager
import com.omnilink.app.data.security.SecurityAuditor
import com.omnilink.app.data.security.SessionSecurityManager
import com.omnilink.app.domain.engine.ConnectionIntelligenceEngine
import com.omnilink.app.domain.engine.ProtocolRegistry
import com.omnilink.app.domain.repository.ConnectionManager
import com.omnilink.app.domain.repository.DesktopPairRepository
import com.omnilink.app.domain.repository.DeviceRepository
import com.omnilink.app.domain.repository.DiscoveryRepository
import com.omnilink.app.domain.repository.MonitoringRepository
import com.omnilink.app.domain.repository.SecurityRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first

/**
 * Manual dependency injection container for OMNILINK.
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: OmniLinkDatabase by lazy { OmniLinkDatabase.getInstance(appContext) }
    val preferencesStore: UserPreferencesStore by lazy { UserPreferencesStore(appContext) }

    val protocolRegistry: ProtocolRegistry = ProtocolRegistry
    val connectionIntelligenceEngine: ConnectionIntelligenceEngine by lazy { ConnectionIntelligenceEngine() }

    val keystoreCryptoManager: KeystoreCryptoManager by lazy { KeystoreCryptoManager() }
    val sessionSecurityManager: SessionSecurityManager by lazy { SessionSecurityManager() }
    val securityAuditor: SecurityAuditor by lazy { SecurityAuditor(appContext, keystoreCryptoManager) }
    val desktopQrProtocol: DesktopQrProtocol by lazy { DesktopQrProtocol(sessionSecurityManager) }

    val hardwareCapabilityChecker: HardwareCapabilityChecker by lazy { HardwareCapabilityChecker(appContext) }
    val bluetoothDiscoveryProvider: BluetoothDiscoveryProvider by lazy { BluetoothDiscoveryProvider(appContext) }
    val wifiServiceDiscoveryProvider: WifiServiceDiscoveryProvider by lazy { WifiServiceDiscoveryProvider(appContext) }
    val usbHostDiscoveryProvider: UsbHostDiscoveryProvider by lazy { UsbHostDiscoveryProvider(appContext) }
    val nfcDiscoveryProvider: NfcDiscoveryProvider by lazy { NfcDiscoveryProvider(appContext) }

    val deviceRepository: DeviceRepository by lazy { DeviceRepositoryImpl(database.deviceDao()) }
    val discoveryRepository: DiscoveryRepository by lazy { DiscoveryRepositoryImpl(database.discoveryDao()) }
    val monitoringRepository: MonitoringRepository by lazy {
        MonitoringRepositoryImpl(database.sessionDao(), deviceRepository)
    }
    val securityRepository: SecurityRepository by lazy { SecurityRepositoryImpl(database.securityEventDao()) }
    val desktopPairRepository: DesktopPairRepository by lazy { DesktopPairRepositoryImpl(database.desktopPairDao()) }

    val connectionManager: ConnectionManager by lazy {
        ConnectionManagerImpl(
            context = appContext,
            hardwareCapabilityChecker = hardwareCapabilityChecker,
            bluetoothProvider = bluetoothDiscoveryProvider,
            wifiServiceProvider = wifiServiceDiscoveryProvider,
            usbHostProvider = usbHostDiscoveryProvider,
            nfcProvider = nfcDiscoveryProvider,
            deviceRepository = deviceRepository,
            discoveryRepository = discoveryRepository,
            monitoringRepository = monitoringRepository,
            securityRepository = securityRepository,
            intelligenceEngine = connectionIntelligenceEngine,
            scope = appScope
        )
    }

    suspend fun seedDatabaseIfNeeded() {
        val deviceDao = database.deviceDao()
        if (deviceDao.countCategories() == 0) {
            deviceDao.upsertCategories(SeedData.categoryEntities())
        }
        val prefs = preferencesStore.preferences.first()
        if (deviceDao.countDevices() == 0 && prefs.demoCatalogEnabled) {
            SeedData.demoDevices().forEach { deviceRepository.saveDevice(it) }
            SeedData.demoSessions().forEach { monitoringRepository.logSession(it) }
            SeedData.demoSecurityEvents().forEach { securityRepository.logEvent(it) }
        }
    }
}
