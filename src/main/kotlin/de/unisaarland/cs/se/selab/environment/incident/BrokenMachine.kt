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
    location: Tile,
    var machine: Machine,
    val duration: Int,
    incidentType: IncidentType

) : Incident(id, tick, location, incidentType) {

    /**
     * executes the BrokenMachine incident.
     *
     * - if the machine is not on the given tile, nothing happens.
     * - if duration = -1, the machine is permanently disabled.
     * - if duration > 0, the machine is disabled until (tick + duration).
     * - Logs the affected tile.
     */
    override fun execute() {
//        val affectedTile = location()

//        if (machine.currentLocation != affectedTile) {
//            Logger.logIncident(this, mutableListOf())
//            return
//        }

        val oldBrokenUntil = machine.brokenUntil
//        var changed = false

        if (duration == -1) {
            if (oldBrokenUntil != Int.MAX_VALUE) {
                // machine is permanently broken
                machine.brokenUntil = Int.MAX_VALUE
//                changed = true
            }
        } else if (duration > 0) {
            val newUntil = tick() + duration
            if (newUntil > oldBrokenUntil) {
                // we set broken until to tick + duration
                machine.brokenUntil = newUntil
//                changed = true
            }
        }
//        if (changed) {
//            Logger.logIncident(this, mutableListOf(machine.currentLocation)) // tile really affected
//        } else {
//            Logger.logIncident(this, mutableListOf()) // incident happened but no change
//        }
        Logger.logIncident(this, mutableListOf(machine.currentLocation)) // tile really affected
    }

    /**
     * Makes a copy of BrokenMachine
     */
    fun copy(
        id: Int = this.id(),
        tick: Int = this.tick(),
        location: Tile = this.location(),
        machine: Machine = this.machine,
        duration: Int = this.duration,
        incidentType: IncidentType = this.incidentType()
    ): BrokenMachine {
        return BrokenMachine(
            id = id,
            tick = tick,
            location = location,
            machine = machine,
            duration = duration,
            incidentType = incidentType
        )
    }
}
