package com.omnilink.app.domain.engine

import com.omnilink.app.domain.model.ControlActionType
import com.omnilink.app.domain.model.DeviceCapability
import com.omnilink.app.domain.model.DeviceCategory
import com.omnilink.app.domain.model.DeviceControlAction

object DeviceClassifier {

    /**
     * Infers the most accurate [DeviceCategory] from raw radio/discovery metadata.
     */
    fun classify(
        name: String,
        serviceType: String = "",
        deviceClassHint: String = "",
        manufacturerHint: String = ""
    ): DeviceCategory {
        val combined = "$name $serviceType $deviceClassHint $manufacturerHint".lowercase()

        return when {
            containsAny(combined, "headphone", "earbud", "airpods", "wh-1000", "buds", "headset", "qc45", "bose qc") ->
                DeviceCategory.HEADPHONES
            containsAny(combined, "speaker", "soundbar", "sonos", "homepod", "echo", "jbl", "audio renderer", "_raop") ->
                DeviceCategory.SPEAKER
            containsAny(combined, "tv", "television", "bravia", "chromecast", "_googlecast", "roku", "fire tv", "dlna", "lg webos") ->
                DeviceCategory.TELEVISION
            containsAny(combined, "laptop", "macbook", "thinkpad", "rog", "zenbook", "xps", "notebook", "zephyrus") ->
                DeviceCategory.LAPTOP
            containsAny(combined, "desktop", "workstation", "imac", "pc", "_omnilink", "linux", "windows", "server", "nuc") ->
                DeviceCategory.COMPUTER
            containsAny(combined, "ipad", "galaxy tab", "tablet", "surface go", "matepad") ->
                DeviceCategory.TABLET
            containsAny(combined, "phone", "pixel", "iphone", "galaxy s", "oneplus", "xiaomi", "smartphone") ->
                DeviceCategory.SMARTPHONE
            containsAny(combined, "printer", "laserjet", "officejet", "_ipp", "_printer", "epson", "canon pixma", "brother") ->
                DeviceCategory.PRINTER
            containsAny(combined, "camera", "webcam", "onvif", "rtsp", "hikvision", "reolink", "ring", "gopro", "axis") ->
                DeviceCategory.CAMERA
            containsAny(combined, "watch", "band", "fitbit", "garmin", "wearable", "ring gen", "whoop") ->
                DeviceCategory.WEARABLE
            containsAny(combined, "modbus", "plc", "siemens", "allen-bradley", "industrial", "scada", "rs485", "inverter") ->
                DeviceCategory.INDUSTRIAL
            containsAny(combined, "sensor", "thermostat", "hygrometer", "thermometer", "humidity", "motion", "ble temp", "air quality") ->
                DeviceCategory.SENSOR
            containsAny(combined, "bulb", "lamp", "light", "plug", "switch", "lock", "hue", "matter", "zigbee", "zwave", "fan", "purifier") ->
                DeviceCategory.SMART_HOME_APPLIANCE
            else -> DeviceCategory.SENSOR
        }
    }

    /**
     * Extracts a clean manufacturer display hint from advertised name or metadata.
     */
    fun extractManufacturer(name: String, rawMetadata: Map<String, String> = emptyMap()): String {
        val explicit = rawMetadata["manufacturer"] ?: rawMetadata["mfg"] ?: rawMetadata["vendor"]
        if (!explicit.isNullOrBlank()) return explicit.trim()

        val lowered = name.lowercase()
        val knownBrands = listOf(
            "asus" to "ASUS",
            "apple" to "Apple",
            "macbook" to "Apple",
            "airpods" to "Apple",
            "samsung" to "Samsung",
            "galaxy" to "Samsung",
            "sony" to "Sony",
            "bravia" to "Sony",
            "bose" to "Bose",
            "lg" to "LG",
            "google" to "Google",
            "pixel" to "Google",
            "philips" to "Philips Hue",
            "hue" to "Philips Hue",
            "hp" to "HP",
            "epson" to "Epson",
            "canon" to "Canon",
            "dell" to "Dell",
            "lenovo" to "Lenovo",
            "thinkpad" to "Lenovo",
            "microsoft" to "Microsoft",
            "surface" to "Microsoft",
            "sonos" to "Sonos",
            "jbl" to "JBL",
            "garmin" to "Garmin",
            "siemens" to "Siemens",
            "bosch" to "Bosch",
            "hikvision" to "Hikvision",
            "reolink" to "Reolink",
            "xiaomi" to "Xiaomi"
        )
        return knownBrands.firstOrNull { lowered.contains(it.first) }?.second ?: "Generic / Unknown"
    }

