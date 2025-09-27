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
    var soilMoisture: Int = 0, // initialised to 0
    val maxSoilMoisture: Int = 0,
    var sunlight: Int = 0,
    val farmId: Int = -1,
    val missedActions: MutableList<ActionType> = mutableListOf(),
    val incidentsApplied: MutableList<Incident> = mutableListOf(),
    var airflowDirection: Direction? = null,
    var plant: Plant? = null,
    val possiblePlants: Set<PlantType>? = emptySet(),
    val shed: Boolean = false,
    val shape: Shape,
    val neighbors: MutableMap<Direction, Tile> = mutableMapOf(),
    var fallowUntil: Int = -1
) {
    override fun toString(): String {
        return "Tile $id"
    }
}

