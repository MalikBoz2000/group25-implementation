package de.unisaarland.cs.se.selab.environment.incident

import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.enums.IncidentType
import de.unisaarland.cs.se.selab.farm.Machine
import de.unisaarland.cs.se.selab.tile.Tile

/** This is an incident of BrokenMachine that shows when machine stop working
 * till a fixed time or be broken for the rest of the simulation  */

class BrokenMachine(
    id: Int,
    tick: Int,
    location: Tile,
    radius: Int,
    var machine: Machine,
    val duration: Int,
    incidentType: IncidentType

) : Incident(id, tick, location, radius, incidentType) {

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
