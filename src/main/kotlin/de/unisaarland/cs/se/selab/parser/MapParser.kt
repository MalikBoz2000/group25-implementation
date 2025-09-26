package de.unisaarland.cs.se.selab.parser

import com.github.erosb.jsonsKema.JsonParser
import com.github.erosb.jsonsKema.SchemaLoader
import com.github.erosb.jsonsKema.Validator
import com.github.erosb.jsonsKema.ValidatorConfig
import de.unisaarland.cs.se.selab.enums.Direction
import de.unisaarland.cs.se.selab.enums.PlantType
import de.unisaarland.cs.se.selab.enums.Shape
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.tile.Coordinates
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

    // ---------- parity helpers ----------
    private fun isEven(n: Int): Boolean = n and 1 == 0
    private fun isOdd(n: Int): Boolean = !isEven(n)

    /**
     * Parse a JSON string into the map.
     * Returns true if parsing succeeded, false otherwise.
     */
    fun parse(jsonString: String): Boolean {
        // JSON Schema Validation
        val schema = SchemaLoader.forURL("classpath://schema/map.schema").load()
        val validator = Validator.create(schema, ValidatorConfig())
        val jsonInstance = JsonParser(jsonString).parse()
        val failure = validator.validate(jsonInstance)
        if (failure != null) {
            return false
        }

        // JSON Parsing
        val json = JSONObject(jsonString)
        val tilesArray = json.getJSONArray("tiles")
        if (!parseTiles(tilesArray)) return false
        if (!setupAdjacencies()) return false
        if (!validateMapConfiguration()) return false

        // Everything went fine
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
        val basic = parseBasicTileInfo(tileJson) ?: return null
        val (id, coordinates, category) = basic

        var valid = true

        if (!validateTileBasics(id, coordinates, category)) valid = false
        // if (category == TileCategory.VILLAGE && tileJson.has("airflow")) valid = false

        val farmId = parseFarmInfo(tileJson, category) ?: return null
        val (airflowValid, airflowDirection) = parseAirflow(tileJson, category, coordinates)
        if (!airflowValid) valid = false

        val capacity = parseCapacity(tileJson, category) ?: return null
        val (plantValid, plant) = parsePlant(tileJson, category)
        if (!plantValid) valid = false
        val (possibleValid, possiblePlants) = parsePossiblePlants(tileJson, category)
        if (!possibleValid) valid = false
        val (shedValid, shed) = parseShed(tileJson, category)
        if (!shedValid) valid = false
        if (!valid) return null
        val shape = if (isEven(coordinates.x) && isEven(coordinates.y)) Shape.OCTAGONAL else Shape.SQUARE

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
            neighbors = mutableMapOf(),
            fallowUntil = -1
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

    // Simplified version of parseFarmInfo
    private fun parseFarmInfo(tileJson: JSONObject, category: TileCategory): Int? {
        if (category in listOf(TileCategory.FARMSTEAD, TileCategory.FIELD, TileCategory.PLANTATION)) {
            // Since schema validation passed, we know farm exists and is valid
            if (!tileJson.has(JsonKeys.FARM)) {
                return null // Required property missing
            }
            val farmId = tileJson.getInt(JsonKeys.FARM) // Use getInt, not optInt
            return farmId // Schema already validated it's >= 0
        } else {
            if (tileJson.has(JsonKeys.FARM)) {
                return null // Invalid property on a non-farm tile
            }
            return -1 // Default value for non-farm tiles
        }
    }

    private fun parseAirflow(
        tileJson: JSONObject,
        category: TileCategory,
        coordinates: Coordinates
    ): Pair<Boolean, Direction?> {
        // VILLAGE rule - cannot have airflow property
        if (category == TileCategory.VILLAGE) {
            val hasAirflowProp = tileJson.has(JsonKeys.AIRFLOW)
            return !hasAirflowProp to null
        }

        // Non-VILLAGE tiles must have airflow property
        if (!tileJson.has(JsonKeys.AIRFLOW)) {
            return false to null
        }

        val airflow = tileJson.getBoolean(JsonKeys.AIRFLOW)
        if (!airflow) {
            val hasDirection = tileJson.has(JsonKeys.DIRECTION)
            return !hasDirection to null
        }

        // airflow = true → must have valid direction
        val dir = if (tileJson.has(JsonKeys.DIRECTION)) {
            runCatching { Direction.fromDegrees(tileJson.getString(JsonKeys.DIRECTION).toInt()) }.getOrNull()
        } else {
            null
        }

        return if (dir != null && validateDirection(dir, coordinates)) {
            true to dir
        } else {
            false to null
        }
    }

    private fun parseCapacity(tileJson: JSONObject, category: TileCategory): Int? {
        if (category in listOf(TileCategory.FIELD, TileCategory.PLANTATION)) {
            val capacity = tileJson.optInt("capacity", -1)
            if (capacity > 0) {
                return capacity
            }
            return null // Invalid capacity
        } else {
            if (tileJson.has("capacity")) {
                return null // Invalid property on a non-capacity tile
            }
            return -1 // Default value for non capacity tiles
        }
    }

    private fun parsePlant(
        tileJson: JSONObject,
        category: TileCategory
    ): Pair<Boolean, Plant?> {
        val hasPlantProperty = tileJson.has("plant")

        // Rule 1: non-PLANTATION must not have plant
        if (category != TileCategory.PLANTATION) {
            return !hasPlantProperty to null
        }

        // Rule 2: PLANTATION must have plant
        if (!hasPlantProperty) return false to null

        // Rule 3: valid plantation plant type
        val plantTypeStr = tileJson.getString("plant")
        val plantType = runCatching { PlantType.valueOf(plantTypeStr) }.getOrNull()
            ?: return false to null

        if (plantType !in listOf(PlantType.APPLE, PlantType.GRAPE, PlantType.ALMOND, PlantType.CHERRY)) {
            return false to null
        }

        val plant = PlantationPlant(
            type = plantType,
            currentHarvestEstimate = plantType.initialHarvestEstimate,
            dead = false,
            lastCut = -1,
            lastMowed = -1,
            disabled = false
        )

        return true to plant
    }

    private fun parsePossiblePlants(
        tileJson: JSONObject,
        category: TileCategory
    ): Pair<Boolean, Set<PlantType>> {
        val arr = tileJson.optJSONArray("possiblePlants")

        // Rule 1: only FIELD can have possiblePlants
        if (category != TileCategory.FIELD) {
            return (arr == null) to emptySet()
        }

        // Rule 2: FIELD without property → default emptySet
        if (arr == null) return true to emptySet()

        // Rule 3: parse entries
        val parsed = (0 until arr.length())
            .mapNotNull { runCatching { PlantType.valueOf(arr.getString(it)) }.getOrNull() }
            .toSet()

        val validFieldPlants = setOf(
            PlantType.POTATO,
            PlantType.WHEAT,
            PlantType.OAT,
            PlantType.PUMPKIN
        )

        // Rule 3b: all must be valid
        return if (parsed.all { it in validFieldPlants }) {
            true to parsed
        } else {
            false to emptySet()
        }
    }

    private fun parseShed(tileJson: JSONObject, category: TileCategory): Pair<Boolean, Boolean> {
        val hasShedField = tileJson.has("shed")

        return if (category == TileCategory.FARMSTEAD) {
            if (hasShedField) {
                true to tileJson.getBoolean("shed")
            } else {
                // Shed is a required property for FARMSTEAD tiles
                false to false
            }
        } else {
            if (hasShedField) {
                false to false // invalid: non-FARMSTEAD with shed property
            } else {
                true to false // default: no shed
            }
        }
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
            isEven(x) && isEven(y) -> category in listOf(
                TileCategory.FIELD,
                TileCategory.PLANTATION,
                TileCategory.FOREST,
                TileCategory.ROAD,
                TileCategory.VILLAGE
            )

            isOdd(x) && isOdd(y) -> category in listOf(
                TileCategory.FARMSTEAD,
                TileCategory.MEADOW,
                TileCategory.FOREST,
                TileCategory.ROAD,
                TileCategory.VILLAGE
            )

            else -> false
        }
    }

    private fun validateDirection(direction: Direction, coordinates: Coordinates): Boolean {
        val (x, y) = coordinates
        val validDirections = if (isOdd(x) && isOdd(y)) {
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
        return direction in validDirections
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
        return if (isEven(x) && isEven(y)) {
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
            // preserve adjacency rule checks
            if (!validateTileAdjacencyRules(tile)) return false

            // airflowDirection presence is already validated during parsing for parity/allowed values.
            // Do NOT reject maps where an airflow points to an unspecified tile (holes are allowed).
            // The simulation phase will handle attempts to move clouds onto unspecified tiles.
        }
        return validateFarmOwnership()
    }

    private fun validateTileAdjacencyRules(tile: Tile): Boolean {
        // Define forbidden neighbor relationships
        val forbiddenNeighbors = when (tile.category) {
            TileCategory.VILLAGE -> setOf(TileCategory.FOREST)
            TileCategory.FOREST -> setOf(TileCategory.VILLAGE)
            TileCategory.FARMSTEAD -> setOf(TileCategory.FARMSTEAD, TileCategory.MEADOW)
            TileCategory.MEADOW -> setOf(TileCategory.FARMSTEAD, TileCategory.MEADOW)
            else -> emptySet()
        }

        // Check if any neighbor has a forbidden category
        return tile.neighbors.values.none { neighbor ->
            neighbor.category in forbiddenNeighbors
        }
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
}
