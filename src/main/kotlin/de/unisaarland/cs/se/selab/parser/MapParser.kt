package de.unisaarland.cs.se.selab.parser

import com.github.erosb.jsonsKema.JsonParser
import com.github.erosb.jsonsKema.SchemaLoader
import com.github.erosb.jsonsKema.Validator
import com.github.erosb.jsonsKema.ValidatorConfig
import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.enums.Direction
import de.unisaarland.cs.se.selab.enums.PlantType
import de.unisaarland.cs.se.selab.enums.Shape
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.tile.Coordinates
import de.unisaarland.cs.se.selab.tile.FieldPlant
import de.unisaarland.cs.se.selab.tile.Plant
import de.unisaarland.cs.se.selab.tile.PlantationPlant
import de.unisaarland.cs.se.selab.tile.Tile
import org.json.JSONArray
import org.json.JSONObject

/**
 * Parses a JSON representation of the game map into the internal SimulationData structure.
 *
 * Responsibilities:
 * - Validate JSON against the map schema.
 * - Parse individual tiles and their properties.
 * - Set up tile adjacencies and neighbor relationships.
 * - Validate map configuration rules (tile adjacencies, airflow, and farm ownership).
 *
 * @property data the SimulationData object where parsed tiles are stored
 */
class MapParser(private var data: SimulationData) {

    /**
     * Parse a JSON string into the map.
     * Returns true if parsing succeeded, false otherwise.
     */
    fun parse(jsonString: String, filename: String): Boolean {
        // JSON Schema Validation
        val schema = SchemaLoader.forURL("classpath://schema/map.schema").load()
        val validator = Validator.create(schema, ValidatorConfig())
        val jsonInstance = JsonParser(jsonString).parse()
        val failure = validator.validate(jsonInstance)
        if (failure != null) {
            Logger.logInitializeInfoInvalid(filename)
            return false
        }

        // JSON Parsing
        val json = JSONObject(jsonString)
        val tilesArray = json.getJSONArray("tiles")

        if (!parseTiles(tilesArray)) {
            Logger.logInitializeInfoInvalid(filename)
            return false
        }
        if (!setupAdjacencies()) {
            Logger.logInitializeInfoInvalid(filename)
            return false
        }
        if (!validateMapConfiguration()) {
            Logger.logInitializeInfoInvalid(filename)
            return false
        }

        // Everything went fine
        Logger.logInitializeInfoValid(filename)
        return true
    }

    // ---------------- Parsing ----------------

    private fun parseTiles(tilesArray: JSONArray): Boolean {
        for (i in 0 until tilesArray.length()) {
            val tileJson = tilesArray.getJSONObject(i)
            val tile = createTileFromJson(tileJson) ?: return false
            data.tilesById[tile.id] = tile
            data.tilesByCoordinates[tile.coordinates] = tile
        }
        return true
    }

    private fun createTileFromJson(tileJson: JSONObject): Tile? {
        val (id, coordinates, category) = parseBasicTileInfo(tileJson) ?: return null
        if (!validateTileBasics(id, coordinates, category)) return null

        val farmId = parseFarmInfo(tileJson, category) ?: return null
        val airflowDirection = parseAirflow(tileJson, category, coordinates)
        val capacity = parseCapacity(tileJson, category) ?: 0
        val plant = parsePlant(tileJson, category)
        val possiblePlants = parsePossiblePlants(tileJson, category, plant)
        val shed = parseShed(tileJson, category)

        val shape = if (coordinates.x % 2 == 0 && coordinates.y % 2 == 0) Shape.OCTAGONAL else Shape.SQUARE

        return Tile(
            id = id,
            coordinates = coordinates,
            category = category,
            soilMoisture = capacity,
            maxSoilMoisture = capacity,
            sunlight = 0,
            farmId = farmId,
            missedActions = mutableListOf(),
            incidentsApplied = mutableListOf(),
            airflowDirection = airflowDirection,
            plant = plant,
            possiblePlants = possiblePlants,
            shed = shed,
            shape = shape,
            neighbors = mutableMapOf()
        )
    }

    private fun parseBasicTileInfo(tileJson: JSONObject): Triple<Int, Coordinates, TileCategory>? {
        var result: Triple<Int, Coordinates, TileCategory>? = null

        val idCandidate = tileJson.optInt("id", -1)
        val coordJson = tileJson.optJSONObject("coordinates")
        val categoryStr = tileJson.optString("category", "")

        if (idCandidate >= 0 && coordJson != null && categoryStr.isNotEmpty()) {
            val x = coordJson.optInt("x", Int.MIN_VALUE)
            val y = coordJson.optInt("y", Int.MIN_VALUE)

            val category = runCatching { TileCategory.valueOf(categoryStr) }.getOrNull()
            if (x != Int.MIN_VALUE && y != Int.MIN_VALUE && category != null) {
                val coordinates = Coordinates(x, y)
                result = Triple(idCandidate, coordinates, category)
            }
        }

        return result
    }

