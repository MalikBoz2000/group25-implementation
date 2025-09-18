package de.unisaarland.cs.se.selab.environment.incident

import de.unisaarland.cs.se.selab.environment.Cloud
import de.unisaarland.cs.se.selab.environment.incident.Incident

class CloudCreation(
    id: Int,
    tick: Int,
    location: Tile,
    radius: Int,
    private val cloudsById: MutableMap<Int, Cloud>,
    private val duration: Int

) : Incident(id, tick, location, radius) {

    init {
        require(duration > 0 || duration == -1) {

        }
    }

    override fun execute(): Unit {

    }
}