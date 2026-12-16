package workshop

import com.mongodb.kotlin.client.MongoDatabase

/*
 * Hver oppgave besvares tre ganger: én SQL-spørring, én Cypher-spørring og én
 * Kotlin-funksjon mot MongoDB. Sjekkeren bryr seg om kolonnenes rekkefølge, ikke navnene.
 *
 * Et svar som fortsatt inneholder "TODO" (eller kaster NotImplementedError) regnes
 * som «ikke besvart ennå».
 */

/** Svaret er en liste med navn: én kolonne. Rekkefølgen spiller ingen rolle. */
interface NavneOppgave {
    val sql: String
    val cypher: String
    fun mongo(db: MongoDatabase): Collection<String>
}

/** Svaret er (navn, antall): to kolonner, sortert med høyest antall først. */
interface TelleOppgave {
    val sql: String
    val cypher: String
    fun mongo(db: MongoDatabase): List<Pair<String, Int>>
}

/**
 * Svaret er par av navn: to kolonner.
 * Andre kolonne kan være ett navn per rad, eller en liste med navn (collect / array_agg).
 */
interface ParOppgave {
    val sql: String
    val cypher: String
    fun mongo(db: MongoDatabase): Collection<Pair<String, String>>
}