    private fun parseFarmInfo(tileJson: JSONObject, category: TileCategory): Int? {
        return if (category in listOf(TileCategory.FARMSTEAD, TileCategory.FIELD, TileCategory.PLANTATION)) {
            val farmId = tileJson.optInt("farm", -1)
            farmId.takeIf { it >= 0 }
        } else {
            -1 // farmId = -1 means no farm
        }
    }

    private fun parseAirflow(tileJson: JSONObject, category: TileCategory, coordinates: Coordinates): Direction? {
        if (category == TileCategory.VILLAGE) return null
        val airflow = tileJson.optBoolean("airflow", false)
        if (!airflow) return null

        val dirDegrees = tileJson.optInt("direction", -1)
        if (dirDegrees == -1) return null

        val direction = runCatching { Direction.fromDegrees(dirDegrees) }.getOrNull() ?: return null
        return if (validateDirection(dirDegrees, coordinates)) direction else null
    }

    private fun parseCapacity(tileJson: JSONObject, category: TileCategory): Int? {
        if (category !in listOf(TileCategory.FIELD, TileCategory.PLANTATION)) return null
        val capacity = tileJson.optInt("capacity", 0)
        return capacity.takeIf { it > 0 }
    }

    private fun parsePlant(tileJson: JSONObject, category: TileCategory): Plant? {
        if (category !in listOf(TileCategory.FIELD, TileCategory.PLANTATION)) return null

        val plantTypeStr = tileJson.optString("plant", "")
        if (plantTypeStr.isEmpty()) return null

        val plantType = runCatching { PlantType.valueOf(plantTypeStr) }.getOrNull()
            ?: return null

        if (!validatePlantForCategory(plantType, category)) return null

        return when (category) {
            TileCategory.FIELD -> FieldPlant(type = plantType, currentHarvestEstimate = 0)
            TileCategory.PLANTATION -> PlantationPlant(
                type = plantType,
                currentHarvestEstimate = plantType.initialHarvestEstimate,
                lastCut = -1,
                lastMowed = -1,
                disabled = false
            )
            else -> null
        }
    }

    private fun parsePossiblePlants(
        tileJson: JSONObject,
        category: TileCategory,
        plant: Plant?
    ): Set<PlantType> {
        if (category != TileCategory.FIELD) return emptySet()

        val arr = tileJson.optJSONArray("possiblePlants") ?: return emptySet()

        val possiblePlants = (0 until arr.length())
            .mapNotNull { runCatching { PlantType.valueOf(arr.getString(it)) }.getOrNull() }
            .toSet()

        val validFieldPlants = setOf(
            PlantType.POTATO,
            PlantType.WHEAT,
            PlantType.OAT,
            PlantType.PUMPKIN
        )

        return if (possiblePlants.all { it in validFieldPlants } &&
            (plant?.type == null || plant.type in possiblePlants)
        ) {
            possiblePlants
        } else {
            emptySet()
        }
    }

    private fun parseShed(tileJson: JSONObject, category: TileCategory): Boolean {
        return category == TileCategory.FARMSTEAD && tileJson.optBoolean("shed", false)
    }

    // ---------------- Validation ----------------

    private fun validateTileBasics(id: Int, coordinates: Coordinates, category: TileCategory): Boolean {
        if (data.tilesById.containsKey(id)) return false
        if (data.tilesByCoordinates.containsKey(coordinates)) return false
        return validateCoordinateSystem(coordinates, category)
    }

    private fun validateCoordinateSystem(
        coordinates: Coordinates,
        category: TileCategory
    ): Boolean {
        val (x, y) = coordinates
        return when {
            x % 2 == 0 && y % 2 == 0 -> category in listOf(
                TileCategory.FIELD,
                TileCategory.PLANTATION,
                TileCategory.FOREST,
                TileCategory.ROAD,
                TileCategory.VILLAGE
            )
            x % 2 == 1 && y % 2 == 1 -> category in listOf(
                TileCategory.FARMSTEAD,
                TileCategory.MEADOW,
                TileCategory.FOREST,
                TileCategory.ROAD,
                TileCategory.VILLAGE
            )
            else -> false
        }
    }

