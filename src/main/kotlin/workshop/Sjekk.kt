package workshop

import org.bson.Document
import kotlin.system.exitProcess

/*
 * Sjekker svarene i src/main/kotlin/oppgaver mot de tre databasene.
 *
 *   ./gradlew -q sjekk                 alle oppgaver
 *   ./gradlew -q sjekk -Poppgave=4     bare oppgave 4
 *   ./gradlew -q sjekkOppsett          kjører fasiten, for å se at databasene og dataene er på plass
 */

private enum class Db(val visning: String) { POSTGRES("PostgreSQL"), MONGO("MongoDB"), NEO4J("Neo4j") }

private sealed interface Utfall {
    data object IkkeBesvart : Utfall
    data object DatabaseNede : Utfall
    data class Riktig(val melding: String) : Utfall
    data class Feil(val melding: String) : Utfall
}

private class Oppgave(
    val nr: Int,
    val tittel: String,
    val sjekk: Map<Db, (Databaser) -> Utfall>,
)

fun main(args: Array<String>) {
    val brukFasit = "--fasit" in args
    val bareOppgave = args.firstNotNullOfOrNull { it.toIntOrNull() }

    val forventet = Forventet(Datasett.les())
    val oppgaver = listOf(
        navneOppgave(0, "Hvilke kompetanser er i kategorien «Database»? (ferdig løst eksempel)", last(0, brukFasit), forventet.oppgave0()),
        navneOppgave(1, "Hvilke konsulenter kan Kotlin?", last(1, brukFasit), forventet.oppgave1()),
        telleOppgave(2, "Hvor mange prosjekter har hver kunde bestilt, flest først?", last(2, brukFasit), forventet.oppgave2()),
        navneOppgave(3, "Hvem har jobbet på samme prosjekt som Kari Nordmann?", last(3, brukFasit), forventet.oppgave3()),
        parOppgave(4, "Hvem kan introdusere Kari for noen som kan Rust?", last(4, brukFasit), forventet.oppgave4()),
    ).filter { bareOppgave == null || it.nr == bareOppgave }

    if (oppgaver.isEmpty()) {
        println("Fant ingen oppgave nummer $bareOppgave. Velg et tall fra 0 til 4.")
        exitProcess(1)
    }

    println(if (brukFasit) "Sjekker oppsettet ved å kjøre fasiten mot databasene.\n" else "Sjekker svarene dine.\n")

    val utfall = mutableListOf<Utfall>()
    Databaser().use { db ->
        val nede = sjekkTilkobling(db)
        for (oppgave in oppgaver) {
            println("Oppgave ${oppgave.nr}: ${oppgave.tittel}")
            for (database in Db.entries) {
                val resultat = if (database in nede) Utfall.DatabaseNede else kjør { oppgave.sjekk.getValue(database)(db) }
                utfall += resultat
                println("  ${database.visning.padEnd(11)} ${vis(resultat)}")
            }
            println()
        }
    }

    val riktige = utfall.count { it is Utfall.Riktig }
    val feil = utfall.count { it is Utfall.Feil }
    val ubesvart = utfall.count { it is Utfall.IkkeBesvart }
    println("Riktig: $riktige av ${utfall.size}   Feil: $feil   Ikke besvart: $ubesvart")

    if (brukFasit) {
        if (riktige == utfall.size) {
            println("\nOppsettet virker. Alle tre databasene svarer, og dataene stemmer. 🎉")
        } else {
            println("\nNoe er galt med oppsettet. Se meldingene over.")
            exitProcess(1)
        }
    }
}

private fun vis(utfall: Utfall) = when (utfall) {
    is Utfall.Riktig -> "✅ riktig (${utfall.melding})"
    is Utfall.Feil -> "❌ ${utfall.melding}"
    Utfall.IkkeBesvart -> "⬜ ikke besvart ennå"
    Utfall.DatabaseNede -> "⚠️  hoppet over: databasen svarer ikke"
}

