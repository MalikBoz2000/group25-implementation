package de.unisaarland.cs.se.selab.environment.incident

import de.unisaarland.cs.se.selab.enums.IncidentType
import de.unisaarland.cs.se.selab.tile.Tile

/** abstract class incident that has all common properties and has the execute method */
abstract class Incident(
    private val id: Int,
    private val tick: Int,
    private val location: Tile,
    private val radius: Int,
    private val incidentType: IncidentType
) {

    fun id(): Int = id
    fun location(): Tile = location
    fun radius(): Int = radius
    fun tick(): Int = tick
    fun incidentType(): IncidentType = incidentType

    /** command pattern for executing incidents */
    abstract fun execute(): Unit
}
