package no.iktdev.streamit.service.controller.api.content

import io.swagger.v3.oas.annotations.tags.Tag
import no.iktdev.streamit.service.ApiRestController
import no.iktdev.streamit.service.auth.RequiresAuthentication
import no.iktdev.streamit.service.auth.Scope
import no.iktdev.streamit.service.model.shared.consumer.content.Progress
import no.iktdev.streamit.service.model.shared.consumer.content.ProgressSyncEntry
import no.iktdev.streamit.service.model.shared.consumer.content.VideoProgress
import no.iktdev.streamit.service.stores.progress.IProgressStore
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import java.time.Instant
import java.util.UUID

@ApiRestController
@Tag(name = "Progress", description = "Read and update per-device viewing progress")
@RequestMapping(value = ["/v1/progress"])
class VideoProgressController(
    private val progressStore: IProgressStore
) {
    @RequiresAuthentication(Scope.ProgressRead)
    @GetMapping("/{userId}")
    fun getVideoProgress(@PathVariable userId: UUID): List<VideoProgress> = progressStore.getAll(userId)

    @RequiresAuthentication(Scope.ProgressRead)
    @GetMapping("/{userId}/after/{played}")
    fun getProgressAfter(@PathVariable userId: UUID, @PathVariable played: Instant): List<VideoProgress> =
        progressStore.getAfter(userId, played)

    @RequiresAuthentication(Scope.ProgressWrite)
    @PostMapping("/{userId}/video")
    fun updateProgress(@PathVariable userId: UUID,@RequestBody progress: ProgressSyncEntry): Boolean {
        return progressStore.upsert(userId, progress.videoId, progress.progress)
    }

    @RequiresAuthentication(Scope.ProgressRead)
    @GetMapping("/{userId}/video/{videoId}")
    fun getProgress(@PathVariable userId: UUID, @PathVariable videoId: Long): Progress? {
        return progressStore.get(userId, videoId)
    }
}
