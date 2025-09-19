package de.unisaarland.cs.se.selab.parser

import com.github.erosb.jsonsKema.JsonParser
import com.github.erosb.jsonsKema.SchemaLoader
import com.github.erosb.jsonsKema.Validator
import com.github.erosb.jsonsKema.ValidatorConfig
import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.farm.Farm
import de.unisaarland.cs.se.selab.farm.Machine
import de.unisaarland.cs.se.selab.farm.SowingPlan
import de.unisaarland.cs.se.selab.tile.Tile
import org.json.JSONArray
import org.json.JSONObject
import kotlin.Result

/**
 Responsible for Parsing and Validating the Farms
 */
class FarmParser(private var data: SimulationData) {
    private val farmNames: MutableSet<String> = mutableSetOf()
    private val tilesAlreadyAppeared: MutableSet<Int> = mutableSetOf()
    val filename = "FarmJSON"

    /**
     * Parses the main JSON string for farm data.
     * It validates the structure against a schema and then processes the farms array.
     */
    fun parse(jsonString: String): Boolean {
        val schema = SchemaLoader.forURL("classpath://schema/farms.schema").load()
        val validator = Validator.create(schema, ValidatorConfig())
        val jsonInstance = JsonParser(jsonString).parse()
        val failure = validator.validate(jsonInstance)
        if (failure != null) {
            return false
        }
        val root = JSONObject(jsonString)
        val farmsArray = root.getJSONArray("farms")
        if (farmsArray.isEmpty) { // Constraint from schema minItems: 1
            Logger.logInitializeInfoInvalid(filename)
        }

        return parseFarms(farmsArray)
    }

    private fun parseFarms(farms: JSONArray): Boolean {
        for (i in 0 until farms.length()) {
            val farmJson = farms.getJSONObject(i)
            val farmResult = validateAndCreateFarm(farmJson)
            farmResult.onSuccess { farm ->
                data.farmsById[farm.id] = farm // add them to simulation when they are valid
            }.onFailure { Logger.logInitializeInfoInvalid(filename) }
        }
        data.farmsById.values.forEach { farm ->
            if (!validateFarmsteadsNeighbors(farm)) { // Check for adjacent restrictions for Farmstead
                Logger.logInitializeInfoInvalid("farms.json")
                return false
            }
        }
        return true
    }

    // check if the set of keys are same in the file as they should be
    private fun validateAndCreateFarm(farm: JSONObject): Result<Farm> {
        val requiredKeysFarm = setOf(
            "id",
            "name",
            "farmsteads",
            "fields",
            "plantations",
            "machines",
            "sowingPlans"
        )
        if (requiredKeysFarm != farm.keySet()) {
            return Result.failure(IllegalArgumentException("FarmJSON does not have the appropriate keys"))
        }
        val id = farm.getInt("id")
        val name = farm.getString("name")
        if (id < 0 || data.farmsById.containsKey(id)) { // Unique key and valid key check
            Logger.logInitializeInfoInvalid(filename)
        }
        if (!farmNames.add(name)) { // Unique name check
            return Result.failure(IllegalArgumentException("Error: $name is not Unique"))
        }

        // Farm must own at least one field or plantation tile
        val farmsteadIds = farm.getJSONArray("farmsteads").map { it as Int }
        val fieldIds = farm.getJSONArray("fields").map { it as Int }
        val plantationIds = farm.getJSONArray("plantations").map { it as Int }
        val machineArray = farm.getJSONArray(MACHINES)

        if (fieldIds.isEmpty() && plantationIds.isEmpty()) {
            return Result.failure(
                IllegalArgumentException("Error: Invalid, Farm must own at least one field or plantation tile")
            )
        }
        if (machineArray.isEmpty) { // A Farm must own at least 1 Machine
            return Result.failure(IllegalArgumentException("Error: A Farm must own at least one machine"))
        }
        // Validate and collect all tiles belonging to the farm
        val allFarmTiles = mutableListOf<Tile>()

        if (!validateFarmsteadsExist(id, farmsteadIds, allFarmTiles)) {
            Logger.logInitializeInfoInvalid(filename)
        }

        if (!validateFieldsExist(id, fieldIds, allFarmTiles)) {
            Logger.logInitializeInfoInvalid(filename)
        }

        if (!validatePlantationsExist(id, plantationIds, allFarmTiles)) {
            Logger.logInitializeInfoInvalid(filename)
        }

        val machines = mutableListOf<Machine>()
        if (!parseMachines(id, farm.getJSONArray(MACHINES))) {
            Logger.logInitializeInfoInvalid(filename) // Parse Machines
        }

        val sowingPlans = mutableMapOf<Int, MutableList<SowingPlan>>()
        if (!parseSowingPlans(id, farm.getJSONArray("sowingPlans"))) {
            Logger.logInitializeInfoInvalid(filename) // Parse sowingPlan
        }

        return Result.success(Farm(id, name, allFarmTiles, machines, sowingPlans, mutableMapOf()))
    }

