package workshop

import com.mongodb.kotlin.client.MongoClient
import com.mongodb.kotlin.client.MongoDatabase
import org.neo4j.driver.AuthTokens
import org.neo4j.driver.Config
import org.neo4j.driver.Driver
import org.neo4j.driver.GraphDatabase
import org.neo4j.driver.Logging
import java.sql.Connection
import java.sql.DriverManager
import java.util.concurrent.TimeUnit

/** Tilkoblingsinfo. Portene kan overstyres med de samme miljøvariablene som docker-compose.yml bruker. */
object Tilkobling {
    private fun env(navn: String, standard: String) = System.getenv(navn)?.takeIf { it.isNotBlank() } ?: standard

    val pgPort = env("PG_PORT", "5433")
    val mongoPort = env("MONGO_PORT", "27018")
    val boltPort = env("NEO4J_BOLT_PORT", "7687")

    val pgUrl = "jdbc:postgresql://localhost:$pgPort/workshop?connectTimeout=3"
    const val PG_BRUKER = "workshop"
    const val PG_PASSORD = "workshop"

    val mongoUrl = "mongodb://localhost:$mongoPort/?serverSelectionTimeoutMS=3000"
    const val MONGO_DATABASE = "workshop"

    val boltUrl = "bolt://localhost:$boltPort"
    const val NEO4J_BRUKER = "neo4j"
    const val NEO4J_PASSORD = "workshop123"
}

/** Holder én tilkobling til hver database, og åpner den først når den trengs. */
class Databaser : AutoCloseable {
    private var pg: Connection? = null
    private var neo4j: Driver? = null
    private var mongoClient: MongoClient? = null

    /** Kjører en SQL-spørring og returnerer radene som lister av verdier, i kolonnerekkefølge. */
    fun sql(spørring: String): List<List<Any?>> {
        val conn = pg ?: DriverManager.getConnection(Tilkobling.pgUrl, Tilkobling.PG_BRUKER, Tilkobling.PG_PASSORD)
            .also { pg = it }
        conn.createStatement().use { statement ->
            statement.executeQuery(spørring).use { rs ->
                val kolonner = rs.metaData.columnCount
                val rader = mutableListOf<List<Any?>>()
                while (rs.next()) {
                    rader += (1..kolonner).map { i ->
                        when (val verdi = rs.getObject(i)) {
                            is java.sql.Array -> (verdi.array as Array<*>).toList()
                            else -> verdi
                        }
                    }
                }
                return rader
            }
        }
    }

    /** Kjører en Cypher-spørring og returnerer radene som lister av verdier, i kolonnerekkefølge. */
    fun cypher(spørring: String): List<List<Any?>> {
        val driver = neo4j ?: GraphDatabase.driver(
            Tilkobling.boltUrl,
            AuthTokens.basic(Tilkobling.NEO4J_BRUKER, Tilkobling.NEO4J_PASSORD),
            Config.builder()
                .withLogging(Logging.none())
                .withConnectionTimeout(3, TimeUnit.SECONDS)
                .build(),
        ).also { neo4j = it }
        driver.session().use { session ->
            return session.run(spørring).list().map { record -> record.values().map { it.asObject() } }
        }
    }

    fun mongo(): MongoDatabase {
        val client = mongoClient ?: MongoClient.create(Tilkobling.mongoUrl).also { mongoClient = it }
        return client.getDatabase(Tilkobling.MONGO_DATABASE)
    }

    override fun close() {
        runCatching { pg?.close() }
        runCatching { neo4j?.close() }
        runCatching { mongoClient?.close() }
    }
}
