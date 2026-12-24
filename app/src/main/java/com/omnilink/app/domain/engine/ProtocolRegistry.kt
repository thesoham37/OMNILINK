package com.omnilink.app.domain.engine

import com.omnilink.app.domain.model.CommunicationProtocol
import com.omnilink.app.domain.model.ConnectivityTechnology
import com.omnilink.app.domain.model.ProtocolLayer

object ProtocolRegistry {

    val allProtocols: List<CommunicationProtocol> = CommunicationProtocol.entries

    val allTechnologies: List<ConnectivityTechnology> = ConnectivityTechnology.entries

    fun protocolsForTransport(technology: ConnectivityTechnology): List<CommunicationProtocol> =
        allProtocols.filter { technology in it.compatibleTransports }

    fun transportsForProtocol(protocol: CommunicationProtocol): List<ConnectivityTechnology> =
        protocol.compatibleTransports

    fun isCompatible(technology: ConnectivityTechnology, protocol: CommunicationProtocol): Boolean =
        technology in protocol.compatibleTransports

    fun protocolsByLayer(layer: ProtocolLayer): List<CommunicationProtocol> =
        allProtocols.filter { it.layer == layer }

    fun findByUriScheme(scheme: String): List<CommunicationProtocol> {
        val normalized = scheme.trim().lowercase().removeSuffix("://").removeSuffix(":")
        return allProtocols.filter { it.uriScheme?.equals(normalized, ignoreCase = true) == true }
    }

    fun findByPort(port: Int): List<CommunicationProtocol> =
        allProtocols.filter { it.defaultPort == port }

    fun isCleartextRisk(
        protocol: CommunicationProtocol,
        strictEncryptionOnly: Boolean = true
    ): Boolean {
        if (protocol.isEncryptedByDefault) return false
        return when (protocol.layer) {
            ProtocolLayer.DISCOVERY -> false
            ProtocolLayer.TRANSPORT,
            ProtocolLayer.APPLICATION,
            ProtocolLayer.MEDIA,
            ProtocolLayer.INDUSTRIAL -> strictEncryptionOnly || protocol == CommunicationProtocol.HTTP
        }
    }

    fun recommendSecureUpgrade(protocol: CommunicationProtocol): CommunicationProtocol? =
        when (protocol) {
            CommunicationProtocol.HTTP -> CommunicationProtocol.HTTPS
            CommunicationProtocol.TCP_IP -> CommunicationProtocol.WEBSOCKET
            CommunicationProtocol.UDP -> CommunicationProtocol.COAP
            else -> null
        }

    fun transportProtocolMatrix(): Map<ConnectivityTechnology, List<CommunicationProtocol>> =
        allTechnologies.associateWith { tech -> protocolsForTransport(tech) }
}
