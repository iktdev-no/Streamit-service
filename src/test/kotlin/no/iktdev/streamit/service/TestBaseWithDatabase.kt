package no.iktdev.streamit.service

import com.fasterxml.jackson.databind.ObjectMapper
import no.iktdev.streamit.service.auth.Authentication
import no.iktdev.streamit.service.db.Access
import no.iktdev.streamit.service.db.DatabaseTypes
import no.iktdev.streamit.service.db.tables.auth.DelegatedAuthenticationTable
import no.iktdev.streamit.service.db.tables.auth.RegisteredDevicesTable
import no.iktdev.streamit.service.db.tables.content.v2.CatalogTableV2
import no.iktdev.streamit.service.db.tables.content.v2.CatalogTitleTableV2
import no.iktdev.streamit.service.db.tables.content.v2.CatalogGenreTableV2
import no.iktdev.streamit.service.db.tables.content.v2.ContinueWatchTableV2
import no.iktdev.streamit.service.db.tables.content.v2.FavoritesTableV2
import no.iktdev.streamit.service.db.tables.content.v2.GenreTableV2
import no.iktdev.streamit.service.db.tables.content.v2.MovieTableV2
import no.iktdev.streamit.service.db.tables.content.v2.ProgressTableV2
import no.iktdev.streamit.service.db.tables.content.v2.SerieTableV2
import no.iktdev.streamit.service.db.tables.content.v2.SubtitleTableV2
import no.iktdev.streamit.service.db.tables.content.v2.SummaryTableV2
import no.iktdev.streamit.service.db.tables.content.v2.UserSubtitleStyleTableV2
import no.iktdev.streamit.service.db.tables.content.v2.VideoTableV2
import no.iktdev.streamit.service.db.tables.info.CastErrorTable
import no.iktdev.streamit.service.db.tables.info.DataAudioTable
import no.iktdev.streamit.service.db.tables.info.DataVideoTable
import no.iktdev.streamit.service.db.tables.pfns.PersistentTokenTable
import no.iktdev.streamit.service.db.tables.pfns.TokenTable
import no.iktdev.streamit.service.db.tables.user.ProfileImageTable
import no.iktdev.streamit.service.db.tables.user.UserTable
import no.iktdev.streamit.service.db.tables.util.withTransaction
import org.flywaydb.core.Flyway
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.deleteAll
import org.jetbrains.exposed.sql.statements.jdbc.JdbcConnectionImpl
import org.jetbrains.exposed.sql.transactions.TransactionManager
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.TestInstance
import org.springframework.beans.factory.annotation.Autowired
import javax.sql.DataSource
import kotlin.test.assertNotNull

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
abstract class TestBaseWithDatabase: TestBase() {

    init {
        mockFolders()
    }

    var validToken: String? = null
    val mapper = ObjectMapper()


    @Autowired
    lateinit var dataSource: DataSource

    lateinit var database: Database
    private lateinit var flyway: Flyway


    @BeforeAll
    fun setupDatabase() {
        val access = Access(
            username = "sa",
            password = "",
            address = "", // ikke brukt for H2
            port = 0,     // ikke brukt for H2
            databaseName = "testdb",
            dbType = DatabaseTypes.H2
        )
        database = Database.connect(dataSource)
        flyway = Flyway.configure()
            .dataSource(dataSource)
            .locations("classpath:flyway")
            .cleanDisabled(false)
            .load()

        flyway.clean()
        flyway.migrate()

        validToken = Authentication().createJwt()
        assertNotNull(validToken)


        withTransaction {
            val jdbc = (TransactionManager.current().connection as JdbcConnectionImpl).connection

            val meta = jdbc.metaData
            val tableNames = listOf<String>(
                "PERSISTENT_TOKENS",
                "TOKENS",

                "DELEGATED_AUTHENTICATION",
                "REGISTERED_DEVICES",
                "CATALOG",
                "CATALOG_TITLE",
                "CATALOG_GENRE",
                "CONTINUE_WATCH",
                "FAVORITES",
                "GENRE",
                "MOVIE",
                "PROGRESS",
                "SERIE",
                "SUBTITLE",
                "SUMMARY",
                "VIDEO",
                "CAST_ERROR",
                "USERS",
                "PROFILE_IMAGE",
                "MEDIA_DATA_VIDEO",
                "MEDIA_DATA_AUDIO",
                "USER_SUBTITLE_STYLE"
            )
            val existingTables = tableNames.map {
                it to meta.getTables(null, null, it.uppercase(), null).next()
            }

            existingTables.forEach { (tableName, exists) ->
                assertTrue(exists, "Table $tableName should exist after migration")
            }

            log.info { "Found migrations: ${flyway.info().all().map { it.script }}" }
        }
    }

    @AfterAll
    fun clearDatabase() {
        flyway.clean()
        TransactionManager.closeAndUnregister(database)
    }

    fun clearTables() {
        PersistentTokenTable.deleteAll()
        TokenTable.deleteAll()
        DelegatedAuthenticationTable.deleteAll()
        RegisteredDevicesTable.deleteAll()
        ContinueWatchTableV2.deleteAll()
        FavoritesTableV2.deleteAll()
        ProgressTableV2.deleteAll()
        SerieTableV2.deleteAll()
        SubtitleTableV2.deleteAll()
        SummaryTableV2.deleteAll()
        MovieTableV2.deleteAll()
        CatalogTitleTableV2.deleteAll()
        CatalogGenreTableV2.deleteAll()
        CatalogTableV2.deleteAll()
        GenreTableV2.deleteAll()
        VideoTableV2.deleteAll()
        CastErrorTable.deleteAll()
        UserTable.deleteAll()
        ProfileImageTable.deleteAll()
        DataVideoTable.deleteAll()
        DataAudioTable.deleteAll()
        UserSubtitleStyleTableV2.deleteAll()
    }


}
