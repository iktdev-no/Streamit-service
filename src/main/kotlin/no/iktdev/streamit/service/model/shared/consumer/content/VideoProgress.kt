package no.iktdev.streamit.service.model.shared.consumer.content

data class VideoProgress(
    val videoId: Long,
    val progress: Progress
) {
}