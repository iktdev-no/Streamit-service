package no.iktdev.streamit.service.stores.video

import no.iktdev.streamit.service.db.tables.content.v2.VideoThumbnailTableV2
import no.iktdev.streamit.service.db.tables.util.withTransaction
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.insertIgnore
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.update
import org.springframework.stereotype.Component

@Component
class VideoThumbnailStore : IVideoThumbnailStore {
    override fun upsert(videoId: Long, file: String) {
        withTransaction {
            val existing = VideoThumbnailTableV2
                .selectAll()
                .where { VideoThumbnailTableV2.videoId eq videoId }
                .singleOrNull()

            if (existing == null) {
                VideoThumbnailTableV2.insertIgnore {
                    it[VideoThumbnailTableV2.videoId] = videoId
                    it[VideoThumbnailTableV2.file] = file
                }
            } else {
                VideoThumbnailTableV2.update(
                    where = { VideoThumbnailTableV2.videoId eq videoId }
                ) {
                    it[VideoThumbnailTableV2.file] = file
                }
            }
        }.getOrThrow()
    }
}
