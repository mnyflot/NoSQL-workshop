package workshop.seed

import workshop.Datasett
import java.io.File

/*
 * Genererer seed-filene for alle tre databasene fra CSV-filene i data/:
 *
 *   seed/postgres/01-skjema-og-data.sql
 *   seed/mongo/seed.js
 *   seed/neo4j/seed.cypher
 *
 * Kjør med ./gradlew genererSeed etter at du har endret CSV-filene.
 * (seed/postgres/02-timesheet.sql er skrevet for hånd og genereres ikke.)
 */

private const val GENERERT = "GENERERT FIL – ikke rediger. Endre data/*.csv og kjør ./gradlew genererSeed."

fun main() {
    val d = Datasett.les()
    skriv("seed/postgres/01-skjema-og-data.sql", postgres(d))
    skriv("seed/mongo/seed.js", mongo(d))
    skriv("seed/neo4j/seed.cypher", neo4j(d))
}

private fun skriv(sti: String, innhold: String) {
    val fil = File(sti)
    fil.parentFile.mkdirs()
    fil.writeText(innhold, Charsets.UTF_8)
    println("Skrev $sti")
}

// ---------- PostgreSQL ----------

private fun sql(verdi: Any): String = when (verdi) {
    is Number -> verdi.toString()
    else -> "'" + verdi.toString().replace("'", "''") + "'"
}

private fun insert(tabell: String, kolonner: List<String>, rader: List<List<Any>>): String =
    "INSERT INTO $tabell (${kolonner.joinToString()}) VALUES\n" +
        rader.joinToString(",\n") { rad -> "  (" + rad.joinToString { sql(it) } + ")" } + ";\n"

private fun postgres(d: Datasett): String = buildString {
    appendLine("-- $GENERERT")
    appendLine()
    appendLine(
        """
        CREATE TABLE customer (
          id       integer PRIMARY KEY,
          name     text NOT NULL UNIQUE,
          industry text NOT NULL
        );

        CREATE TABLE project (
          id          integer PRIMARY KEY,
          name        text NOT NULL,
          customer_id integer NOT NULL REFERENCES customer (id),
          start_year  integer NOT NULL
        );

        CREATE TABLE consultant (
          id    integer PRIMARY KEY,
          name  text NOT NULL,
          title text NOT NULL
        );

        CREATE TABLE skill (
          id       integer PRIMARY KEY,
          name     text NOT NULL UNIQUE,
          category text NOT NULL
        );

        -- Mange-til-mange: hvem kan hva, og hvor godt (1–5)
        CREATE TABLE consultant_skill (
          consultant_id integer NOT NULL REFERENCES consultant (id),
          skill_id      integer NOT NULL REFERENCES skill (id),
          level         integer NOT NULL CHECK (level BETWEEN 1 AND 5),
          PRIMARY KEY (consultant_id, skill_id)
        );

        -- Mange-til-mange: hvem har jobbet på hvilket prosjekt
        CREATE TABLE assignment (
          consultant_id integer NOT NULL REFERENCES consultant (id),
          project_id    integer NOT NULL REFERENCES project (id),
          role          text NOT NULL,
          PRIMARY KEY (consultant_id, project_id)
        );
        """.trimIndent(),
    )
    appendLine()
    append(insert("customer", listOf("id", "name", "industry"), d.customers.map { listOf(it.id, it.name, it.industry) }))
    appendLine()
    append(insert("project", listOf("id", "name", "customer_id", "start_year"), d.projects.map { listOf(it.id, it.name, it.customerId, it.startYear) }))
    appendLine()
    append(insert("consultant", listOf("id", "name", "title"), d.consultants.map { listOf(it.id, it.name, it.title) }))
    appendLine()
    append(insert("skill", listOf("id", "name", "category"), d.skills.map { listOf(it.id, it.name, it.category) }))
    appendLine()
    append(insert("consultant_skill", listOf("consultant_id", "skill_id", "level"), d.consultantSkills.map { listOf(it.consultantId, it.skillId, it.level) }))
    appendLine()
    append(insert("assignment", listOf("consultant_id", "project_id", "role"), d.assignments.map { listOf(it.consultantId, it.projectId, it.role) }))
}

// ---------- MongoDB ----------

private fun js(verdi: Any?): String = when (verdi) {
    null -> "null"
    is Number -> verdi.toString()
    is String -> "\"" + verdi.replace("\\", "\\\\").replace("\"", "\\\"") + "\""
    is Map<*, *> -> verdi.entries.joinToString(", ", "{ ", " }") { (k, v) -> "$k: ${js(v)}" }
    is List<*> -> verdi.joinToString(", ", "[", "]") { js(it) }
    else -> error("Ukjent type: $verdi")
}

private fun insertMany(samling: String, dokumenter: List<Map<String, Any?>>): String =
    "db.$samling.insertMany([\n" + dokumenter.joinToString(",\n") { "  " + js(it) } + "\n]);\n"

