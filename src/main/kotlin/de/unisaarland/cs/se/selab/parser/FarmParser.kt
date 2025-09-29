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

/**
Responsible for Parsing and Validating the Farms
 */
class FarmParser(private var data: SimulationData) {
    private val farmNames: MutableSet<String> = mutableSetOf()
    private val farmIds: MutableSet<Int> = mutableSetOf()
    private val tilesAlreadyAppeared: MutableSet<Int> = mutableSetOf()
    private val machinesById: MutableMap<Int, Machine> = mutableMapOf()
    private val machineNames: MutableSet<String> = mutableSetOf()
//    private val sowingPlansById: MutableMap<Int, SowingPlan> = mutableMapOf()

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
//        data.sowingPlansById.putAll(sowingPlansById)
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
        if (!validateTileHasNonExistingFarm()) {
            return false
        }
        return true
    }

    private fun validateTileHasNonExistingFarm(): Boolean {
        data.tilesById.filter { it.value.farmId >= 0 }.forEach {
            if (!data.farmsById.containsKey(it.value.farmId)) {
                return false
            }
        }
        return true
    }

    private fun validateAndCreateFarm(farm: JSONObject): Farm? {
        val errors = mutableListOf<String>()
        validateFarmKeys(farm, errors)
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
        val farmsteadIds = farm.optJSONArray("farmsteads")?.mapNotNull { it as? Int }.orEmpty() // can be empty
        val fieldIds = farm.optJSONArray("fields")?.mapNotNull { it as? Int }.orEmpty()
        val plantationIds = farm.optJSONArray("plantations")?.mapNotNull { it as? Int }.orEmpty()
        val machineArray = farm.optJSONArray(MACHINES) ?: JSONArray() // empty

        if (checkAllTilesExistence(fieldIds, farmsteadIds, plantationIds, id).isNotEmpty()) {
            errors.add("Should be empty")
        }

        val hasFieldOrPlantation = !fieldIds.isEmpty() || !plantationIds.isEmpty()
        if (!hasFieldOrPlantation) {
            errors.add("Farm must contain at least one field or plantation/Farmstead empty or no shed")
        }
        if (!hasShed(farmsteadIds)) {
            errors.add("Farm must contain at least one shed or shed")
        }

        if (machineArray.isEmpty) {
            errors.add("Farm must own at least one machine")
        } // A Farm must own at least 1 Machine

        // Validate and collect all tiles belonging to the farm.
        val allFarmTiles = mutableListOf<Tile>()
        if (!validateFarmsteadsExist(id, farmsteadIds, allFarmTiles) ||
            !validateFieldsExist(id, fieldIds, allFarmTiles) ||
            !validatePlantationsExist(id, plantationIds, allFarmTiles)
        ) {
            errors.add("Invalid plantation tiles")
        }

        if (errors.isNotEmpty()) {
            return null
        }

        val (machines, sowingPlans) = parseMachinesPlans(farm) ?: return null
        if (!validateMachinesLocation(machines, allFarmTiles)) return null
        if (!canPlanBeSowed(machines, sowingPlans, allFarmTiles)) return null

        return Farm(id, name, allFarmTiles, machines, sowingPlans, mutableMapOf())
    }

    private fun checkAllTilesExistence(
        fieldIds: List<Int>,
        farmsteadIds: List<Int>,
        plantationIds: List<Int>,
        farmId: Int
    ): MutableMap<Int, Tile> {
        val allTiles = data.tilesById.toMutableMap().filter { it.value.farmId == farmId }.toMutableMap()
        data.tilesById.forEach {
            if (it.value.category == TileCategory.FARMSTEAD || it.value.category == TileCategory.FIELD ||
                it.value.category == TileCategory.PLANTATION
            ) {
                if (fieldIds.contains(it.key) || farmsteadIds.contains(it.key) || plantationIds.contains(it.key)) {
                    allTiles.remove(it.key)
                }
            }
        }
        return allTiles
    }

    // check if the farm has farmsteads and it has shed
    private fun hasShed(tiles: List<Int>): Boolean {
        return tiles.any { tileId ->
            val tile = data.tilesById[tileId]
            tile?.category == TileCategory.FARMSTEAD && tile.shed
        }
    }
    private fun validateFarmKeys(farm: JSONObject, errors: MutableList<String>) {
        val requiredKeysFarm = setOf("id", "name", "farmsteads", "fields", "plantations", "machines", "sowingPlans")
        if (!farm.keySet().containsAll(requiredKeysFarm)) {
            errors.add("Missing Required Farm Keys")
        }
    }

    private fun parseMachinesPlans(farm: JSONObject):
        Pair<MutableList<Machine>, MutableMap<Int, MutableList<SowingPlan>>>? {
        val machines = parseMachines(farm.getJSONArray(JsonKeys.MACHINES)) ?: return null
        val sowingPlans =
            parseSowingPlans(farm.getJSONArray(JsonKeys.SOWING_PLANS), farm.getInt(JsonKeys.ID)) ?: return null
        return Pair(machines, sowingPlans)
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
                val neighborCategory = neighbor.value.category
                val neighborFarmId = neighbor.value.farmId
                val isFieldOrPlantationTile = neighborCategory == TileCategory.FIELD ||
                    neighborCategory == TileCategory.PLANTATION
                val isOwnedByAnotherFarm = neighborFarmId != farm.id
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

    private fun parseMachines(machines: JSONArray): MutableList<Machine>? {
        val machinesOfTheFarm = mutableListOf<Machine>()
        machines.forEach { machine ->
            if (machine is JSONObject) {
                val newMachine = validateAndCreateMachine(machine) ?: return null
                if (newMachine.id in this.machinesById.keys || newMachine.name in this.machineNames) {
                    return null
                }
                machinesOfTheFarm.add(newMachine)
                machinesById[newMachine.id] = newMachine
                machineNames.add(newMachine.name)
            } else {
                return null
            }
        }
        machinesOfTheFarm.sortBy { it.id }
        return machinesOfTheFarm
    }

    private fun validateAndCreateMachine(machine: JSONObject): Machine? {
        val location = machine.getInt(JsonKeys.LOCATION)
        val name = machine.getString(JsonKeys.NAME)
//        if (name.isBlank()) {
//            return Result.failure(ParserException("name is blank"))
//        }
        val tile = data.tilesById[location]
            ?: return null
        val actionArray = machine.getJSONArray(JsonKeys.ACTIONS)
        val actionList = MutableList(actionArray.length()) { i ->
            enumValueOf<ActionType>(actionArray.getString(i))
        }.toSet()
        val plantArray = machine.getJSONArray(JsonKeys.PLANTS)
        val plantList = MutableList(plantArray.length()) { i ->
            enumValueOf<PlantType>(plantArray.getString(i))
        }.toSet()
        return Machine(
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

    private fun parseSowingPlans(plans: JSONArray, farmId: Int): MutableMap<Int, MutableList<SowingPlan>>? {
        val plansOfTheFarm: MutableMap<Int, MutableList<SowingPlan>> = mutableMapOf()
        val planIdOfFarm = mutableListOf<Int>()
        plans.forEach { plan ->
            if (plan is JSONObject) {
                val newPlan = validateAndCreateSowingPlan(plan, farmId) ?: return null
//                if (newPlan.id in sowingPlansById.keys) {
//                    return null
//                }
//                sowingPlansById[newPlan.id] = newPlan
                if (newPlan.id in planIdOfFarm) {
                    return null
                }
                plansOfTheFarm.getOrPut(newPlan.tick) { mutableListOf() }.add(newPlan)
            } else {
                return null
            }
        }
        plansOfTheFarm.values.forEach { plan ->
            plan.sortBy { it.id }
        }
        return plansOfTheFarm
    }

    private fun validateAndCreateSowingPlan(plan: JSONObject, farmId: Int): SowingPlan? {
        val plant = enumValueOf<PlantType>(plan.getString(JsonKeys.PLANT))
        val tick = plan.getInt(JsonKeys.TICK)
//        if (tick > maxTick) {
//            return null
//        }

        if (plan.has(JsonKeys.FIELDS) && (plan.has(JsonKeys.LOCATION) || plan.has(JsonKeys.RADIUS))) {
            return null
        }
        val fields = if (plan.has(JsonKeys.FIELDS)) {
            val fieldsIdArray = plan.getJSONArray(JsonKeys.FIELDS)
            val fieldsList = mutableListOf<Tile>()
            fieldsIdArray.forEach { fieldsId ->
                val tile = data.tilesById[fieldsId]

                if (tile == null || tile.category != TileCategory.FIELD || tile.farmId != farmId) {
                    return null
                }
                fieldsList.add(tile)
            }
            fieldsList
        } else {
            val location = plan.getInt(JsonKeys.LOCATION)
            val tile = data.tilesById[location]
                ?: return null
            val radius = plan.getInt(JsonKeys.RADIUS)
            (
                tile.coordinates.getAdjacents(radius)
                    .mapNotNull { data.tilesByCoordinates[it] } + tile
                )
//                .filter { it.category == TileCategory.FIELD }
                .filter { it.category == TileCategory.FIELD && it.farmId == farmId }
                .toMutableList()
        }

        if (fields.isEmpty()) {
            return null
        }

        return SowingPlan(
            plan.getInt(JsonKeys.ID),
            tick,
            plant,
            fields
        )
    }

    /**
     * make sure at least one machine can perform the sowingPlan
     */
    private fun canPlanBeSowed(
        machines: MutableList<Machine>,
        plans: MutableMap<Int, MutableList<SowingPlan>>,
        tiles: MutableList<Tile>
    ):
        Boolean {
        if (plans.isEmpty()) return true
        val plantsCanSow = machines
            .filter { it.possibleActions.contains(ActionType.SOWING) }
            .flatMap { it.possiblePlants }
            .toSet()

        val fieldsOfFarm = tiles.filter { it.category == TileCategory.FIELD }
        if (fieldsOfFarm.isEmpty()) return false

        plans.flatMap { it.value }
            .forEach { plan ->
                if (plan.plant !in plantsCanSow) {
                    return false
                }
                if (!plan.fields.any { it.possiblePlants?.contains(plan.plant) == true }) {
                    return false
                }
            }
        return true
    }

//    private fun canPlanBeSowed(
//        machines: MutableList<Machine>,
//        plans: MutableMap<Int, MutableList<SowingPlan>>,
//        tiles: MutableList<Tile>
//    ): Boolean {
//        val plantsCanSow = machines
//            .filter { it.possibleActions.contains(ActionType.SOWING) }
//            .flatMap { it.possiblePlants }
//            .toSet()
//        val fieldsOfFarm = tiles.filter { it.category == TileCategory.FIELD }
//
//        plans.flatMap { it.value }
//            .forEach { plan ->
//                if (plan.plant !in plantsCanSow || !fieldsOfFarm.containsAll(plan.fields)) {
//                    return false
//                }
//
//                if (!plan.fields.any { it.possiblePlants?.contains(plan.plant) == true }) {
//                    return false
//                }
//            }
//        return true
//    }

    /**
     companion objects for Detekt
     */
    companion object {
        private const val MACHINES = "machines"
    }
}