    /**
     * Builds strictly truthful controls derived ONLY from supported [capabilities].
     * Never invents controls that the device did not advertise or declare.
     */
    fun buildTruthfulControls(capabilities: List<DeviceCapability>): List<DeviceControlAction> {
        val actions = mutableListOf<DeviceControlAction>()
        for (cap in capabilities) {
            if (!cap.isSupported) continue
            when (cap.key.lowercase()) {
                "power" -> actions += DeviceControlAction(
                    id = "power",
                    label = "Power",
                    iconKey = "power",
                    actionType = ControlActionType.TOGGLE,
                    isEnabled = true,
                    requiresConfirmation = false,
                    currentValue = "ON"
                )
                "volume" -> actions += DeviceControlAction(
                    id = "volume",
                    label = "Volume",
                    iconKey = "volume",
                    actionType = ControlActionType.SLIDER,
                    isEnabled = true,
                    currentValue = "60",
                    minValue = 0f,
                    maxValue = 100f
                )
                "brightness" -> actions += DeviceControlAction(
                    id = "brightness",
                    label = "Brightness",
                    iconKey = "brightness",
                    actionType = ControlActionType.SLIDER,
                    isEnabled = true,
                    currentValue = "75",
                    minValue = 0f,
                    maxValue = 100f
                )
                "mute" -> actions += DeviceControlAction(
                    id = "mute",
                    label = "Mute Audio",
                    iconKey = "mute",
                    actionType = ControlActionType.TOGGLE,
                    isEnabled = true,
                    currentValue = "OFF"
                )
                "file_share" -> actions += DeviceControlAction(
                    id = "file_share",
                    label = "Send File",
                    iconKey = "upload",
                    actionType = ControlActionType.BUTTON,
                    isEnabled = true,
                    currentValue = "Ready"
                )
                "clipboard_sync" -> actions += DeviceControlAction(
                    id = "clipboard_sync",
                    label = "Clipboard Sync",
                    iconKey = "clipboard",
                    actionType = ControlActionType.TOGGLE,
                    isEnabled = true,
                    currentValue = "ON"
                )
                "remote_lock" -> actions += DeviceControlAction(
                    id = "remote_lock",
                    label = "Lock Device",
                    iconKey = "lock",
                    actionType = ControlActionType.BUTTON,
                    isEnabled = true,
                    requiresConfirmation = true,
                    currentValue = "Unlocked"
                )
                "media_playback" -> actions += DeviceControlAction(
                    id = "media_playback",
                    label = "Play / Pause",
                    iconKey = "play",
                    actionType = ControlActionType.BUTTON,
                    isEnabled = true,
                    currentValue = "Ready"
                )
                "anc" -> actions += DeviceControlAction(
                    id = "anc",
                    label = "Noise Cancellation",
                    iconKey = "anc",
                    actionType = ControlActionType.TOGGLE,
                    isEnabled = true,
                    currentValue = "ON"
                )
                "print_test" -> actions += DeviceControlAction(
                    id = "print_test",
                    label = "Print Status Page",
                    iconKey = "printer",
                    actionType = ControlActionType.BUTTON,
                    isEnabled = true,
                    requiresConfirmation = true,
                    currentValue = "Idle"
                )
                "telemetry_read" -> actions += DeviceControlAction(
                    id = "telemetry_read",
                    label = "Refresh Reading",
                    iconKey = "sensor",
                    actionType = ControlActionType.BUTTON,
                    isEnabled = true,
                    currentValue = "Live"
                )
                "modbus_read" -> actions += DeviceControlAction(
                    id = "modbus_read",
                    label = "Read Holding Registers",
                    iconKey = "industrial",
                    actionType = ControlActionType.BUTTON,
                    isEnabled = true,
                    currentValue = "Read-Only"
                )
                "ping" -> actions += DeviceControlAction(
                    id = "ping",
                    label = "Ping Diagnostics",
                    iconKey = "ping",
                    actionType = ControlActionType.BUTTON,
                    isEnabled = true,
                    currentValue = "Ready"
                )
            }
        }
        return actions
    }

    private fun containsAny(haystack: String, vararg needles: String): Boolean =
        needles.any { haystack.contains(it) }
}
