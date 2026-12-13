package no.iktdev.streamit.service.db.tables.content.v2

import org.jetbrains.exposed.dao.id.LongIdTable
import org.jetbrains.exposed.sql.ReferenceOption

object UserSubtitleStyleTableV2 : LongIdTable(name = "USER_SUBTITLE_STYLE") {

    val userId = reference(
        name = "USER_ID",
        foreign = UserTableV2,
        onDelete = ReferenceOption.CASCADE
    ).uniqueIndex()

    val fontSize = float("FONT_SIZE").default(1.0f)

    val textColor = varchar("TEXT_COLOR", 9).default("#FFFFFFFF")
    val backgroundColor = varchar("BACKGROUND_COLOR", 9).default("#00000000")
    val edgeColor = varchar("EDGE_COLOR", 9).default("#FF000000")

    val edgeType = varchar("EDGE_TYPE", 20).default("OUTLINE")

    val fontFamily = varchar("FONT_FAMILY", 20).default("DEFAULT")

    val bold = bool("BOLD").default(false)
    val italic = bool("ITALIC").default(false)
    val updatedAt = long("UPDATED_AT")
}
