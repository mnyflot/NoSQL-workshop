package workshop

/**
 * Riktige svar, regnet ut i vanlig Kotlin rett fra CSV-filene.
 * Endrer du datasettet, følger fasiten automatisk med.
 */
class Forventet(private val d: Datasett) {
    private val kari = d.consultants.single { it.name == "Kari Nordmann" }

    private fun navn(konsulentId: Int) = d.consultant(konsulentId).name

    private fun kanSkill(skillNavn: String): Set<Int> {
        val skillId = d.skills.single { it.name == skillNavn }.id
        return d.consultantSkills.filter { it.skillId == skillId }.map { it.consultantId }.toSet()
    }

    /** Alle som har vært på minst ett prosjekt sammen med [konsulentId], uten personen selv. */
    private fun kolleger(konsulentId: Int): Set<Int> {
        val prosjekter = d.assignments.filter { it.consultantId == konsulentId }.map { it.projectId }.toSet()
        return d.assignments
            .filter { it.projectId in prosjekter && it.consultantId != konsulentId }
            .map { it.consultantId }
            .toSet()
    }

    fun oppgave0(): List<String> = d.skills.filter { it.category == "Database" }.map { it.name }

    fun oppgave1(): List<String> = kanSkill("Kotlin").map(::navn)

    fun oppgave2(): List<Pair<String, Int>> =
        d.customers
            .map { kunde -> kunde.name to d.projects.count { it.customerId == kunde.id } }
            .sortedWith(compareByDescending<Pair<String, Int>> { it.second }.thenBy { it.first })

    fun oppgave3(): List<String> = kolleger(kari.id).map(::navn)

    fun oppgave4(): Set<Pair<String, String>> {
        val rust = kanSkill("Rust")
        return kolleger(kari.id).flatMap { introdusent ->
            kolleger(introdusent)
                .filter { it != kari.id && it in rust }
                .map { ekspert -> navn(introdusent) to navn(ekspert) }
        }.toSet()
    }
}
