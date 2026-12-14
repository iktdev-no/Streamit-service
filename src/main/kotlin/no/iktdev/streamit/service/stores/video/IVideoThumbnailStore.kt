package no.iktdev.streamit.service.stores.video

interface IVideoThumbnailStore {
    fun upsert(videoId: Long, file: String)
}
