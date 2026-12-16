package oppgaver

import com.mongodb.client.model.Filters
import com.mongodb.kotlin.client.MongoDatabase
import org.bson.Document
import workshop.NavneOppgave

/**
 * Oppgave 1: Hvilke konsulenter kan Kotlin?
 *
 * Svar: navnet på hver konsulent, én kolonne. Rekkefølgen spiller ingen rolle.
 * Sjekk: ./gradlew -q sjekk -Poppgave=1
 */
object Oppgave1 : NavneOppgave {

    override val sql = """
        TODO
    """

    override val cypher = """
        TODO
    """

    override fun mongo(db: MongoDatabase): Collection<String> {
        TODO("Skriv MongoDB-svaret her. Tips: se Oppgave0, og husk at skills er en liste inne i hver konsulent.")
    }
}
