package de.unisaarland.cs.se.selab.parser

import com.github.erosb.jsonsKema.JsonParser
import com.github.erosb.jsonsKema.SchemaLoader
import com.github.erosb.jsonsKema.Validator
import com.github.erosb.jsonsKema.ValidatorConfig
import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.enums.ActionType
import de.unisaarland.cs.se.selab.enums.PlantType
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
    private val farmIds: MutableSet<Int> = mutableSetOf()
    private val tilesAlreadyAppeared: MutableSet<Int> = mutableSetOf()
    private val machinesById: MutableMap<Int, Machine> = mutableMapOf()
    private val machineNames: MutableSet<String> = mutableSetOf()
    private val sowingPlansById: MutableMap<Int, SowingPlan> = mutableMapOf()
    val filename = "farms.json"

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
            Logger.logInitializeInfoInvalid(filename)
            return false
        }
        val root = JSONObject(jsonString)
        val farmsArray = root.getJSONArray("farms")
        if (farmsArray.isEmpty) {
            Logger.logInitializeInfoInvalid(filename)
            return false
        }
        val success = parseFarms(farmsArray)
        if (!success) {
            Logger.logInitializeInfoInvalid(filename)
            return false
        }

        data.machinesById.putAll(machinesById)
        data.sowingPlansById.putAll(sowingPlansById)

        Logger.logInitializeInfoValid(filename)
        return true
    }

    private fun parseFarms(farms: JSONArray): Boolean {
        val newFarms = mutableListOf<Farm>()
        for (i in 0 until farms.length()) {
            val farmJson = farms.getJSONObject(i)
            val farm = validateAndCreateFarm(farmJson).getOrNull() ?: return false
            newFarms.add(farm)
        }
        for (farm in newFarms) {
            if (!validateFarmsteadsNeighbors(farm)) {
                return false // stop immediately if fails
            } else {
                data.farmsById[farm.id] = farm // otherwise commit the farm
            }
        }
        return true
    }
    private fun validateAndCreateFarm(farm: JSONObject): Result<Farm> {
        val errors = mutableListOf<String>()
        // check if the set of keys are same in the file as they should be
        val requiredKeysFarm = setOf(
            "id",
            "name",
            "farmsteads",
            "fields",
            "plantations",
            "machines",
            "sowingPlans"
        )
        if (!farm.keySet().containsAll(requiredKeysFarm)) {
            errors.add("Invalid JSON File")
        }

        val id = farm.getInt("id")
        val name = farm.getString("name")
        if (id < 0 || data.farmsById.containsKey(id)) { // Unique key and valid key check
            errors.add("Invalid Farm ID Or Duplicate Farm Id")
        }
        if (!farmIds.add(id)) {
            errors.add("Duplicate Farm ID $id")
        }
        if (!farmNames.add(name)) { // Unique name check
            errors.add("Farm name $name is not Unique")
        }

        // Farm must own at least one field or plantation tile
        val farmsteadIds = farm.getJSONArray("farmsteads").map {
            (it ?: error("null value in farmsteads list")) as Int
        }
        val fieldIds = farm.getJSONArray("fields").map {
            (it ?: error("null value in fields list")) as Int
        }
        val plantationIds = farm.getJSONArray("plantations").map {
            (it ?: error("null value in plantations list")) as Int
        }
        val machineArray = farm.getJSONArray(MACHINES)

        if (fieldIds.isEmpty() && plantationIds.isEmpty()) {
            errors.add("A Farm Must Contain At Least One Field Or Plantation Tile")
        }
        if (machineArray.isEmpty) { // A Farm must own at least 1 Machine
            errors.add("A Farm must own at least one machine")
        }

        if (errors.isNotEmpty()) return Result.failure(IllegalArgumentException(errors.joinToString("; ")))

        // Validate and collect all tiles belonging to the farm
        val allFarmTiles = mutableListOf<Tile>()

        if (!validateFarmsteadsExist(id, farmsteadIds, allFarmTiles) ||
            !validateFieldsExist(id, fieldIds, allFarmTiles) ||
            !validatePlantationsExist(id, plantationIds, allFarmTiles)
        ) {
            return Result.failure(IllegalArgumentException("Invalid Tiles For Farm $id"))
        }

        val (machines, sowingPlans) = parseMachinesPlans(farm).getOrElse { return Result.failure(it) }

        if (!validateMachinesLocation(machines, allFarmTiles) || !canPlanBeSowed(machines, sowingPlans)) {
            return Result.failure(ParserException("properties mismatch"))
        }

        return Result.success(Farm(id, name, allFarmTiles, machines, sowingPlans, mutableMapOf()))
    }

    private fun parseMachinesPlans(farm: JSONObject):
        Result<Pair<MutableList<Machine>, MutableMap<Int, MutableList<SowingPlan>>>> {
        val machines = parseMachines(farm.getJSONArray(JsonKeys.MACHINES))
            .getOrElse { return Result.failure(it) }
        val sowingPlans = parseSowingPlans(farm.getJSONArray(JsonKeys.SOWING_PLANS))
            .getOrElse { return Result.failure(it) }
        return Result.success(Pair(machines, sowingPlans))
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

    private fun parseMachines(machines: JSONArray): Result<MutableList<Machine>> {
        val machinesOfTheFarm = mutableListOf<Machine>()
        machines.forEach { machine ->
            if (machine is JSONObject) {
                val newMachine = validateAndCreateMachine(machine).getOrElse { return Result.failure(it) }
                if (newMachine.id in this.machinesById.keys || newMachine.name in this.machineNames) {
                    return Result.failure(ParserException("machine with same id or name"))
                }
                machinesOfTheFarm.add(newMachine)
                machinesById[newMachine.id] = newMachine
                machineNames.add(newMachine.name)
            } else {
                return Result.failure(ParserException("machine is not a JSONObject"))
            }
        }
        machinesOfTheFarm.sortBy { it.id }
        return Result.success(machinesOfTheFarm)
    }

    private fun validateAndCreateMachine(machine: JSONObject): Result<Machine> {
        val location = machine.getInt(JsonKeys.LOCATION)
        val name = machine.getString(JsonKeys.NAME)
//        if (name.isBlank()) {
//            return Result.failure(ParserException("name is blank"))
//        }
        val tile = data.tilesById[location]
            ?: return Result.failure(ParserException("machine with invalid location"))
        val actionArray = machine.getJSONArray(JsonKeys.ACTIONS)
        val actionList = MutableList(actionArray.length()) { i ->
            enumValueOf<ActionType>(actionArray.getString(i))
        }.toSet()
        val plantArray = machine.getJSONArray(JsonKeys.PLANTS)
        val plantList = MutableList(plantArray.length()) { i ->
            enumValueOf<PlantType>(plantArray.getString(i))
        }.toSet()
        return Result.success(
            Machine(
                machine.getInt(JsonKeys.ID),
                name,
                actionList,
                plantList,
                machine.getInt(JsonKeys.DURATION),
                tile,
                tile,
                -1,
                true
            )
        )
    }

    /**
     *  check if all machines of a farm are located on the tile of this farm with shed
     */
    private fun validateMachinesLocation(machines: MutableList<Machine>, tiles: MutableList<Tile>): Boolean {
        val sheds = tiles.filter { it.shed }
        machines.forEach { machine ->
            if (machine.currentLocation !in sheds) {
                return false
            }
            machine.sheds += sheds
        }
        return true
    }

    private fun parseSowingPlans(plans: JSONArray): Result<MutableMap<Int, MutableList<SowingPlan>>> {
        val plansOfTheFarm: MutableMap<Int, MutableList<SowingPlan>> = mutableMapOf()
        plans.forEach { plan ->
            if (plan is JSONObject) {
                val newPlan = validateAndCreateSowingPlan(plan).getOrElse { return Result.failure(it) }
                if (newPlan.id in sowingPlansById.keys) {
                    return Result.failure(ParserException("sowing plan with same id already exists"))
                }
                sowingPlansById[newPlan.id] = newPlan
                plansOfTheFarm.getOrPut(newPlan.tick) { mutableListOf() }.add(newPlan)
            } else {
                return Result.failure(ParserException("plan is not JSONObject"))
            }
        }
        plansOfTheFarm.values.forEach { plan ->
            plan.sortBy { it.id }
        }
        return Result.success(plansOfTheFarm)
    }

    private fun validateAndCreateSowingPlan(plan: JSONObject): Result<SowingPlan> {
        val plant = enumValueOf<PlantType>(plan.getString(JsonKeys.PLANT))
        val fields = if (plan.has(JsonKeys.FIELDS)) {
            val fieldsIdArray = plan.getJSONArray(JsonKeys.FIELDS)
            val fieldsList = mutableListOf<Tile>()
            fieldsIdArray.forEach { fieldsId ->
                val tile = data.tilesById[fieldsId]
                    ?: return Result.failure(ParserException("missing field '$fieldsId'"))
                if (tile.category != TileCategory.FIELD) {
                    return Result.failure(ParserException("not field in sowingPlan"))
                }
                fieldsList.add(tile)
            }
            fieldsList
        } else {
            val location = plan.getInt(JsonKeys.LOCATION)
            val tile = data.tilesById[location]
                ?: return Result.failure(ParserException("missing location"))
            val radius = plan.getInt(JsonKeys.RADIUS)
            (
                tile.coordinates.getAdjacents(radius)
                    .mapNotNull { data.tilesByCoordinates[it] } + tile
                )
                .filter { it.category == TileCategory.FIELD }
                .toMutableList()
        }

        if (fields.isEmpty()) {
            return Result.failure(ParserException("no fields for sowingPlan"))
        }

        return Result.success(
            SowingPlan(
                plan.getInt(JsonKeys.ID),
                plan.getInt(JsonKeys.TICK),
                plant,
                fields
            )
        )
    }

    /**
     * make sure at least one machine can perform the sowingPlan
     */
    private fun canPlanBeSowed(machines: MutableList<Machine>, plans: MutableMap<Int, MutableList<SowingPlan>>):
        Boolean {
        val plantsCanSow = machines
            .filter { it.possibleActions.contains(ActionType.SOWING) }
            .flatMap { it.possiblePlants }
            .toSet()
        plans.flatMap { it.value }
            .forEach { plan ->
                if (plan.plant !in plantsCanSow) {
                    return false
                }
            }
        return true
    }

    /**
     companion objects for Detekt
     */
    companion object {
        private const val MACHINES = "machines"
    }
}
