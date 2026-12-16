package oppgaver

import com.mongodb.client.model.Filters
import com.mongodb.kotlin.client.MongoDatabase
import org.bson.Document
import workshop.NavneOppgave

/**
 * Oppgave 3: Hvem har jobbet på samme prosjekt som Kari Nordmann?
 *
 * Svar: navnet på hver kollega, én kolonne, hver person bare én gang. Kari selv skal ikke være med.
 * Sjekk: ./gradlew -q sjekk -Poppgave=3
 */
object Oppgave3 : NavneOppgave {

    override val sql = """
        TODO
    """

    override val cypher = """
        TODO
    """

    override fun mongo(db: MongoDatabase): Collection<String> {
        TODO("Skriv MongoDB-svaret her. Du kan gjerne gjøre flere spørringer etter hverandre i Kotlin.")
    }
}
