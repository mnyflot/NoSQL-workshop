package workshop

import java.io.File

data class Customer(val id: Int, val name: String, val industry: String)
data class Project(val id: Int, val name: String, val customerId: Int, val startYear: Int)
data class Consultant(val id: Int, val name: String, val title: String)
data class Skill(val id: Int, val name: String, val category: String)
data class ConsultantSkill(val consultantId: Int, val skillId: Int, val level: Int)
data class Assignment(val consultantId: Int, val projectId: Int, val role: String)

/**
 * Datasettet slik det står i CSV-filene i data/. Dette er den ene sannhetskilden:
 * seed-filene for alle tre databasene genereres herfra (./gradlew genererSeed),
 * og sjekkeren regner ut riktige svar herfra.
 */
class Datasett(
    val customers: List<Customer>,
    val projects: List<Project>,
    val consultants: List<Consultant>,
    val skills: List<Skill>,
    val consultantSkills: List<ConsultantSkill>,
    val assignments: List<Assignment>,
) {
    fun customer(id: Int) = customers.single { it.id == id }
    fun project(id: Int) = projects.single { it.id == id }
    fun consultant(id: Int) = consultants.single { it.id == id }
    fun skill(id: Int) = skills.single { it.id == id }

    companion object {
        fun les(mappe: File = File("data")): Datasett {
            fun fil(navn: String) = lesCsv(File(mappe, navn))
            return Datasett(
                customers = fil("customers.csv").map {
                    Customer(it.int("id"), it.str("name"), it.str("industry"))
                },
                projects = fil("projects.csv").map {
                    Project(it.int("id"), it.str("name"), it.int("customer_id"), it.int("start_year"))
                },
                consultants = fil("consultants.csv").map {
                    Consultant(it.int("id"), it.str("name"), it.str("title"))
                },
                skills = fil("skills.csv").map {
                    Skill(it.int("id"), it.str("name"), it.str("category"))
                },
                consultantSkills = fil("consultant_skills.csv").map {
                    ConsultantSkill(it.int("consultant_id"), it.int("skill_id"), it.int("level"))
                },
                assignments = fil("assignments.csv").map {
                    Assignment(it.int("consultant_id"), it.int("project_id"), it.str("role"))
                },
            ).also { it.valider() }
        }
    }

    private fun valider() {
        fun sjekkUnik(navn: String, ider: List<Int>) =
            require(ider.size == ider.toSet().size) { "$navn: samme id brukt flere ganger" }
        sjekkUnik("customers.csv", customers.map { it.id })
        sjekkUnik("projects.csv", projects.map { it.id })
        sjekkUnik("consultants.csv", consultants.map { it.id })
        sjekkUnik("skills.csv", skills.map { it.id })
        projects.forEach { p ->
            require(customers.any { it.id == p.customerId }) { "projects.csv: ukjent customer_id ${p.customerId}" }
        }
        consultantSkills.forEach { cs ->
            require(consultants.any { it.id == cs.consultantId }) { "consultant_skills.csv: ukjent consultant_id ${cs.consultantId}" }
            require(skills.any { it.id == cs.skillId }) { "consultant_skills.csv: ukjent skill_id ${cs.skillId}" }
            require(cs.level in 1..5) { "consultant_skills.csv: level må være 1–5, fikk ${cs.level}" }
        }
        assignments.forEach { a ->
            require(consultants.any { it.id == a.consultantId }) { "assignments.csv: ukjent consultant_id ${a.consultantId}" }
            require(projects.any { it.id == a.projectId }) { "assignments.csv: ukjent project_id ${a.projectId}" }
        }
    }
}

private fun Map<String, String>.str(kolonne: String) =
    get(kolonne) ?: error("Mangler kolonnen «$kolonne»")

private fun Map<String, String>.int(kolonne: String) =
    str(kolonne).toIntOrNull() ?: error("Kolonnen «$kolonne» skal være et heltall, fikk «${str(kolonne)}»")

/** Enkel CSV-leser: komma som skilletegn, ingen anførselstegn. Verdier kan derfor ikke inneholde komma. */
private fun lesCsv(fil: File): List<Map<String, String>> {
    require(fil.exists()) { "Finner ikke ${fil.path}. Kjør kommandoen fra rotmappa i repoet." }
    val linjer = fil.readLines(Charsets.UTF_8).filter { it.isNotBlank() }
    val header = linjer.first().split(",").map { it.trim() }
    return linjer.drop(1).map { linje ->
        val verdier = linje.split(",").map { it.trim() }
        require(verdier.size == header.size) { "${fil.name}: feil antall kolonner i linja «$linje»" }
        header.zip(verdier).toMap()
    }
}