    private fun validateDirection(direction: Int, coordinates: Coordinates): Boolean {
        val dir = runCatching { Direction.fromDegrees(direction) }.getOrNull() ?: return false
        val validDirections = if (coordinates.x % 2 == 1 && coordinates.y % 2 == 1) {
            listOf(Direction.NE, Direction.SE, Direction.SW, Direction.NW)
        } else {
            listOf(
                Direction.N,
                Direction.NE,
                Direction.E,
                Direction.SE,
                Direction.S,
                Direction.SW,
                Direction.W,
                Direction.NW
            )
        }
        return dir in validDirections
    }

    private fun validatePlantForCategory(
        plant: PlantType,
        category: TileCategory
    ): Boolean {
        return when (category) {
            TileCategory.FIELD -> plant in listOf(
                PlantType.POTATO,
                PlantType.WHEAT,
                PlantType.OAT,
                PlantType.PUMPKIN
            )
            TileCategory.PLANTATION -> plant in listOf(
                PlantType.APPLE,
                PlantType.GRAPE,
                PlantType.ALMOND,
                PlantType.CHERRY
            )
            else -> false
        }
    }

    private fun setupAdjacencies(): Boolean {
        for (tile in data.tilesById.values) {
            val neighbors = findNeighbors(tile.coordinates)
            for ((dir, coords) in neighbors) {
                data.tilesByCoordinates[coords]?.let { neighborTile -> tile.neighbors[dir] = neighborTile }
            }
        }
        return true
    }

    private fun findNeighbors(coordinates: Coordinates): Map<Direction, Coordinates> {
        val (x, y) = coordinates
        return if (x % 2 == 0 && y % 2 == 0) {
            mapOf(
                Direction.N to Coordinates(x, y - 2),
                Direction.NE to Coordinates(x + 1, y - 1),
                Direction.E to Coordinates(x + 2, y),
                Direction.SE to Coordinates(x + 1, y + 1),
                Direction.S to Coordinates(x, y + 2),
                Direction.SW to Coordinates(x - 1, y + 1),
                Direction.W to Coordinates(x - 2, y),
                Direction.NW to Coordinates(x - 1, y - 1)
            )
        } else {
            mapOf(
                Direction.NE to Coordinates(x + 1, y - 1),
                Direction.SE to Coordinates(x + 1, y + 1),
                Direction.SW to Coordinates(x - 1, y + 1),
                Direction.NW to Coordinates(x - 1, y - 1)
            )
        }
    }

    private fun validateMapConfiguration(): Boolean {
        for (tile in data.tilesById.values) {
            if (!validateTileAdjacencyRules(tile)) return false
            tile.airflowDirection?.let { direction ->
                val destCoords = computeCoordsFromDirection(tile.coordinates, direction)
                if (!data.tilesByCoordinates.containsKey(destCoords)) return false
            }
        }
        return validateFarmOwnership()
    }

    private fun validateTileAdjacencyRules(tile: Tile): Boolean {
        val forbiddenNeighbors = mapOf(
            TileCategory.VILLAGE to setOf(TileCategory.FOREST),
            TileCategory.FOREST to setOf(TileCategory.VILLAGE),
            TileCategory.FARMSTEAD to setOf(TileCategory.FARMSTEAD, TileCategory.MEADOW),
            TileCategory.MEADOW to setOf(TileCategory.FARMSTEAD, TileCategory.MEADOW)
        )
        val forbidden = forbiddenNeighbors[tile.category] ?: emptySet()
        return tile.neighbors.values.none { it.category in forbidden }
    }

    private fun validateFarmOwnership(): Boolean {
        val farmsteadsByFarm = data.tilesById.values
            .filter { it.category == TileCategory.FARMSTEAD }
            .groupBy { it.farmId }

        return farmsteadsByFarm.all { (farmId, farmsteads) ->
            farmsteads.all { farmstead ->
                farmstead.neighbors.values.all { neighbor ->
                    val isFieldOrPlantation = neighbor.category in listOf(TileCategory.FIELD, TileCategory.PLANTATION)
                    !isFieldOrPlantation || neighbor.farmId == farmId
                }
            }
        }
    }

    private fun computeCoordsFromDirection(from: Coordinates, dir: Direction): Coordinates {
        return when (dir) {
            Direction.N -> Coordinates(from.x, from.y - 2)
            Direction.NE -> Coordinates(from.x + 1, from.y - 1)
            Direction.E -> Coordinates(from.x + 2, from.y)
            Direction.SE -> Coordinates(from.x + 1, from.y + 1)
            Direction.S -> Coordinates(from.x, from.y + 2)
            Direction.SW -> Coordinates(from.x - 1, from.y + 1)
            Direction.W -> Coordinates(from.x - 2, from.y)
            Direction.NW -> Coordinates(from.x - 1, from.y - 1)
        }
    }
}