    // All three functions ensure that the tile IDs listed in the farms.json file for a particular farm are valid.
    private fun validateFarmsteadsExist(farmId: Int, farmsteads: List<Int>, collection: MutableList<Tile>): Boolean {
        for (tileId in farmsteads) {
            if (!validateFarmTiles(farmId, tileId, TileCategory.FARMSTEAD, collection)) return false
        }
        return true
    }

    private fun validateFieldsExist(farmId: Int, fields: List<Int>, collection: MutableList<Tile>): Boolean {
        for (tileId in fields) {
            if (!validateFarmTiles(farmId, tileId, TileCategory.FIELD, collection)) return false
        }
        return true
    }

    private fun validatePlantationsExist(farmId: Int, plantations: List<Int>, collection: MutableList<Tile>): Boolean {
        for (tileId in plantations) {
            if (!validateFarmTiles(farmId, tileId, TileCategory.PLANTATION, collection)) return false
        }
        return true
    }

// Neighbour check for Farmstead Tiles
    private fun validateFarmsteadsNeighbors(farm: Farm): Boolean {
        val farmsteads = farm.tiles.filter { it.category == TileCategory.FARMSTEAD }
        for (farmstead in farmsteads) {
            for (neighbor in farmstead.neighbors) {
                val isFieldOrPlantationTile = neighbor.value.category == TileCategory.FIELD ||
                    neighbor.value.category == TileCategory.PLANTATION
                val isOwnedByAnotherFarm = neighbor.value.farmId != farm.id
                if (isFieldOrPlantationTile && isOwnedByAnotherFarm) {
                    return false // Invalid neighbor
                }
            }
        }
        return true
    }

    private fun validateFarmTiles(
        farmId: Int,
        tileId: Int,
        category: TileCategory,
        validFarmTiles: MutableList<Tile>
    ): Boolean {
        val tile = data.tilesById[tileId] ?: return false
        if (tile.category != category || tile.farmId != farmId || !tilesAlreadyAppeared.add(tileId)) {
            return false
        }
        validFarmTiles.add(tile)
        return true
    }

    private fun parseMachines(farm: Int, machines: JSONArray): Boolean {
        TODO()
    }

    private fun validateAndCreateMachine(farm: Farm, machine: JSONObject): Result<Machine> {
        TODO()
    }

    private fun validateMachineLocation(location: Int): Boolean {
        TODO()
    }

    private fun parseSowingPlans(farm: Int, plans: JSONArray): Boolean {
        TODO()
    }

    private fun validateAndCreateSowingPlan(farm: Farm, plan: JSONObject): Result<SowingPlan> {
        TODO()
    }

    /**
     companion objects for Detekt
     */
    companion object {
        private const val MACHINES = "machine"
    }
}
