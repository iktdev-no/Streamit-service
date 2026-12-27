package no.iktdev.streamit.service.model.shared.consumer

import java.io.Serializable

data class DiscoveredServer(
    val id: String,
    val name: String,
    val source: ServerSource
): Serializable