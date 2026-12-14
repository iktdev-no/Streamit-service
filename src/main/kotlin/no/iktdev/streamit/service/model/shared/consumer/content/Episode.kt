package no.iktdev.streamit.service.model.shared.consumer.content

data class Episode(
    val season: Int,
    val episode: Int,
    val thumbnail: String?,
    val title: String?,
    val video: Video,
    var subtitles: List<Subtitle> = emptyList(),
    val progress: Progress? = null,
)
