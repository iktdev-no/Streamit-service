package no.iktdev.streamit.service.stores.user

import no.iktdev.streamit.service.model.shared.consumer.content.SubtitleStyle
import java.util.UUID

interface ISubtitleStyleStore {

    fun getStyleForUser(uuid: UUID): SubtitleStyle?
    fun setStyleForUser(uuid: UUID, style: SubtitleStyle): Boolean

}