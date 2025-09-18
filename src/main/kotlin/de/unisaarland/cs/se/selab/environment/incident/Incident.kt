package de.unisaarland.cs.se.selab.environment.incident

import de.unisaarland.cs.se.selab.enums.IncidentType
import de.unisaarland.cs.se.selab.tile.Tile

abstract class Incident(
    private val id: Int,
    private val tick: Int,
    private val location: Tile,
    private val radius: Int,
    private val incidentType: IncidentType
) {

    fun getId(): Int = id
    fun getLocation(): Tile = location
    fun getRadius(): Int = radius
    fun getTick(): Int = tick
    fun getIncidentType(): IncidentType = incidentType

    /** command pattern for executing incidents */
    abstract fun execute(): Unit
}
