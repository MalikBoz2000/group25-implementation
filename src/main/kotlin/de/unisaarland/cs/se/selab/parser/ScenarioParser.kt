package de.unisaarland.cs.se.selab.parser
import com.github.erosb.jsonsKema.FormatValidationPolicy
import com.github.erosb.jsonsKema.JsonParser
import com.github.erosb.jsonsKema.JsonValue
import com.github.erosb.jsonsKema.SchemaLoader
import com.github.erosb.jsonsKema.ValidationFailure
import com.github.erosb.jsonsKema.Validator
import com.github.erosb.jsonsKema.ValidatorConfig
import de.unisaarland.cs.se.selab.enums.IncidentType
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.environment.Cloud
import de.unisaarland.cs.se.selab.environment.incident.AnimalAttack
import de.unisaarland.cs.se.selab.environment.incident.BeeHappy
import de.unisaarland.cs.se.selab.environment.incident.BrokenMachine
import de.unisaarland.cs.se.selab.environment.incident.CityExpansion
import de.unisaarland.cs.se.selab.environment.incident.CloudCreation
import de.unisaarland.cs.se.selab.environment.incident.Drought
import de.unisaarland.cs.se.selab.environment.incident.Incident
import de.unisaarland.cs.se.selab.tile.Tile
import org.json.JSONArray
import org.json.JSONObject

/**
 *  Parser for scenario file
 */
class ScenarioParser(private val data: SimulationData = SimulationData()) {
    private val cloudsById: MutableMap<Int, Cloud> = mutableMapOf()
    private val incidentsById: MutableMap<Int, Incident> = mutableMapOf()
    private val cloudsLocations: MutableSet<Int> = mutableSetOf()
    private val incidentsByTick: MutableMap<Int, MutableList<Incident>> = mutableMapOf()
    private val occupiedTiles: MutableList<Tile> = mutableListOf()

    /**
     * parse method in ScenarioParser
     */
    fun parse(jsonString: String): Boolean {
        val schema = SchemaLoader.forURL("classpath://schema/scenario.schema").load()
        // Validate the JSON data with the schema
        val validator = Validator.create(schema, ValidatorConfig(FormatValidationPolicy.ALWAYS))
        val jsonInstance: JsonValue = JsonParser(jsonString).parse()
        val failure: ValidationFailure? = validator.validate(jsonInstance)
        if (failure != null) {
            return false
        }

        val json = JSONObject(jsonString)
        val clouds = json.getJSONArray(JsonKeys.CLOUDS)
        val incidents = json.getJSONArray(JsonKeys.INCIDENTS)
        val flag1 = parseClouds(clouds)
        data.cloudsById.putAll(cloudsById)
        val flag2 = parseIncidents(incidents)
        data.incidentsById.putAll(incidentsById)
        data.incidentsByTick.putAll(incidentsByTick)

        return flag1 && flag2
    }

    private fun parseClouds(clouds: JSONArray): Boolean {
        clouds.forEach { cloud ->
            if (cloud is JSONObject) {
                val newCloud = validateAndCreateCloud(cloud) ?: return false
                if (newCloud.id in this.cloudsById.keys) {
                    return false
                }
                cloudsById[newCloud.id] = newCloud
            } else {
                return false
            }
        }
        return true
    }

    private fun validateAndCreateCloud(cloud: JSONObject): Cloud? {
        val id = cloud.getInt(JsonKeys.ID)
        val location = cloud.getInt(JsonKeys.LOCATION)
        if (location in this.cloudsLocations) {
            return null
        }
        this.cloudsLocations.add(location)
        val locationTile = data.tilesById[location]
            ?: return null
        if (locationTile.category == TileCategory.VILLAGE) {
            return null
        }
        val duration = cloud.getInt(JsonKeys.DURATION)
        val amount = cloud.getInt(JsonKeys.AMOUNT)
        return Cloud(
            id,
            locationTile,
            amount,
            0,
            duration,
        )
    }

    private fun parseIncidents(incidents: JSONArray): Boolean {
        incidents.forEach { incident ->
            if (incident is JSONObject) {
                val newIncident = validateAndCreateIncident(incident) ?: return false
                if (newIncident.id() in this.incidentsById.keys) {
                    return false
                }
                this.incidentsById[newIncident.id()] = newIncident
                this.incidentsByTick
                    .getOrPut(newIncident.tick()) { mutableListOf() }
                    .add(newIncident)
            } else {
                return false
            }
        }
        return validateAll()
    }

