package no.iktdev.streamit.service.stores.favorite

import no.iktdev.streamit.service.db.tables.content.v2.CatalogTableV2
import no.iktdev.streamit.service.db.tables.content.v2.FavoritesTableV2
import no.iktdev.streamit.service.db.tables.content.v2.UserTableV2
import no.iktdev.streamit.service.db.tables.util.withTransaction
import no.iktdev.streamit.service.model.shared.consumer.content.FavoriteSyncEntry
import org.jetbrains.exposed.dao.id.EntityID
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.update
import org.jetbrains.exposed.sql.insertIgnore
import org.jetbrains.exposed.sql.selectAll
import org.springframework.stereotype.Component
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneOffset

@Component
class FavoriteStore : IFavoriteStore {

    override fun getAll(userId: String): List<Long> =
        withTransaction {
            FavoritesTableV2
                .innerJoin(UserTableV2)
                .select(FavoritesTableV2.catalogId)
                .where {
                    (UserTableV2.uid eq userId) and (FavoritesTableV2.isFavorite eq true)
                }
                .map {
                    it[FavoritesTableV2.catalogId].value
                }
        }.getOrElse { emptyList() }

    override fun getSyncState(userId: String): List<FavoriteSyncEntry> =
        withTransaction {
            FavoritesTableV2
                .innerJoin(UserTableV2)
                .select(FavoritesTableV2.catalogId, FavoritesTableV2.isFavorite, FavoritesTableV2.updatedAt)
                .where { UserTableV2.uid eq userId }
                .map {
                    FavoriteSyncEntry(
                        catalogId = it[FavoritesTableV2.catalogId].value,
                        isFavorite = it[FavoritesTableV2.isFavorite],
                        updatedAt = it[FavoritesTableV2.updatedAt].toInstant(ZoneOffset.UTC),
                    )
                }
        }.getOrElse { emptyList() }

    override fun sync(userId: String, entries: List<FavoriteSyncEntry>) {
        withTransaction {
            val user = UserTableV2
                .select(UserTableV2.id)
                .where { UserTableV2.uid eq userId }
                .singleOrNull()
                ?: return@withTransaction

            entries.forEach { entry ->
                val incomingUpdatedAt = LocalDateTime.ofInstant(entry.updatedAt, ZoneOffset.UTC)
                val existing = FavoritesTableV2
                    .selectAll()
                    .where {
                        (FavoritesTableV2.userId eq user[UserTableV2.id]) and
                                (FavoritesTableV2.catalogId eq EntityID(entry.catalogId, CatalogTableV2))
                    }
                    .singleOrNull()

                if (existing == null) {
                    FavoritesTableV2.insertIgnore {
                        it[FavoritesTableV2.userId] = user[UserTableV2.id]
                        it[FavoritesTableV2.catalogId] = EntityID(entry.catalogId, CatalogTableV2)
                        it[FavoritesTableV2.isFavorite] = entry.isFavorite
                        it[FavoritesTableV2.updatedAt] = incomingUpdatedAt
                    }
                } else if (incomingUpdatedAt.isAfter(existing[FavoritesTableV2.updatedAt])) {
                    FavoritesTableV2.update({ FavoritesTableV2.id eq existing[FavoritesTableV2.id] }) {
                        it[FavoritesTableV2.isFavorite] = entry.isFavorite
                        it[FavoritesTableV2.updatedAt] = incomingUpdatedAt
                    }
                }
            }
        }.getOrThrow()
    }

    override fun add(userId: String, catalogId: Long) {
        sync(userId, listOf(FavoriteSyncEntry(catalogId, true, Instant.now())))
    }

    override fun remove(userId: String, catalogId: Long) {
        sync(userId, listOf(FavoriteSyncEntry(catalogId, false, Instant.now())))
    }
}
