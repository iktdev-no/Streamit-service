package no.iktdev.streamit.service.model.internal.pfns

import no.iktdev.streamit.service.model.shared.consumer.DiscoveredServer

data class ServerConfigPushObject(
    val receiverId: String,
    val server: DiscoveredServer
)