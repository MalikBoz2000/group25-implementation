package de.unisaarland.cs.se.selab.handlers

import de.unisaarland.cs.se.selab.environment.incident.Incident

/** */
class IncidentHandler(
    private val incidentByTick: MutableMap<Int, MutableList<Incident>>
) {

    /** */
    fun executeIncident(tick: Int) {
        val incidentsHappening = incidentByTick[tick] ?: return

        incidentsHappening.sortedBy { it.getId() }
            .forEach { it.execute() } // we call execute based on the incident
    }
}
