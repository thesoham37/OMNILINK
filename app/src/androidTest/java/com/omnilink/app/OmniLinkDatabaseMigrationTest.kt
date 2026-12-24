package com.omnilink.app

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.omnilink.app.data.local.db.ConnectionMethodEntity
import com.omnilink.app.data.local.db.ConnectionSessionEntity
import com.omnilink.app.data.local.db.DesktopPairEntity
import com.omnilink.app.data.local.db.DeviceCapabilityEntity
import com.omnilink.app.data.local.db.DeviceEntity
import com.omnilink.app.data.local.db.DiscoveryHistoryEntity
import com.omnilink.app.data.local.db.OmniLinkDatabase
import com.omnilink.app.data.local.db.SecurityEventEntity
import com.omnilink.app.data.local.db.SeedData
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OmniLinkDatabaseMigrationTest {

    private lateinit var context: Context
    private lateinit var database: OmniLinkDatabase

    @Before
    fun setUp() {
        context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, OmniLinkDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun migration1To2_hasExpectedVersionsAndAddsFirmwareVersionColumn() {
        val migration = OmniLinkDatabase.MIGRATION_1_2
        assertEquals(1, migration.startVersion)
        assertEquals(2, migration.endVersion)

        val callback = object : SupportSQLiteOpenHelper.Callback(1) {
            override fun onCreate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS devices (
                        id TEXT NOT NULL PRIMARY KEY,
                        name TEXT NOT NULL
                    )
                    """.trimIndent()
                )
            }

            override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
        }
        val config = SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(null)
            .callback(callback)
            .build()
        val helper = FrameworkSQLiteOpenHelperFactory().create(config)
        try {
            val db = helper.writableDatabase
            db.execSQL("INSERT INTO devices (id, name) VALUES ('dev-1', 'Test Device')")
            migration.migrate(db)

            val cursor = db.query("PRAGMA table_info(devices)")
            val columns = mutableListOf<String>()
            cursor.use {
                val nameIndex = it.getColumnIndexOrThrow("name")
                while (it.moveToNext()) {
                    columns += it.getString(nameIndex)
                }
            }
            assertTrue("Expected firmwareVersion column after MIGRATION_1_2, got $columns", "firmwareVersion" in columns)
        } finally {
            helper.close()
        }
    }

    @Test
    fun deviceDao_crudGraphAndDemoCleanupRoundTrip() = runBlocking {
        val dao = database.deviceDao()
        dao.upsertCategories(SeedData.categoryEntities())
        assertEquals(13, dao.countCategories())

        val demoDevice = DeviceEntity(
            id = "dev-demo-1",
            name = "Demo Laptop",
            category = "LAPTOP",
            manufacturer = "ASUS",
            model = "ROG",
            ipAddress = "192.168.1.42",
            macOrHardwareId = "AA:BB:CC:DD:EE:FF",
            primaryTechnology = "WIFI",
            primaryProtocol = "WEBSOCKET",
            connectionState = "CONNECTED",
            trustLevel = "TRUSTED",
            signalQuality = "Excellent",
            batteryPercent = 88,
            roomOrZone = "Studio",
            lastSeenEpochMs = 1_700_000_000_000L,
            isDemoSample = true,
            uptimeSeconds = 120L,
            speedMbps = 400f,
            latencyMs = 7
        )
        val caps = listOf(
            DeviceCapabilityEntity("cap-1", "dev-demo-1", "ping", "Ping", true, null, "Latency check")
        )
        val methods = listOf(
            ConnectionMethodEntity("m-1", "dev-demo-1", "WIFI", "WEBSOCKET", "wss://192.168.1.42:8443", -44, 400f, 7, 94, true, true)
        )

        dao.replaceDeviceGraph(demoDevice, caps, methods)
        assertEquals(1, dao.countDevices())
        assertEquals("Demo Laptop", dao.getDeviceById("dev-demo-1")?.name)
        assertEquals(1, dao.getCapabilitiesForDevice("dev-demo-1").size)
        assertEquals(1, dao.getMethodsForDevice("dev-demo-1").size)

        dao.updateConnectionState("dev-demo-1", "DISCONNECTED", 1_700_000_050_000L)
        assertEquals("DISCONNECTED", dao.getDeviceById("dev-demo-1")?.connectionState)

        dao.updateTrustLevel("dev-demo-1", "BLOCKED")
        assertEquals("BLOCKED", dao.getDeviceById("dev-demo-1")?.trustLevel)

        dao.deleteAllDemoDevices()
        assertEquals(0, dao.countDevices())
        assertTrue(dao.getCapabilitiesForDevice("dev-demo-1").isEmpty())
        assertTrue(dao.getMethodsForDevice("dev-demo-1").isEmpty())
    }

    @Test
    fun sessionDiscoverySecurityAndDesktopPairDaos_crudRoundTrip() = runBlocking {
        val sessionDao = database.sessionDao()
        sessionDao.upsert(
            ConnectionSessionEntity(
                id = "sess-1",
                deviceId = "dev-1",
                deviceName = "Laptop",
                technology = "WIFI",
                protocol = "WEBSOCKET",
                startedAtEpochMs = 1_000L,
                endedAtEpochMs = null,
                bytesTransferred = 512L,
                avgLatencyMs = 8,
                status = "ACTIVE",
                failureReason = null
            )
        )
        assertEquals(1, sessionDao.observeSessions().first().size)
        sessionDao.closeSession("sess-1", 5_000L, "COMPLETED", 4_096L, 10, null)
        val closed = sessionDao.observeSessions().first().first()
        assertEquals("COMPLETED", closed.status)
        assertEquals(4_096L, closed.bytesTransferred)
        sessionDao.clearAll()
        assertTrue(sessionDao.observeSessions().first().isEmpty())

        val discoveryDao = database.discoveryDao()
        discoveryDao.upsert(
            DiscoveryHistoryEntity(
                id = "disc-1",
                deviceName = "Studio TV",
                inferredCategory = "TELEVISION",
                technology = "WIFI",
                protocol = "DLNA",
                address = "192.168.1.24",
                rssiDbm = -55,
                discoveredAtEpochMs = 2_000L,
                metadataEncoded = "src=nsd",
                isAlreadySaved = false,
                requiresExternalHardware = false
            )
        )
        assertEquals(1, discoveryDao.observeHistory().first().size)
        discoveryDao.clearAll()
        assertTrue(discoveryDao.observeHistory().first().isEmpty())

        val securityDao = database.securityEventDao()
        securityDao.upsert(
            SecurityEventEntity(
                id = "sec-1",
                timestampEpochMs = 3_000L,
                severity = "INFO",
                title = "Audit Passed",
                description = "All checks green",
                deviceId = null
            )
        )
        assertEquals(1, securityDao.observeEvents().first().size)
        securityDao.clearAll()
        assertTrue(securityDao.observeEvents().first().isEmpty())

        val pairDao = database.desktopPairDao()
        pairDao.upsert(
            DesktopPairEntity(
                sessionId = "pair-1",
                computerName = "Dev Workstation",
                osType = "Linux",
                qrPayload = "omnilink://pair?v=1",
                pairingCode = "123456",
                fingerprintSha256 = "AAAA:BBBB",
                status = "PENDING",
                pairedAtEpochMs = null,
                clipboardSyncEnabled = true,
                fileShareEnabled = true,
                remoteControlEnabled = false,
                expiresAtEpochMs = 99_999L
            )
        )
        assertNotNull(pairDao.getById("pair-1"))
        pairDao.updateStatus("pair-1", "PAIRED")
        assertEquals("PAIRED", pairDao.getById("pair-1")?.status)
        assertEquals(1, pairDao.observeAll().first().size)
        pairDao.deleteById("pair-1")
        assertNull(pairDao.getById("pair-1"))
    }
}