private fun kjør(sjekk: () -> Utfall): Utfall = try {
    sjekk()
} catch (e: NotImplementedError) {
    Utfall.IkkeBesvart
} catch (e: Exception) {
    Utfall.Feil(e.message?.lineSequence()?.firstOrNull()?.take(300) ?: e::class.simpleName.orEmpty())
}

private fun sjekkTilkobling(db: Databaser): Set<Db> {
    val hint = "Kjører databasene? Prøv `docker compose up -d` og se på `docker compose ps -a`."
    val nede = mutableSetOf<Db>()
    fun prøv(database: Db, tell: () -> Long) {
        try {
            if (tell() == 0L) {
                println("⚠️  ${database.visning} svarer, men har ingen konsulenter. Har seedingen kjørt? $hint")
                nede += database
            }
        } catch (e: Exception) {
            println("⚠️  Får ikke kontakt med ${database.visning}. $hint")
            println("    (${e.message?.lineSequence()?.firstOrNull()?.take(200)})")
            nede += database
        }
    }
    prøv(Db.POSTGRES) { (db.sql("SELECT count(*) FROM consultant").single().single() as Number).toLong() }
    prøv(Db.MONGO) { db.mongo().getCollection<Document>("consultants").countDocuments() }
    prøv(Db.NEO4J) { (db.cypher("MATCH (c:Consultant) RETURN count(c)").single().single() as Number).toLong() }
    if (nede.isNotEmpty()) println()
    return nede
}

@Suppress("UNCHECKED_CAST")
private fun <T> last(nr: Int, fasit: Boolean): T {
    val klassenavn = if (fasit) "fasit.Fasit$nr" else "oppgaver.Oppgave$nr"
    return Class.forName(klassenavn).getField("INSTANCE").get(null) as T
}

private fun ubesvart(spørring: String) = spørring.isBlank() || spørring.contains("TODO")

private fun navneOppgave(nr: Int, tittel: String, svar: NavneOppgave, forventet: List<String>) = Oppgave(
    nr, tittel,
    mapOf(
        Db.POSTGRES to { db: Databaser ->
            if (ubesvart(svar.sql)) Utfall.IkkeBesvart else sammenlignMengde(forventet, db.sql(svar.sql).førsteKolonne()) { it }
        },
        Db.MONGO to { db: Databaser -> sammenlignMengde(forventet, svar.mongo(db.mongo()).toList()) { it } },
        Db.NEO4J to { db: Databaser ->
            if (ubesvart(svar.cypher)) Utfall.IkkeBesvart else sammenlignMengde(forventet, db.cypher(svar.cypher).førsteKolonne()) { it }
        },
    ),
)

private fun telleOppgave(nr: Int, tittel: String, svar: TelleOppgave, forventet: List<Pair<String, Int>>) = Oppgave(
    nr, tittel,
    mapOf(
        Db.POSTGRES to { db: Databaser ->
            if (ubesvart(svar.sql)) Utfall.IkkeBesvart else sammenlignTelling(forventet, db.sql(svar.sql).somTelling())
        },
        Db.MONGO to { db: Databaser -> sammenlignTelling(forventet, svar.mongo(db.mongo())) },
        Db.NEO4J to { db: Databaser ->
            if (ubesvart(svar.cypher)) Utfall.IkkeBesvart else sammenlignTelling(forventet, db.cypher(svar.cypher).somTelling())
        },
    ),
)

private fun parOppgave(nr: Int, tittel: String, svar: ParOppgave, forventet: Set<Pair<String, String>>) = Oppgave(
    nr, tittel,
    mapOf(
        Db.POSTGRES to { db: Databaser ->
            if (ubesvart(svar.sql)) Utfall.IkkeBesvart else sammenlignMengde(forventet, db.sql(svar.sql).somPar(), ::visPar)
        },
        Db.MONGO to { db: Databaser -> sammenlignMengde(forventet, svar.mongo(db.mongo()).toList(), ::visPar) },
        Db.NEO4J to { db: Databaser ->
            if (ubesvart(svar.cypher)) Utfall.IkkeBesvart else sammenlignMengde(forventet, db.cypher(svar.cypher).somPar(), ::visPar)
        },
    ),
)

