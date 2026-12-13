package no.iktdev.streamit.service.stores.user

import no.iktdev.streamit.service.db.tables.content.v2.UserSubtitleStyleTableV2
import no.iktdev.streamit.service.db.tables.content.v2.UserTableV2
import no.iktdev.streamit.service.db.tables.util.withTransaction
import no.iktdev.streamit.service.model.shared.consumer.content.SubtitleEdgeType
import no.iktdev.streamit.service.model.shared.consumer.content.SubtitleFontFamily
import no.iktdev.streamit.service.model.shared.consumer.content.SubtitleStyle
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.SqlExpressionBuilder.less
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.insertIgnore
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.update
import org.springframework.stereotype.Component
import java.time.Instant
import java.util.UUID

@Component
class SubtitleStyleStore : ISubtitleStyleStore {

    override fun getStyleForUser(uuid: UUID): SubtitleStyle? = withTransaction {
        val userId = UserTableV2
            .selectAll()
            .where { UserTableV2.uid eq uuid.toString() }
            .singleOrNull()
            ?.get(UserTableV2.id)
            ?: return@withTransaction null

        UserSubtitleStyleTableV2
            .selectAll()
            .where { UserSubtitleStyleTableV2.userId eq userId }
            .singleOrNull()
            ?.let { row ->
                SubtitleStyle(
                    fontSize = row[UserSubtitleStyleTableV2.fontSize],
                    textColor = row[UserSubtitleStyleTableV2.textColor],
                    backgroundColor = row[UserSubtitleStyleTableV2.backgroundColor],
                    edgeType = SubtitleEdgeType.valueOf(
                        row[UserSubtitleStyleTableV2.edgeType]
                    ),
                    edgeColor = row[UserSubtitleStyleTableV2.edgeColor],
                    fontFamily = SubtitleFontFamily.valueOf(
                        row[UserSubtitleStyleTableV2.fontFamily]
                    ),
                    bold = row[UserSubtitleStyleTableV2.bold],
                    italic = row[UserSubtitleStyleTableV2.italic],
                    updatedAt = Instant.ofEpochMilli(row[UserSubtitleStyleTableV2.updatedAt]),
                )
            }
    }.getOrNull()

    override fun setStyleForUser(uuid: UUID, style: SubtitleStyle): Boolean = withTransaction {
        val userId = UserTableV2
            .selectAll()
            .where { UserTableV2.uid eq uuid.toString() }
            .singleOrNull()
            ?.get(UserTableV2.id)
            ?: return@withTransaction false

        val incomingUpdatedAt = style.updatedAt.toEpochMilli()
        UserSubtitleStyleTableV2.insertIgnore {
            it[UserSubtitleStyleTableV2.userId] = userId
            it[fontSize] = style.fontSize
            it[textColor] = style.textColor
            it[backgroundColor] = style.backgroundColor
            it[edgeType] = style.edgeType.name
            it[edgeColor] = style.edgeColor
            it[fontFamily] = style.fontFamily.name
            it[bold] = style.bold
            it[italic] = style.italic
            it[updatedAt] = incomingUpdatedAt
        }
        UserSubtitleStyleTableV2.update({
            (UserSubtitleStyleTableV2.userId eq userId) and
                (UserSubtitleStyleTableV2.updatedAt less incomingUpdatedAt)
        }) {
            it[fontSize] = style.fontSize
            it[textColor] = style.textColor
            it[backgroundColor] = style.backgroundColor
            it[edgeType] = style.edgeType.name
            it[edgeColor] = style.edgeColor
            it[fontFamily] = style.fontFamily.name
            it[bold] = style.bold
            it[italic] = style.italic
            it[updatedAt] = incomingUpdatedAt
        }

        val saved = UserSubtitleStyleTableV2
            .selectAll()
            .where { UserSubtitleStyleTableV2.userId eq userId }
            .singleOrNull()
            ?: return@withTransaction false
        saved[UserSubtitleStyleTableV2.updatedAt] == incomingUpdatedAt &&
            saved[UserSubtitleStyleTableV2.fontSize] == style.fontSize &&
            saved[UserSubtitleStyleTableV2.textColor] == style.textColor &&
            saved[UserSubtitleStyleTableV2.backgroundColor] == style.backgroundColor &&
            saved[UserSubtitleStyleTableV2.edgeType] == style.edgeType.name &&
            saved[UserSubtitleStyleTableV2.edgeColor] == style.edgeColor &&
            saved[UserSubtitleStyleTableV2.fontFamily] == style.fontFamily.name &&
            saved[UserSubtitleStyleTableV2.bold] == style.bold &&
            saved[UserSubtitleStyleTableV2.italic] == style.italic
    }.getOrThrow()

}