package oppgaver

import com.mongodb.client.model.Filters
import com.mongodb.kotlin.client.MongoDatabase
import org.bson.Document
import workshop.NavneOppgave

/**
 * Oppgave 0 (ferdig løst eksempel): Hvilke kompetanser er i kategorien «Database»?
 *
 * Se hvordan samme spørsmål besvares i alle tre databasene, og kjør
 *   ./gradlew -q sjekk -Poppgave=0
 * for å se at alt er koblet opp.
 */
object Oppgave0 : NavneOppgave {

    // PostgreSQL: én tabell, ett filter.
    override val sql = """
        SELECT name
        FROM skill
        WHERE category = 'Database'
    """

    // Neo4j: finn noder med label Skill og riktig egenskap.
    override val cypher = """
        MATCH (s:Skill {category: 'Database'})
        RETURN s.name
    """

    // MongoDB: et filter på samlingen «skills». Tilsvarer db.skills.find({ category: "Database" }) i mongosh.
    override fun mongo(db: MongoDatabase): Collection<String> =
        db.getCollection<Document>("skills")
            .find(Filters.eq("category", "Database"))
            .toList()
            .map { it.getString("name") }
}
