
package no.iktdev.streamit.service.model.shared.consumer.content

import java.time.Instant

data class SubtitleStyle(
    val fontSize: Float = 1.0f,
    val textColor: String = "#FFFFFFFF",
    val backgroundColor: String = "#00000000",
    val edgeType: SubtitleEdgeType = SubtitleEdgeType.OUTLINE,
    val edgeColor: String = "#FF000000",
    val fontFamily: SubtitleFontFamily = SubtitleFontFamily.DEFAULT,
    val bold: Boolean = false,
    val italic: Boolean = false,
    val updatedAt: Instant = Instant.now(),
)

enum class SubtitleEdgeType {
    NONE,
    OUTLINE,
    DROP_SHADOW,
    RAISED,
    DEPRESSED
}

enum class SubtitleFontFamily {
    DEFAULT,
    SANS_SERIF,
    SERIF,
    MONOSPACE,
}
