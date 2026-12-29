package no.iktdev.streamit.service.api.content

import no.iktdev.streamit.service.TestBaseWithDatabase
import no.iktdev.streamit.service.TestContentData
import no.iktdev.streamit.service.model.internal.user.UserData
import no.iktdev.streamit.service.model.shared.consumer.content.Progress
import no.iktdev.streamit.service.model.shared.consumer.content.ProgressSyncEntry
import no.iktdev.streamit.service.model.shared.consumer.content.VideoProgress
import no.iktdev.streamit.service.stores.user.IUserStore
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

class ViewProgressControllerTest : TestBaseWithDatabase() {
    @Autowired
    lateinit var restTemplate: TestRestTemplate

    @Autowired
    lateinit var userStore: IUserStore

    private lateinit var userId: UUID
    private var videoId: Long = 0

    @BeforeEach
    fun createUserAndVideo() {
        userId = UUID.fromString(userStore.insert(UserData("Progress user-${UUID.randomUUID()}", "Default-0.png")).uid)
        videoId = requireNotNull(TestContentData.movie("Progress movie").videoId)
    }

    @Test
    fun `progress reads return the video id alongside each progress`() {
        val firstPlayed = Instant.now().truncatedTo(ChronoUnit.MICROS)
        val first = Progress(played = firstPlayed, position = 120L).let {
            ProgressSyncEntry(videoId = videoId, progress = it)
        }
        val firstResponse = restTemplate.postForEntity(
            "/open/api/v1/progress/$userId/video",
            HttpEntity(first, HttpHeaders().apply { contentType = MediaType.APPLICATION_JSON }),
            Boolean::class.java
        )
        assertEquals(true, firstResponse.body)

        val updated = Progress(played = firstPlayed.plusSeconds(10), position = 300L).let {
            ProgressSyncEntry(videoId = videoId, progress = it)
        }
        val updateResponse = restTemplate.postForEntity(
            "/open/api/v1/progress/$userId/video",
            HttpEntity(updated, HttpHeaders().apply { contentType = MediaType.APPLICATION_JSON }),
            Boolean::class.java
        )
        assertEquals(true, updateResponse.body)

        val byVideo = restTemplate.getForObject(
            "/open/api/v1/progress/$userId/video/$videoId",
            Progress::class.java
        )
        assertEquals(updated.progress, byVideo)

        val otherVideoId = requireNotNull(TestContentData.movie("Other progress movie").videoId)
        val otherProgress = Progress(played = firstPlayed.plusSeconds(20), position = 900L).let {
            ProgressSyncEntry(videoId = otherVideoId, it)
        }
        val otherResponse = restTemplate.postForEntity(
            "/open/api/v1/progress/$userId/video",
            HttpEntity(otherProgress, HttpHeaders().apply { contentType = MediaType.APPLICATION_JSON }),
            Boolean::class.java
        )
        assertEquals(true, otherResponse.body)

        val all = restTemplate.getForObject(
            "/open/api/v1/progress/$userId",
            Array<VideoProgress>::class.java
        )
        assertEquals(
            mapOf(videoId to updated.progress, otherVideoId to otherProgress.progress),
            all?.associate { it.videoId to it.progress }
        )

        val after = restTemplate.getForObject(
            "/open/api/v1/progress/$userId/after/${updated.progress.played}",
            Array<VideoProgress>::class.java
        )
        assertEquals(listOf(VideoProgress(otherVideoId, otherProgress.progress)), after?.toList())
    }
}
