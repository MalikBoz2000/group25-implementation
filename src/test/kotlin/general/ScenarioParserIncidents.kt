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
        location = 1
    )
    val baseAnimalAttack = IncidentModel(
        type = IncidentType.ANIMAL_ATTACK,
        tick = 5,
        location = 11,
        radius = 1
    )
    val baseBeeHappy = IncidentModel(
        id = 3,
        type = IncidentType.BEE_HAPPY,
        tick = 10,
        location = 12,
        radius = 2,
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
    val baseCloudsList = listOf(baseCloud, baseCloud2)
    val baseIncidentsList = listOf(baseDrought)

    @Test
    fun `parsing empty incidents and clouds`() {
        val json = TestingUtils.scenarioJson(emptyList(), emptyList())
        assertTrue(quickParse(json), "ScenarioParser should parse")
    }

    @Test
    fun `parsing both clouds and incidents`() {
        val json = TestingUtils.scenarioJson(baseCloudsList, baseIncidentsList)
        assertTrue(quickParse(json), "ScenarioParser should parse clouds and incidents")
    }

    // Drought
    @Test
    fun `drought without Field or Plantation`() {
        val newDrought = baseDrought.copy(location = 6)
        val json = TestingUtils.scenarioJson(emptyList(), listOf(newDrought))
        assertFalse(quickParse(json), "Drought needs at least one FIELD/PLANTATION tile in radius")
    }

    @Test
    fun `BeeNoLikeyCity possible`() {
        val cityCopy = baseCityExpansion.copy(location = 2)
        val json = TestingUtils.scenarioJson(emptyList(), listOf(baseCityExpansion, cityCopy))
        assertFalse(quickParse(json), "Drought should ")
    }

    @Test
    fun `drought with nearby Field and Plantation`() {
        val newDrought = baseDrought.copy(location = 9)
        val json = TestingUtils.scenarioJson(emptyList(), listOf(newDrought))
        assertTrue(quickParse(json), "Drought should parse when having a field/plantation nearby")
    }

    // cloud
    @Test
    fun `parse cloud on village`() {
        val json = TestingUtils.scenarioJson(listOf(baseCloud.copy(location = 6)), emptyList())
        assertTrue(quickParse(json), "ScenarioParser should parse cloud on village")
    } //

    @Test
    fun `city expansion on meadow fail`() {
        val badExpansion = baseCityExpansion.copy(location = 0) // id=0 is MEADOW in map
        val json = TestingUtils.scenarioJson(emptyList(), listOf(badExpansion))
        assertFalse(quickParse(json), "City expansion cannot happen on MEADOW")
    }

    @Test
    fun `city expansion on road success`() {
        val badExpansion = baseCityExpansion.copy(location = 9) // id=0 is MEADOW in map
        val json = TestingUtils.scenarioJson(emptyList(), listOf(badExpansion))
        assertFalse(quickParse(json), "City expansion should happen on ROAD")
    }

    @Test
    fun `city expansion on field success`() {
        val badExpansion = baseCityExpansion.copy(location = 3) // id=0 is MEADOW in map
        val json = TestingUtils.scenarioJson(emptyList(), listOf(badExpansion))
        assertTrue(quickParse(json), "City expansion should happen on ROAD")
    }

    @Test
    fun `city expansion has no village`() {
        val badExpansion = baseCityExpansion.copy(location = 9) // id=0 is MEADOW in map
        val json = TestingUtils.scenarioJson(emptyList(), listOf(badExpansion))
        assertFalse(quickParse(json), "City expansion should not happen without a nearby village")
    }

    @Test
    fun `Animal Attack should happen in a forest`() {
        val json = TestingUtils.scenarioJson(emptyList(), listOf(baseAnimalAttack))
        assertTrue(quickParse(json), "Animal Attack should happen in a forest")
    }

    @Test
    fun `BeeHappy no meadow in radius`() {
        val json = TestingUtils.scenarioJson(emptyList(), listOf(baseBeeHappy))
        assertFalse(quickParse(json), "Bee Happy should have a meadow in radius")
    }

    @Test
    fun `BeeHappy has meadow in radius`() {
        val json = TestingUtils.scenarioJson(emptyList(), listOf(baseBeeHappy.copy(location = 8)))
        assertTrue(quickParse(json), "Bee Happy has a meadow in radius")
    }

    @Test
    fun `BeeHappy has meadow but 1 radius`() {
        val json = TestingUtils.scenarioJson(emptyList(), listOf(baseBeeHappy.copy(location = 2)))
        assertTrue(quickParse(json), "Bee Happy should not work in a radius 1")
    }

//    @Test
//    fun `broken machine with invalid machineId should fail`() {
//        val brokenMachine = IncidentModel(
//            id = 4,
//            type = IncidentType.BROKEN_MACHINE,
//            tick = 2,
//            duration = 5,
//            machineId = 999 // nonexistent
//        )
//        val json = TestingUtils.scenarioJson(emptyList(), listOf(brokenMachine))
//        assertTrue(quickParse(json), "Broken machine incident must reference valid machine")
//    }
}
