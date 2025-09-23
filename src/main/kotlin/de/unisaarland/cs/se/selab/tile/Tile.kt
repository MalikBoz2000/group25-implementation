package de.unisaarland.cs.se.selab.tile
import de.unisaarland.cs.se.selab.enums.ActionType
import de.unisaarland.cs.se.selab.enums.Direction
import de.unisaarland.cs.se.selab.enums.PlantType
import de.unisaarland.cs.se.selab.enums.Shape
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.environment.incident.Incident

/**
 * Represents Tile as in Class diagram.
 *
 * @property id A unique integer identifier for each Tile.
 * @property coordinates object representing the tile's location.
 * @property category enum representing the tile's category (e.g., Plantation, Meadow, etc.).
 * @property soilMoisture integer representing the tile's current soil moisture.
 * @property maxSoilMoisture integer representing the tile's maximum soil moisture.
 * @property sunlight integer representing the tile's current sunlight.
 * @property farmId integer representing the farm ID the tile is assigned to (only valid for
 * Farmstead, Plantation and Field tile instances).
 * @property missedActions A mutable list of [ActionType], representing the actions that
 * have not been performed on the tile.
 * @property incidentsApplied A mutable list of [Incident], representing the incidents
 * that have been applied on the tile only applicable for BeeHappy and Animal Attack to derive
 * effect percentage.
 * @property airflowDirection enum representing the tile's airflow direction (not valid for VillageTile).
 */

data class Tile(
    val id: Int,
    val coordinates: Coordinates,
    var category: TileCategory, // needs to be var, as it can be changed by the City Expansion
    var soilMoisture: Int,
    val maxSoilMoisture: Int,
    var sunlight: Int = 0, // initialised to 0
    val farmId: Int, // val cuz it doesn't change after initialised
    val missedActions: MutableList<ActionType>,
    val incidentsApplied: MutableList<Incident>,
    val airflowDirection: Direction?,
    var plant: Plant?,
    val possiblePlants: Set<PlantType>?,
    val shed: Boolean = false,
    val shape: Shape,
    val neighbors: MutableMap<Direction, Tile> = mutableMapOf(),
    var fallowUntil: Int = -1
)
