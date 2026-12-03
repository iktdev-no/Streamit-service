package no.iktdev.streamit.service.model.shared.consumer.content

import java.time.Instant

data class FavoriteSyncEntry(
    val catalogId: Long,
    val isFavorite: Boolean,
    val updatedAt: Instant,
)
