package de.unisaarland.cs.se.selab.parser

import com.github.erosb.jsonsKema.JsonParser
import com.github.erosb.jsonsKema.SchemaLoader
import com.github.erosb.jsonsKema.Validator
import com.github.erosb.jsonsKema.ValidatorConfig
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

    /**
     * Parses the main JSON string for farm data.
     * It validates the structure against a schema and then processes the farms array.
     */
    fun parse(jsonString: String): Boolean {
        val schema = SchemaLoader.forURL("classpath://schema/farms.schema").load()
        val validator = Validator.create(schema, ValidatorConfig())
        val jsonInstance = JsonParser(jsonString).parse()
        val failure = validator.validate(jsonInstance)
        if (failure != null) return false

        val root = JSONObject(jsonString)
        val farmsArray = root.getJSONArray("farms")
        if (farmsArray.isEmpty) return false

        if (!parseFarms(farmsArray)) return false

        data.machinesById.putAll(machinesById)
        data.sowingPlansById.putAll(sowingPlansById)
        return true
    }

    private fun parseFarms(farms: JSONArray): Boolean {
        val newFarms = mutableListOf<Farm>()
        for (i in 0 until farms.length()) {
            val farmJson = farms.getJSONObject(i)
            val farm = validateAndCreateFarm(farmJson) ?: return false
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
    private fun validateAndCreateFarm(farm: JSONObject): Farm? {
        val errors = mutableListOf<String>()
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
            errors.add("Missing Required Farm Keys")
        }

        val id = farm.getInt("id")
        val name = farm.getString("name")
        if (id < 0 || data.farmsById.containsKey(id)) {
            errors.add("Invalid or Duplicate Key")
        } // Unique key and valid key check

        if (!farmIds.add(id)) {
            errors.add("Duplicate Farm Id (Same File)")
        }
        if (!farmNames.add(name)) {
            errors.add("Duplicate Farm Name")
        } // Unique name check

        // Farm must own at least one field or plantation tile
        val farmsteadIds = farm.optJSONArray("farmsteads")?.map { it as Int } ?: emptyList() // can be empty
        val fieldIds = farm.optJSONArray("fields")?.map { it as Int } ?: emptyList()
        val plantationIds = farm.optJSONArray("plantations")?.map { it as Int } ?: emptyList()
        val machineArray = farm.optJSONArray(MACHINES) ?: JSONArray() // empty

        if (fieldIds.isEmpty() && plantationIds.isEmpty()) {
            errors.add("Farm must contain at least one field or plantation")
        }
        if (machineArray.isEmpty) {
            errors.add("Farm must own at least one machine")
        } // A Farm must own at least 1 Machine

        // Validate and collect all tiles belonging to the farm
        val allFarmTiles = mutableListOf<Tile>()
        if (!validateFarmsteadsExist(id, farmsteadIds, allFarmTiles)) {
            errors.add("Invalid farmstead tiles")
        }
        if (!validateFieldsExist(id, fieldIds, allFarmTiles)) {
            errors.add("Invalid field tiles")
        }
        if (!validatePlantationsExist(id, plantationIds, allFarmTiles)) {
            errors.add("Invalid plantation tiles")
        }

        if (errors.isNotEmpty()) {
            // you could log them here if useful
            return null
        }

        val (machines, sowingPlans) = parseMachinesPlans(farm) ?: return null
        if (!validateMachinesLocation(machines, allFarmTiles)) return null
        if (!canPlanBeSowed(machines, sowingPlans)) return null

        return Farm(id, name, allFarmTiles, machines, sowingPlans, mutableMapOf())
    }

    private fun parseMachinesPlans(farm: JSONObject):
        Result<Pair<MutableList<Machine>, MutableMap<Int, MutableList<SowingPlan>>>>? {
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