private fun visPar(par: Pair<String, String>) = "${par.first} → ${par.second}"

private fun List<List<Any?>>.førsteKolonne(): List<String> = map { it.firstOrNull().toString() }

private fun List<List<Any?>>.somTelling(): List<Pair<String, Int>> = map { rad ->
    require(rad.size >= 2) { "forventet to kolonner (navn, antall), fikk ${rad.size}" }
    val antall = rad[1] as? Number ?: throw IllegalArgumentException("andre kolonne skal være et tall, fikk «${rad[1]}»")
    rad[0].toString() to antall.toInt()
}

private fun List<List<Any?>>.somPar(): List<Pair<String, String>> = flatMap { rad ->
    require(rad.size >= 2) { "forventet to kolonner (introdusent, ekspert), fikk ${rad.size}" }
    val introdusent = rad[0].toString()
    when (val eksperter = rad[1]) {
        is Collection<*> -> eksperter.map { introdusent to it.toString() }
        else -> listOf(introdusent to eksperter.toString())
    }
}

private fun kort(navn: List<String>, maks: Int = 6) =
    if (navn.size <= maks) navn.joinToString() else navn.take(maks).joinToString() + " og ${navn.size - maks} til"

private fun <T> sammenlignMengde(forventet: Collection<T>, faktisk: List<T>, vis: (T) -> String): Utfall {
    val forventetSett = forventet.toSet()
    val faktiskSett = faktisk.toSet()
    val mangler = (forventetSett - faktiskSett).map(vis).sorted()
    val forMye = (faktiskSett - forventetSett).map(vis).sorted()
    val duplikater = faktisk.groupingBy { it }.eachCount().filterValues { it > 1 }.keys.map(vis).sorted()
    return when {
        mangler.isEmpty() && forMye.isEmpty() && duplikater.isEmpty() -> Utfall.Riktig("${faktisk.size} svar")
        mangler.isEmpty() && forMye.isEmpty() ->
            Utfall.Feil("riktige svar, men noen kommer flere ganger: ${kort(duplikater)}. Mangler det en DISTINCT?")
        else -> Utfall.Feil(
            listOfNotNull(
                mangler.takeIf { it.isNotEmpty() }?.let { "mangler ${kort(it)}" },
                forMye.takeIf { it.isNotEmpty() }?.let { "skal ikke ha med ${kort(it)}" },
            ).joinToString("; "),
        )
    }
}

private fun sammenlignTelling(forventet: List<Pair<String, Int>>, faktisk: List<Pair<String, Int>>): Utfall {
    fun List<Pair<String, Int>>.vis() = kort(map { "${it.first} ${it.second}" }, maks = 8)
    val forventetUtenNull = forventet.filter { it.second > 0 }
    val forventetNull = forventet.filter { it.second == 0 }
    val faktiskUtenNull = faktisk.filter { it.second > 0 }
    val faktiskNull = faktisk.filter { it.second == 0 }

    if (faktiskUtenNull != forventetUtenNull) {
        return if (faktiskUtenNull.toSet() == forventetUtenNull.toSet()) {
            Utfall.Feil("riktige tall, men feil rekkefølge. Sorter på antall, høyest først.")
        } else {
            Utfall.Feil("forventet ${forventetUtenNull.vis()}, fikk ${faktisk.vis()}")
        }
    }
    if (!forventetNull.containsAll(faktiskNull)) return Utfall.Feil("har med kunder med 0 som ikke finnes: ${faktiskNull.vis()}")
    if (faktisk.takeLast(faktiskNull.size) != faktiskNull) return Utfall.Feil("kunder med 0 prosjekter skal komme sist")
    return if (faktiskNull.size == forventetNull.size) {
        Utfall.Riktig("også med kunden uten prosjekter")
    } else {
        Utfall.Riktig("bonus: ${forventetNull.joinToString { it.first }} har 0 prosjekter. Klarer du å få med den også?")
    }
}
