package oppgaver

import com.mongodb.client.model.Aggregates
import com.mongodb.client.model.Filters
import com.mongodb.kotlin.client.MongoDatabase
import org.bson.Document
import workshop.TelleOppgave

/**
 * Oppgave 2: Hvor mange prosjekter har hver kunde bestilt, flest først?
 *
 * Svar: to kolonner, (kundenavn, antall prosjekter), sortert med høyest antall først.
 * Bonus: én kunde har ingen prosjekter. Får du den med (med 0, sist i lista)?
 * Sjekk: ./gradlew -q sjekk -Poppgave=2
 */
object Oppgave2 : TelleOppgave {

    override val sql = """
        TODO
    """

    override val cypher = """
        TODO
    """

    override fun mongo(db: MongoDatabase): List<Pair<String, Int>> {
        TODO("Skriv MongoDB-svaret her. Tips: aggregate() med \$group, eller Document.parse(\"...\") for hvert steg.")
    }
}
