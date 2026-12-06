package no.iktdev.streamit.service.stores.progress

import no.iktdev.streamit.service.model.shared.consumer.content.Progress
import no.iktdev.streamit.service.model.shared.consumer.content.VideoProgress
import java.time.Instant
import java.util.UUID

interface IProgressStore {
    fun get(userId: UUID, videoId: Long): Progress?
    fun getAll(userId: UUID): List<VideoProgress>
    fun getAfter(userId: UUID, played: Instant): List<VideoProgress>
    fun upsert(userId: UUID, videoId: Long, progress: Progress): Boolean
}
