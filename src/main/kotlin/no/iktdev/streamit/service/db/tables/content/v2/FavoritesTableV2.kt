package no.iktdev.streamit.service.db.tables.content.v2

import org.jetbrains.exposed.dao.id.EntityID
import org.jetbrains.exposed.dao.id.LongIdTable
import org.jetbrains.exposed.sql.Column
import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.javatime.datetime
import java.time.LocalDateTime
import java.time.ZoneOffset
object FavoritesTableV2 : LongIdTable(name = "FAVORITES") {
    val userId: Column<EntityID<Long>> = reference("USER_ID", UserTableV2, onDelete = ReferenceOption.CASCADE)
    val catalogId: Column<EntityID<Long>> = reference("CATALOG_ID", CatalogTableV2, onDelete = ReferenceOption.CASCADE)
    val isFavorite: Column<Boolean> = bool("IS_FAVORITE").default(true)
    val updatedAt: Column<LocalDateTime> = datetime("UPDATED_AT")
        .clientDefault { LocalDateTime.now(ZoneOffset.UTC) }

    init {
        uniqueIndex(userId, catalogId)
    }
}
