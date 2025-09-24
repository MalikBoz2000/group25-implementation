package utils

import kotlinx.serialization.json.Json
import utils.model.CloudModel
import utils.model.FarmModel
import utils.model.FarmsModel
import utils.model.IncidentModel
import utils.model.MapModel
import utils.model.ScenarioModel
import utils.model.TileModel

/**
 * Utility object for generating JSON strings for testing purposes.
 * Includes methods to create JSON representations of farms, scenarios, and maps.
 */
object TestingUtils {
    private val json = Json {
        prettyPrint = true
        encodeDefaults = true
        explicitNulls = false
    }

    fun farmsJson(vararg farm: FarmModel): String {
        return json.encodeToString(FarmsModel(farm.toList()))
    }

    fun scenarioJson(clouds: List<CloudModel> = emptyList(), incidents: List<IncidentModel> = emptyList()): String {
        return json.encodeToString(ScenarioModel(clouds, incidents))
    }

    fun mapJson(vararg tile: TileModel): String {
        return json.encodeToString(MapModel(tile.toList()))
    }
}
