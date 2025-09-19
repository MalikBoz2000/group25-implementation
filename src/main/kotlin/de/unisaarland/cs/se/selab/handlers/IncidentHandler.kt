package de.unisaarland.cs.se.selab.handlers

import de.unisaarland.cs.se.selab.environment.incident.Incident

/**
 * handles and executes incidents in the simulation.
 *
 * Incidents are stored by the tick in which they occur.
 * when a tick is executed, all incidents scheduled for that tick
 * are executed in ascending order of their IDs.
 *
 * @property incidentByTick mapping from tick number to the list of incidents
 */
class IncidentHandler(
    private val incidentByTick: MutableMap<Int, MutableList<Incident>>
) {

    /**
     * executes all incidents scheduled for the given tick.
     *
     * incidents are sorted by their ID to ensure a consistent execution order.
     *
     * @param tick the current simulation tick
     */
    fun executeIncident(tick: Int) {
        val incidentsHappening = incidentByTick[tick] ?: return

        incidentsHappening.sortedBy { it.id() }
            .forEach { it.execute() } // we call execute based on the incident
    }
}
