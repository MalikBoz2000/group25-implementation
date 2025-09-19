package de.unisaarland.cs.se.selab.parser
import com.github.erosb.jsonsKema.*
import de.unisaarland.cs.se.selab.enums.IncidentType
import org.json.JSONArray
import org.json.JSONObject
import de.unisaarland.cs.se.selab.parser.SimulationData
import de.unisaarland.cs.se.selab.environment.Cloud
import de.unisaarland.cs.se.selab.environment.incident.*


class ScenarioParser (private val data: SimulationData = SimulationData()) {
    private val cloudsById: MutableMap<Int, Cloud> = mutableMapOf()
    private val incidentsById: MutableMap<Int, Incident> = mutableMapOf()
    private val cloudsLocations: MutableSet<Int> = mutableSetOf()
    private val incidentsByTick: MutableMap<Int, MutableList<Incident>> = mutableMapOf()
    private val occupiedTilesByTick: MutableMap<Int, MutableSet<Int>> = mutableMapOf()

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
        return parseClouds(clouds) && parseIncidents(incidents)
    }

    private fun parseClouds(clouds: JSONArray): Boolean {
        clouds.forEach { cloud ->
            if (cloud is JSONObject) {
                val newCloud = validateAndCreateCloud(cloud).getOrElse { return false }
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

    private fun validateAndCreateCloud(cloud: JSONObject): Result<Cloud> {
        val id = cloud.getInt(JsonKeys.ID)
        val location = cloud.getInt(JsonKeys.LOCATION)
        if (location in this.cloudsLocations) {
            return Result.failure(ParserException("2 clouds on one tile"))
        }
        this.cloudsLocations.add(location)
        val locationTile = data.tilesById[location] ?: return Result.failure(ParserException("cloud location doesn't exist!"))
        val duration = cloud.getInt(JsonKeys.DURATION)
        val amount = cloud.getInt(JsonKeys.AMOUNT)
        return Result.success(
            Cloud(
                id,
                locationTile,
                amount,
                duration,
                duration,
            )
        )
    }

    private fun parseIncidents(incidents: JSONArray): Boolean {
        incidents.forEach { incident ->
            if (incident is JSONObject) {
                val newIncident = validateAndCreateIncident(incident).getOrElse { return false }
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
        return true
    }

    private fun validateAndCreateIncident(incident: JSONObject): Result<Incident> {
        val id = incident.getInt(JsonKeys.ID)
        val tick = incident.getInt(JsonKeys.TICK)
        val location = incident.optInt(JsonKeys.LOCATION)
        val radius = incident.optInt(JsonKeys.RADIUS)
        val duration = incident.optInt(JsonKeys.DURATION)
        val effect = incident.optInt(JsonKeys.EFFECT)
        val machineId = incident.optInt(JsonKeys.MACHINE_ID)
        val amount = incident.optInt(JsonKeys.AMOUNT)
        val newIncident = when (incident.getString(JsonKeys.TYPE)) {
            JsonKeys.DROUGHT -> {
                val tile = data.tilesById[location] ?: return Result.failure(ParserException("tile id doesn't exist"))
                Drought(id, tick, tile, radius, data.tilesByCoordinates, IncidentType.DROUGHT)
            }
            JsonKeys.ANIMAL_ATTACK-> {
                val tile = data.tilesById[location] ?: return Result.failure(ParserException("tile id doesn't exist"))
                AnimalAttack(id, tick, tile, radius, IncidentType.ANIMAL_ATTACK, data.tilesByCoordinates)
            }
            JsonKeys.BEE_HAPPY -> {
                val tile = data.tilesById[location] ?: return Result.failure(ParserException("tile id doesn't exist"))
                BeeHappy(id, tick, tile, radius, IncidentType.BEE_HAPPY, effect.toDouble(), data.tilesByCoordinates)
            }
            JsonKeys.CLOUD_CREATION -> {
                val tile = data.tilesById[location] ?: return Result.failure(ParserException("tile doesn't exist"))
                CloudCreation(id, tick, tile, radius, IncidentType.CLOUD_CREATION, data.cloudsById, data.tilesByCoordinates, duration, amount)
            }
            JsonKeys.BROKEN_MACHINE -> {
                val machine = data.machinesById[machineId] ?: return Result.failure(ParserException("machine doesn't exist"))
                BrokenMachine(id, tick, null, 0, machine, duration, IncidentType.BROKEN_MACHINE)
            }
            JsonKeys.CITY_EXPANSION -> {
                val tile = data.tilesById[location] ?: return Result.failure(ParserException("tile id doesn't exist"))
                CityExpansion(id, tick, tile, 0, IncidentType.CITY_EXPANSION, data.farmsById)
            }

            else -> {return Result.failure(ParserException("no such incident type"))}
        }
        return Result.success(newIncident)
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

            else -> {return false}
        }
        return incident.keySet() == allowedKeys
    }

    private fun validateCityExpansion(): Boolean {
        TODO()
    }

    private fun validateCloudCreation(): Boolean {
        TODO()
    }

    private fun validateAnimalAttack(): Boolean {
        TODO()
    }

    private fun validateBeeHappy(): Boolean {
        TODO()
    }

    private fun validateDrought(): Boolean {
        TODO()
    }

    private fun validateBrokenMachine(): Boolean {
        TODO()
    }

    private fun crossValidateSowingPlans(): Boolean {
        TODO()
    }

}