    private fun validateAndCreateIncident(incident: JSONObject): Incident? {
        if (!validateKeySet(incident)) {
            return null
        }
        val id = incident.getInt(JsonKeys.ID)
        val type = incident.getString(JsonKeys.TYPE)
        val tick = incident.getInt(JsonKeys.TICK)
        val location = incident.optInt(JsonKeys.LOCATION, -1)
        val radius = incident.optInt(JsonKeys.RADIUS)
        val duration = incident.optInt(JsonKeys.DURATION)
        val effect = incident.optInt(JsonKeys.EFFECT)
        val machineId = incident.optInt(JsonKeys.MACHINE_ID)
        val amount = incident.optInt(JsonKeys.AMOUNT)
        val machine = data.machinesById[machineId]
        val tile = data.tilesById[location]

        return when (type) {
            JsonKeys.BROKEN_MACHINE -> {
                if (tile != null || machine == null) {
                    null
                } else {
                    BrokenMachine(id, tick, machine.currentLocation, machine, duration, IncidentType.BROKEN_MACHINE)
                }
            }
            JsonKeys.DROUGHT -> {
                tile?.let { Drought(id, tick, tile, radius, data.tilesByCoordinates, IncidentType.DROUGHT) }
            }
            JsonKeys.ANIMAL_ATTACK -> {
                tile?.let { AnimalAttack(id, tick, tile, radius, IncidentType.ANIMAL_ATTACK, data.tilesByCoordinates) }
            }
            JsonKeys.BEE_HAPPY -> {
                tile?.let {
                    BeeHappy(
                        id,
                        tick,
                        tile,
                        radius,
                        IncidentType.BEE_HAPPY,
                        effect.toDouble(),
                        data.tilesByCoordinates
                    )
                }
            }
            JsonKeys.CLOUD_CREATION -> {
                tile?.let {
                    CloudCreation(
                        id, tick, tile, radius, IncidentType.CLOUD_CREATION,
                        data.cloudsById, data.tilesByCoordinates, duration, amount
                    )
                }
            }
            JsonKeys.CITY_EXPANSION -> {
                tile?.let { createCityExpansion(id, tick, tile) }
            }

            else -> {
                null
            }
        }
    }
    private fun createCityExpansion(id: Int, tick: Int, tile: Tile): CityExpansion? {
        if (tile.category != TileCategory.ROAD && tile.category != TileCategory.FIELD) return null
        return CityExpansion(
            id,
            tick,
            tile,
            IncidentType.CITY_EXPANSION,
            data.farmsById,
            data.cloudsById
        )
    }

    private fun validateKeySet(incident: JSONObject): Boolean {
        val commonKeys = setOf(
            JsonKeys.ID,
            JsonKeys.TYPE,
            JsonKeys.TICK
        )
        val almostCommonKeys = commonKeys + setOf(JsonKeys.LOCATION, JsonKeys.RADIUS)

        val allowedKeys = when (incident.getString(JsonKeys.TYPE)) {
            JsonKeys.ANIMAL_ATTACK, JsonKeys.DROUGHT -> {
                almostCommonKeys
            }
            JsonKeys.BEE_HAPPY -> {
                almostCommonKeys + JsonKeys.EFFECT
            }
            JsonKeys.CLOUD_CREATION -> {
                almostCommonKeys + setOf(JsonKeys.DURATION, JsonKeys.AMOUNT)
            }
            JsonKeys.BROKEN_MACHINE -> {
                commonKeys + setOf(JsonKeys.DURATION, JsonKeys.MACHINE_ID)
            }
            JsonKeys.CITY_EXPANSION -> {
                commonKeys + JsonKeys.LOCATION
            }

            else -> { return false }
        }
        return incident.keySet() == allowedKeys
    }

    private fun validateAll(): Boolean {
        if (!crossValidateIncidents()) {
            return false
        }
        if (!validateAnimalAttack() || !validateBeeHappy() || !crossValidateSowingPlans()) {
            return false
        }
//        if (!noCreationOnSameTile()) {
//            return false
//        }
        return true
    }

