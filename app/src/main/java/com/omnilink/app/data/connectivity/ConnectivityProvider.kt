package com.omnilink.app.data.connectivity

import com.omnilink.app.domain.model.ConnectivityTechnology
import com.omnilink.app.domain.model.DiscoveryEvent
import kotlinx.coroutines.flow.Flow

interface ConnectivityProvider {
    val technology: ConnectivityTechnology
    fun isHardwarePresent(): Boolean
    fun hasRequiredPermissions(): Boolean
    fun isEnabled(): Boolean
    fun discover(): Flow<DiscoveryEvent>
    fun stop()
}
