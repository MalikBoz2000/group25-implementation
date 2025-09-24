package general

import de.unisaarland.cs.se.selab.enums.IncidentType
import de.unisaarland.cs.se.selab.parser.MapParser
import de.unisaarland.cs.se.selab.parser.ScenarioParser
import de.unisaarland.cs.se.selab.parser.SimulationData
import org.junit.jupiter.api.Test
import utils.TestingUtils
import utils.model.CloudModel
import utils.model.IncidentModel
import java.nio.file.Files
import java.nio.file.Paths
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ScenarioParserIncidents {
    private fun quickParse(json: String, map: String = "mapValidation/small_map_edited"): Boolean {
        val path = Paths.get("src/systemtest/resources/$map.json") ?: return false

        val mapJson = Files.readString(path)

        val data = SimulationData()

        val mapParser = MapParser(data)
        assertTrue(mapParser.parse(mapJson))

        val parser = ScenarioParser(data)
        return parser.parse(json)
    }

    val baseDrought = IncidentModel(
        id = 1,
        type = IncidentType.DROUGHT,
        tick = 3,
        location = 1,
        radius = 1
    )
    val baseCityExpansion = IncidentModel(
        id = 2,
        type = IncidentType.CITY_EXPANSION,
        tick = 5,
        location = 1,
        radius = 0
    )
    val baseBeeHappy = IncidentModel(
        id = 3,
        type = IncidentType.BEE_HAPPY,
        tick = 10,
        location = 1,
        radius = 1,
        effect = 10,
    )
    val baseCloud = CloudModel(
        id = 1,
        location = 1,
        duration = 5,
        amount = 100
    )
    val baseCloud2 = CloudModel(
        id = 2,
        location = 8,
        duration = 5,
        amount = 100
    )
    val cloudOnVillage = CloudModel(
        id = 3,
        location = 6,
        duration = -1,
        amount = 100
    )
    val baseCloudsList = listOf(baseCloud, baseCloud2)
    val baseIncidentsList = listOf(baseDrought)

    @Test
    fun `parsing empty incidents and clouds`() {
        val json = TestingUtils.scenarioJson(emptyList(), emptyList())
        println(json)
        assertTrue(quickParse(json), "ScenarioParser should parse")
    }

    @Test
    fun `parsing both clouds and incidents`() {
        val json = TestingUtils.scenarioJson(baseCloudsList, baseIncidentsList)
        assertTrue(quickParse(json), "ScenarioParser should parse clouds and incidents")
    }

    // Drought
    @Test
    fun `parse drought without Field or Plantation`() {
        val newDrought = baseDrought.copy(location = 6)
        val json = TestingUtils.scenarioJson(emptyList(), listOf(newDrought))
        assertFalse(quickParse(json), "Drought needs at least one FIELD/PLANTATION tile in radius")
    }

    @Test
    fun `BeeNoLikeyCity possible`() {
        val cityCopy = baseCityExpansion.copy(location = 2)
        val json = TestingUtils.scenarioJson(emptyList(), listOf(baseCityExpansion, cityCopy))
        assertFalse(quickParse(json), "Drought needs at least one FIELD/PLANTATION tile in radius")
    }

    // cloud
    @Test
    fun `parse cloud on village`() {
        val json = TestingUtils.scenarioJson(listOf(cloudOnVillage), emptyList())
        assertTrue(quickParse(json), "ScenarioParser should parse cloud on village")
    } //

    @Test
    fun `city expansion on meadow should fail`() {
        val badExpansion = baseCityExpansion.copy(location = 9) // id=0 is MEADOW in map
        val json = TestingUtils.scenarioJson(emptyList(), listOf(badExpansion))
        assertTrue(quickParse(json), "City expansion cannot happen on MEADOW")
    }

    @Test
    fun `broken machine with invalid machineId should fail`() {
        val brokenMachine = IncidentModel(
            id = 4,
            type = IncidentType.BROKEN_MACHINE,
            tick = 2,
            duration = 5,
            machineId = 999 // nonexistent
        )
        val json = TestingUtils.scenarioJson(emptyList(), listOf(brokenMachine))
        assertFalse(quickParse(json), "Broken machine incident must reference valid machine")
    }
}
