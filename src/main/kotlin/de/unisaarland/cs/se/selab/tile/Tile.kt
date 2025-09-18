package de.unisaarland.cs.se.selab.tile
import de.unisaarland.cs.se.selab.enums.ActionType
import de.unisaarland.cs.se.selab.enums.Direction
import de.unisaarland.cs.se.selab.enums.PlantType
import de.unisaarland.cs.se.selab.enums.Shape
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.environment.incident.Incident

/**
 * building block of map
 */
data class Tile(
    val id: Int,
    val coordinates: Coordinates,
    var category: TileCategory,
    var soilMoisture: Int,
    val maxSoilMoisture: Int,
    var sunlight: Int = 0, // initialised to 0
    val farmId: Int, // val cuz it doesn't change after initialised
    val missedActions: MutableList<ActionType>,
    val incidentsApplied: MutableList<Incident>,
    var airflowDirection: Direction?,
    var plant: Plant?,
    val possiblePlants: Set<PlantType>,
    val shed: Boolean = false,
    val shape: Shape,
    val neighbors: MutableMap<Direction, Tile> = mutableMapOf(),
)