private fun mongo(d: Datasett): String = buildString {
    appendLine("// $GENERERT")
    appendLine("//")
    appendLine("// Kjøres av mongosh første gang containeren starter (docker-entrypoint-initdb.d).")
    appendLine("// Modellen er bevisst dokumentorientert: kompetanse og prosjekter er bygd inn i hver konsulent,")
    appendLine("// og kundenavnet er kopiert inn i hvert prosjekt. Det gjør noen spørringer enkle og andre vanskelige.")
    appendLine()
    appendLine("db = db.getSiblingDB(\"workshop\");")
    appendLine("[\"customers\", \"projects\", \"consultants\", \"skills\"].forEach((c) => db.getCollection(c).drop());")
    appendLine()
    append(insertMany("customers", d.customers.map { mapOf("_id" to it.id, "name" to it.name, "industry" to it.industry) }))
    appendLine()
    append(insertMany("skills", d.skills.map { mapOf("_id" to it.id, "name" to it.name, "category" to it.category) }))
    appendLine()
    append(
        insertMany(
            "projects",
            d.projects.map { p ->
                val kunde = d.customer(p.customerId)
                mapOf(
                    "_id" to p.id,
                    "name" to p.name,
                    "startYear" to p.startYear,
                    "customer" to mapOf("_id" to kunde.id, "name" to kunde.name),
                )
            },
        ),
    )
    appendLine()
    append(
        insertMany(
            "consultants",
            d.consultants.map { c ->
                mapOf(
                    "_id" to c.id,
                    "name" to c.name,
                    "title" to c.title,
                    "skills" to d.consultantSkills.filter { it.consultantId == c.id }.map { cs ->
                        val skill = d.skill(cs.skillId)
                        mapOf("name" to skill.name, "category" to skill.category, "level" to cs.level)
                    },
                    "projects" to d.assignments.filter { it.consultantId == c.id }.map { a ->
                        mapOf("projectId" to a.projectId, "name" to d.project(a.projectId).name, "role" to a.role)
                    },
                )
            },
        ),
    )
    appendLine()
    appendLine("db.consultants.createIndex({ name: 1 });")
    appendLine("print(`Seed ferdig: \${db.consultants.countDocuments()} konsulenter, \${db.projects.countDocuments()} prosjekter.`);")
}

// ---------- Neo4j ----------

private fun cypher(verdi: Any?): String = when (verdi) {
    null -> "null"
    is Number -> verdi.toString()
    is String -> "'" + verdi.replace("\\", "\\\\").replace("'", "\\'") + "'"
    is Map<*, *> -> verdi.entries.joinToString(", ", "{", "}") { (k, v) -> "$k: ${cypher(v)}" }
    else -> error("Ukjent type: $verdi")
}

private fun unwind(rader: List<Map<String, Any?>>, resten: String): String =
    "UNWIND [\n" + rader.joinToString(",\n") { "  " + cypher(it) } + "\n] AS row\n$resten;\n"

private fun neo4j(d: Datasett): String = buildString {
    appendLine("// $GENERERT")
    appendLine("//")
    appendLine("// Kjøres av tjenesten neo4j-seed i docker-compose.yml hver gang du kjører `docker compose up`.")
    appendLine("// Den sletter alt først, så den kan trygt kjøres flere ganger.")
    appendLine()
    appendLine("MATCH (n) DETACH DELETE n;")
    appendLine()
    appendLine("CREATE CONSTRAINT customer_id IF NOT EXISTS FOR (n:Customer) REQUIRE n.id IS UNIQUE;")
    appendLine("CREATE CONSTRAINT project_id IF NOT EXISTS FOR (n:Project) REQUIRE n.id IS UNIQUE;")
    appendLine("CREATE CONSTRAINT consultant_id IF NOT EXISTS FOR (n:Consultant) REQUIRE n.id IS UNIQUE;")
    appendLine("CREATE CONSTRAINT skill_id IF NOT EXISTS FOR (n:Skill) REQUIRE n.id IS UNIQUE;")
    appendLine("CREATE INDEX consultant_name IF NOT EXISTS FOR (n:Consultant) ON (n.name);")
    appendLine("CREATE INDEX skill_name IF NOT EXISTS FOR (n:Skill) ON (n.name);")
    appendLine()
    append(
        unwind(
            d.customers.map { mapOf("id" to it.id, "name" to it.name, "industry" to it.industry) },
            "CREATE (:Customer {id: row.id, name: row.name, industry: row.industry})",
        ),
    )
    appendLine()
    append(
        unwind(
            d.projects.map { mapOf("id" to it.id, "name" to it.name, "startYear" to it.startYear, "customerId" to it.customerId) },
            "MATCH (cu:Customer {id: row.customerId})\nCREATE (cu)-[:ORDERED]->(:Project {id: row.id, name: row.name, startYear: row.startYear})",
        ),
    )
    appendLine()
    append(
        unwind(
            d.consultants.map { mapOf("id" to it.id, "name" to it.name, "title" to it.title) },
            "CREATE (:Consultant {id: row.id, name: row.name, title: row.title})",
        ),
    )
    appendLine()
    append(
        unwind(
            d.skills.map { mapOf("id" to it.id, "name" to it.name, "category" to it.category) },
            "CREATE (:Skill {id: row.id, name: row.name, category: row.category})",
        ),
    )
    appendLine()
    append(
        unwind(
            d.consultantSkills.map { mapOf("consultantId" to it.consultantId, "skillId" to it.skillId, "level" to it.level) },
            "MATCH (c:Consultant {id: row.consultantId}), (s:Skill {id: row.skillId})\nCREATE (c)-[:HAS_SKILL {level: row.level}]->(s)",
        ),
    )
    appendLine()
    append(
        unwind(
            d.assignments.map { mapOf("consultantId" to it.consultantId, "projectId" to it.projectId, "role" to it.role) },
            "MATCH (c:Consultant {id: row.consultantId}), (p:Project {id: row.projectId})\nCREATE (c)-[:WORKED_ON {role: row.role}]->(p)",
        ),
    )
    appendLine()
    appendLine("MATCH (c:Consultant) RETURN 'Seed ferdig: ' + toString(count(c)) + ' konsulenter' AS status;")
}