    private fun crossValidateIncidents(): Boolean {
        occupiedTiles.clear()

        val incidents = incidentsById.values
            .filter { it is CityExpansion || it is CloudCreation || it is Drought }
            .sortedWith(compareBy<Incident> { it.tick() }.thenBy { it.id() })

        incidents.forEach { incident ->
            val center = incident.location()
            when (incident.incidentType()) {
                IncidentType.CITY_EXPANSION -> {
                    if (!validateCityExpansion(incident, center)) {
                        return false
                    }
                }

                IncidentType.CLOUD_CREATION -> {
//                    val area = center.coordinates.getAdjacents((incident as CloudCreation).radius)
//                        .mapNotNull { data.tilesByCoordinates[it] } + center
//                    if (!validateCloudCreation(area)) {
//                        return false
//                    }
                    return true
                }

                IncidentType.DROUGHT -> {
                    val area = center.coordinates.getAdjacents((incident as Drought).radius)
                        .mapNotNull { data.tilesByCoordinates[it] } + center
                    if (!validateDrought(area)) {
                        return false
                    }
                }

                else -> {
                    return false
                }
            }
        }
        return true
    }

    private fun validateCityExpansion(incident: Incident, center: Tile): Boolean {
        if (center.category != TileCategory.ROAD && center.category != TileCategory.FIELD) {
            return false
        }

        if (!center.neighbors.values.any { it.category == TileCategory.VILLAGE || it in occupiedTiles }) {
            return false
        }

        if (center.neighbors.values.any { it.category == TileCategory.FOREST }) {
            return false
        }

        val alreadyExpanded = incidentsById.values.any {
            it is CityExpansion && it.location() == center && it != incident
        }
        if (alreadyExpanded) { return false }

        occupiedTiles.add(center)
        return true
    }

    /**
     * at least one tile is not village
     */
//    private fun validateCloudCreation(area: List<Tile>): Boolean {
//        return area.any { it.category != TileCategory.VILLAGE && it !in occupiedTiles }
//    }

    /**
     * clouds cannot be created on same tile in same tick
     */
//    private fun noCreationOnSameTile(): Boolean {
//        incidentsByTick.values.forEach { incidents ->
//            val duplicatedTiles = incidents.filterIsInstance<CloudCreation>()
//                .flatMap { getAreas(it.location(), it.radius) }
//                .groupBy { it.id }
//                .filter { it.value.size > 1 }
//                .keys
//                .toList()
//            if (duplicatedTiles.any { id ->
//                    val tile = data.tilesById[id] ?: return@any true
//                    tile.category != TileCategory.VILLAGE && tile !in occupiedTiles
//                }
//            ) {
//                return false
//            }
//        }
//        return true
//    }

    private fun getAreas(tile: Tile, radius: Int): List<Tile> {
        return tile.coordinates.getAdjacents(radius)
            .mapNotNull { data.tilesByCoordinates[it] } + tile
    }

    private fun validateAnimalAttack(): Boolean {
        incidentsById.values.filter { it is AnimalAttack }
            .forEach { incident ->
                val center = incident.location()
                val area = getAreas(center, (incident as AnimalAttack).radius)
                if (!area.any { it.category == TileCategory.FOREST }) {
                    return false
                }
            }
        return true
    }

    private fun validateBeeHappy(): Boolean {
        incidentsById.values.filter { it is BeeHappy }
            .forEach { incident ->
                val center = incident.location()
                val area = center.coordinates.getAdjacents((incident as BeeHappy).radius)
                    .mapNotNull { data.tilesByCoordinates[it] } + center
                if (!area.any { it.category == TileCategory.MEADOW }) {
                    return false
                }
            }
        return true
    }

    private fun validateDrought(area: List<Tile>): Boolean {
        return area.any {
            (it.category == TileCategory.FIELD && it !in occupiedTiles) ||
                it.category == TileCategory.PLANTATION
        }
    }

    private fun crossValidateSowingPlans(): Boolean {
        val expansions = incidentsById.values
            .filterIsInstance<CityExpansion>()
            .map { it.tick() to it.location() }
            .sortedBy { it.first }

        val allSowingPlans = data.farmsById.values
            .flatMap {
                it.sowingPlans.entries.flatMap { (tick, sowingPlans) -> sowingPlans.map { tick to it } }
            }

        return allSowingPlans.all { (tick, sowingPlan) ->
            val tilesConvertedBeforeTick = expansions
                .takeWhile { it.first <= tick }
                .map { it.second }

            sowingPlan.fields.any {
                it.category == TileCategory.FIELD &&
                    it !in tilesConvertedBeforeTick &&
                    it.possiblePlants?.contains(sowingPlan.plant) == true
            }
        }
    }
}
