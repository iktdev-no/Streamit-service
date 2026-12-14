package no.iktdev.streamit.service.db.tables.content.v2

import org.jetbrains.exposed.dao.id.EntityID
import org.jetbrains.exposed.dao.id.LongIdTable
import org.jetbrains.exposed.sql.Column
import org.jetbrains.exposed.sql.ReferenceOption

object VideoThumbnailTableV2 : LongIdTable(name = "VIDEO_THUMBNAILS") {
    val videoId: Column<EntityID<Long>> = reference(
        "VIDEO_ID",
        VideoTableV2,
        onDelete = ReferenceOption.CASCADE
    )
    val file: Column<String> = varchar("FILE", 500)

    init {
        uniqueIndex(videoId)
    }
}
