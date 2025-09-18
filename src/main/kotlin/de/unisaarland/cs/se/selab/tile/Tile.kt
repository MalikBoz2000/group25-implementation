package de.unisaarland.cs.se.selab.tile
import de.unisaarland.cs.se.selab.environment.incident.Incident
import de.unisaarland.cs.se.selab.enums.*


data class Tile(
    val id: Int,
    val coordinates: Coordinates,
    val category: TileCategory,
    var soilMoisture: Int,
    val maxSoilMoisture: Int,
    var sunlight: Int = 0,  //initialised to 0
    val farmId: Int, //val cuz it doesnt change after initialised
    val missedActions: MutableList<ActionType>,
    val incidentsApplied: MutableList<Incident>,
    var airflowDirection: Direction?,
    var plant: Plant?,
    val possiblePlants: Set<PlantType>,
    val shed: Boolean = false,
    val shape: Shape,
    val neighbors: MutableMap<Direction, Tile> = mutableMapOf(),
)
