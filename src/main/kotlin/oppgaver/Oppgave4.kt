package oppgaver

import com.mongodb.client.model.Filters
import com.mongodb.kotlin.client.MongoDatabase
import org.bson.Document
import workshop.ParOppgave

/**
 * Oppgave 4: Hvem kan introdusere Kari Nordmann for noen som kan Rust?
 *
 * En introdusent er en som har jobbet med Kari. Eksperten er en som har jobbet med introdusenten
 * og kan Rust. Kari og introdusenten selv teller ikke som eksperter.
 *
 * Svar: to kolonner, (introdusent, ekspert). Andre kolonne kan også være en liste med eksperter.
 * Sjekk: ./gradlew -q sjekk -Poppgave=4
 */
object Oppgave4 : ParOppgave {

    override val sql = """
        TODO
    """

    override val cypher = """
        TODO
    """

    override fun mongo(db: MongoDatabase): Collection<Pair<String, String>> {
        TODO("Skriv MongoDB-svaret her. Dette er den vanskeligste – prøv gjerne Neo4j først.")
    }
}
