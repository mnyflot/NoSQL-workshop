package fasit

/*
 * FASIT – ikke kikk før dere har prøvd selv!
 *
 * Brukes av ./gradlew sjekkOppsett for å kontrollere at databasene og dataene er på plass.
 * Forklaringer og alternative løsninger står i FASIT.md.
 */

import com.mongodb.client.model.Filters
import com.mongodb.kotlin.client.MongoDatabase
import oppgaver.Oppgave0
import org.bson.Document
import workshop.NavneOppgave
import workshop.ParOppgave
import workshop.TelleOppgave

/** Gjør om en JSON-liste med aggregeringssteg til det driveren vil ha. */
private fun pipeline(json: String): List<Document> =
    Document.parse("{\"steg\": $json}").getList("steg", Document::class.java)

object Fasit0 : NavneOppgave by Oppgave0

object Fasit1 : NavneOppgave {
    override val sql = """
        SELECT c.name
        FROM consultant c
        JOIN consultant_skill cs ON cs.consultant_id = c.id
        JOIN skill s ON s.id = cs.skill_id
        WHERE s.name = 'Kotlin'
    """

    override val cypher = """
        MATCH (c:Consultant)-[:HAS_SKILL]->(:Skill {name: 'Kotlin'})
        RETURN c.name
    """

    override fun mongo(db: MongoDatabase): Collection<String> =
        db.getCollection<Document>("consultants")
            .find(Filters.eq("skills.name", "Kotlin"))
            .toList()
            .map { it.getString("name") }
}

// Bruker $lookup fra customers for å få med kunden uten prosjekter.
// Den enkle varianten (group på projects) står i FASIT.md.
val OPPGAVE2_PIPELINE = $$"""
[
  {"$lookup": {"from": "projects", "localField": "_id", "foreignField": "customer._id", "as": "projects"}},
  {"$project": {"_id": 0, "customer": "$name", "projects": {"$size": "$projects"}}},
  {"$sort": {"projects": -1, "customer": 1}}
]
"""

object Fasit2 : TelleOppgave {
    override val sql = """
        SELECT cu.name, count(p.id) AS projects
        FROM customer cu
        LEFT JOIN project p ON p.customer_id = cu.id
        GROUP BY cu.name
        ORDER BY projects DESC, cu.name
    """

    override val cypher = """
        MATCH (cu:Customer)
        OPTIONAL MATCH (cu)-[:ORDERED]->(p:Project)
        RETURN cu.name AS customer, count(p) AS projects
        ORDER BY projects DESC, customer
    """

    override fun mongo(db: MongoDatabase): List<Pair<String, Int>> =
        db.getCollection<Document>("customers")
            .aggregate(pipeline(OPPGAVE2_PIPELINE))
            .toList()
            .map { it.getString("customer") to it.getInteger("projects") }
}

object Fasit3 : NavneOppgave {
    override val sql = """
        SELECT DISTINCT colleague.name
        FROM consultant kari
        JOIN assignment a1 ON a1.consultant_id = kari.id
        JOIN assignment a2 ON a2.project_id = a1.project_id AND a2.consultant_id <> kari.id
        JOIN consultant colleague ON colleague.id = a2.consultant_id
        WHERE kari.name = 'Kari Nordmann'
    """

    override val cypher = """
        MATCH (kari:Consultant {name: 'Kari Nordmann'})-[:WORKED_ON]->(:Project)<-[:WORKED_ON]-(colleague:Consultant)
        RETURN DISTINCT colleague.name
    """

    // To spørringer etter hverandre: først Karis prosjekter, så alle andre på de prosjektene.
    override fun mongo(db: MongoDatabase): Collection<String> {
        val consultants = db.getCollection<Document>("consultants")
        val kari = consultants.find(Filters.eq("name", "Kari Nordmann")).first()
        val prosjekter = kari.getList("projects", Document::class.java).map { it.getInteger("projectId") }
        return consultants
            .find(Filters.and(Filters.`in`("projects.projectId", prosjekter), Filters.ne("_id", kari["_id"])))
            .toList()
            .map { it.getString("name") }
    }
}

// Tre hopp som to $lookup-er på samme samling: Kari → prosjekt → kollega → prosjekt → ekspert.
// Hver $unwind gjør én liste om til ett dokument per element, så hver $lookup slår opp ett prosjekt.
// Det virker, men leses tungt. Sammenlign med Cypher-mønsteret i Fasit4.
val OPPGAVE4_PIPELINE = $$"""
[
  {"$match": {"name": "Kari Nordmann"}},
  {"$unwind": "$projects"},
  {"$lookup": {"from": "consultants", "localField": "projects.projectId", "foreignField": "projects.projectId", "as": "intro"}},
  {"$unwind": "$intro"},
  {"$match": {"$expr": {"$ne": ["$intro._id", "$_id"]}}},
  {"$unwind": "$intro.projects"},
  {"$lookup": {"from": "consultants", "localField": "intro.projects.projectId", "foreignField": "projects.projectId", "as": "expert"}},
  {"$unwind": "$expert"},
  {"$match": {"expert.skills.name": "Rust", "$expr": {"$and": [{"$ne": ["$expert._id", "$_id"]}, {"$ne": ["$expert._id", "$intro._id"]}]}}},
  {"$group": {"_id": {"introducer": "$intro.name", "expert": "$expert.name"}}},
  {"$project": {"_id": 0, "introducer": "$_id.introducer", "expert": "$_id.expert"}}
]
"""

object Fasit4 : ParOppgave {
    override val sql = """
        SELECT intro.name AS introducer, array_agg(DISTINCT expert.name) AS experts
        FROM consultant kari
        JOIN assignment a1 ON a1.consultant_id = kari.id
        JOIN assignment a2 ON a2.project_id = a1.project_id AND a2.consultant_id <> kari.id
        JOIN consultant intro ON intro.id = a2.consultant_id
        JOIN assignment a3 ON a3.consultant_id = intro.id
        JOIN assignment a4 ON a4.project_id = a3.project_id AND a4.consultant_id NOT IN (kari.id, intro.id)
        JOIN consultant expert ON expert.id = a4.consultant_id
        JOIN consultant_skill cs ON cs.consultant_id = expert.id
        JOIN skill s ON s.id = cs.skill_id AND s.name = 'Rust'
        WHERE kari.name = 'Kari Nordmann'
        GROUP BY intro.name
    """

    override val cypher = """
        MATCH (kari:Consultant {name: 'Kari Nordmann'})-[:WORKED_ON]->(:Project)<-[:WORKED_ON]-(intro:Consultant)
              -[:WORKED_ON]->(:Project)<-[:WORKED_ON]-(expert:Consultant)-[:HAS_SKILL]->(:Skill {name: 'Rust'})
        WHERE expert <> kari
        RETURN intro.name AS introducer, collect(DISTINCT expert.name) AS experts
    """

    override fun mongo(db: MongoDatabase): Collection<Pair<String, String>> =
        db.getCollection<Document>("consultants")
            .aggregate(pipeline(OPPGAVE4_PIPELINE))
            .toList()
            .map { it.getString("introducer") to it.getString("expert") }
}
