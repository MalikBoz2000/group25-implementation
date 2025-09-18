package de.unisaarland.cs.se.selab.environment.incident

import de.unisaarland.cs.se.selab.enums.IncidentType
import de.unisaarland.cs.se.selab.environment.Cloud
import de.unisaarland.cs.se.selab.tile.Tile

class CloudCreation(
    id: Int,
    tick: Int,
    location: Tile,
    radius: Int,
    private val cloudsById: MutableMap<Int, Cloud>,
    private val duration: Int,
    incidentType: IncidentType

) : Incident(id, tick, location, radius, incidentType) {

    init {
        require(duration > 0 || duration == -1) {
        }
    }

    override fun execute() {
    }
}
