package de.unisaarland.cs.se.selab.environment.incident

import de.unisaarland.cs.se.selab.enums.IncidentType
import de.unisaarland.cs.se.selab.tile.Tile

/**
 * abstract class for all incidents.
 *
 * Each incident represents an event that occurs at a given tick
 * and affects one or more tiles, machines depending on its type.
 *
 * @property id unique identifier of the incident
 * @property tick the tick at which this incident happens
 * @property location the central tile where this incident starts
 * @property radius the radius around the location that is affected
 * @property incidentType the specific type of the incident ( DROUGHT, BROKEN_MACHINE....)
 */
abstract class Incident(
    private val id: Int,
    private val tick: Int,
    private val location: Tile?, // no location for broken_machine
    private val radius: Int,
    private val incidentType: IncidentType
) {

    /**
     * Returns the unique identifier of this incident.
     */
    fun id(): Int = id

    /**
     * Returns the central tile where this incident originates.
     */
    fun location(): Tile? = location

    /**
     * Returns the radius around the location that is affected by this incident.
     */
    fun radius(): Int = radius

    /**
     * Returns the tick at which this incident occurs.
     */
    fun tick(): Int = tick

    /**
     * Returns the type of this incident ( DROUGHT, BROKEN_MACHINE....).
     */
    fun incidentType(): IncidentType = incidentType

    /** Subclasses must implement execute to apply the specific incident logic. */
    abstract fun execute(): Unit
}
