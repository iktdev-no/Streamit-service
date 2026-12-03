package no.iktdev.streamit.service.stores.favorite

import no.iktdev.streamit.service.model.shared.consumer.content.FavoriteSyncEntry

interface IFavoriteStore {

    fun getAll(userId: String): List<Long>
    fun getSyncState(userId: String): List<FavoriteSyncEntry>
    fun sync(userId: String, entries: List<FavoriteSyncEntry>)
    fun add(userId: String, catalogId: Long)
    fun remove(userId: String, catalogId: Long)
}
