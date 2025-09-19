package de.unisaarland.cs.se.selab.environment.incident

import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.enums.IncidentType
import de.unisaarland.cs.se.selab.farm.Machine
import de.unisaarland.cs.se.selab.tile.Tile

/**
 * Incident type representing a broken machine incident.
 *
 * machine on the given tile becomes unavailable for a number of ticks
 * or permanently depending on the duration.
 *
 */
class BrokenMachine(
    id: Int,
    tick: Int,
    location: Tile?,
    radius: Int,
    var machine: Machine,
    val duration: Int,
    incidentType: IncidentType

) : Incident(id, tick, location, radius, incidentType) {

    /**
     * executes the BrokenMachine incident.
     *
     * - if the machine is not on the given tile, nothing happens.
     * - if duration = -1, the machine is permanently disabled.
     * - if duration > 0, the machine is disabled until (tick + duration).
     * - Logs the affected tile.
     */
    override fun execute() {
        val affectedTile = location()

        if (machine.currentLocation != affectedTile) {
            return
        }

        if (duration == -1) {
            // machine is permanently broken
            machine.brokenUntil = -1
            machine.isAvailable = false
        } else if (duration > 0) {
            // we set broken until to tick + duration
            machine.brokenUntil = tick() + duration
            machine.isAvailable = false
        }

        Logger.logIncident(this, mutableListOf(affectedTile))
    }
}
