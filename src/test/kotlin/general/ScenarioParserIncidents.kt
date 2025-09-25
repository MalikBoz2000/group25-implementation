package general

import de.unisaarland.cs.se.selab.enums.ActionType
import de.unisaarland.cs.se.selab.enums.Direction
import de.unisaarland.cs.se.selab.enums.IncidentType
import de.unisaarland.cs.se.selab.enums.PlantType
import de.unisaarland.cs.se.selab.enums.Shape
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.environment.incident.BrokenMachine
import de.unisaarland.cs.se.selab.environment.incident.Incident
import de.unisaarland.cs.se.selab.farm.Machine
import de.unisaarland.cs.se.selab.parser.MapParser
import de.unisaarland.cs.se.selab.parser.ScenarioParser
import de.unisaarland.cs.se.selab.parser.SimulationData
import de.unisaarland.cs.se.selab.tile.Coordinates
import de.unisaarland.cs.se.selab.tile.Tile
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.kotlin.whenever
import utils.TestingUtils
import utils.model.CloudModel
import utils.model.IncidentModel
import java.nio.file.Files
import java.nio.file.Paths
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ScenarioParserIncidents {
    private fun quickParse(json: String, map: String = "testConfig/small_map_scenario"): Boolean {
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
        id = 4,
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
    val baseCloudCreation = IncidentModel(
        id = 5,
        type = IncidentType.CLOUD_CREATION,
        tick = 10,
        location = 2,
        radius = 1,
        duration = 5,
        amount = 100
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
    fun `drought with nearby Field and Plantation`() {
        val newDrought = baseDrought.copy(location = 9, radius = 12)
        val json = TestingUtils.scenarioJson(emptyList(), listOf(newDrought))
        assertTrue(quickParse(json), "Drought should parse when having a field/plantation nearby")
    }

    @Test
    fun `invalid drought after City Expansion`() {
        val newDrought = baseDrought.copy(location = 14, radius = 0, tick = 2, id = 3)
        val newCity = baseCityExpansion.copy(location = 14, tick = 2, id = 2)
        val json = TestingUtils.scenarioJson(emptyList(), listOf(newDrought, newCity))
        assertFalse(quickParse(json), "Drought can't happen when city has turned field to village")
    }

    @Test
    fun `valid drought after City Expansion`() {
        val newDrought = baseDrought.copy(location = 14, radius = 1, tick = 3)
        val newCity = baseCityExpansion.copy(location = 14, tick = 2)
        val json = TestingUtils.scenarioJson(emptyList(), listOf(newDrought, newCity))
        println(json)
        assertTrue(quickParse(json), "Drought can happen when city has taken place but other F/P tiles there ")
    }

    // City expansion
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

    @Test // custom map
    fun `city expansion on field success`() {
        val data = SimulationData()

        val villageTile = Tile(
            id = 3,
            coordinates = Coordinates(-1, -1),
            category = TileCategory.VILLAGE,
            shape = Shape.SQUARE,
        )
        val fieldTile = Tile(
            id = 1,
            coordinates = Coordinates(2, 2),
            category = TileCategory.FIELD,
            missedActions = mutableListOf<ActionType>(),
            incidentsApplied = mutableListOf<Incident>(),
            shape = Shape.OCTAGONAL,
            neighbors = mutableMapOf(
                Direction.NW to villageTile
            )
        )
        // set up
        data.tilesById[fieldTile.id] = fieldTile
        data.tilesById[villageTile.id] = villageTile
        val parser = ScenarioParser(data)
        // json
        val json = """
            {
              "clouds": [],
              "incidents": [{"id": 1, "type": "CITY_EXPANSION", "tick": 3, "location": 1 }]
            }
        """.trimIndent()

        val parsed = parser.parse(json)
        assertTrue(parsed, "City expansion should happen on FIELD")
    }

    @Test
    fun `city expansion has no village`() {
        val badExpansion = baseCityExpansion.copy(location = 9) // id=0 is MEADOW in map
        val json = TestingUtils.scenarioJson(emptyList(), listOf(badExpansion))
        assertFalse(quickParse(json), "City expansion should not happen without a nearby village")
    }

    @Test
    fun `invalid City Expansion next to forrest`() {
        val newCity = baseCityExpansion.copy(location = 7, tick = 2)
        val json = TestingUtils.scenarioJson(emptyList(), listOf(newCity))
        assertFalse(quickParse(json), "City cant happen if it adjoins Forrest")
    }

    @Test
    fun `City Expansion not invalidates another incident in same tick`() {
        val newCity = baseCityExpansion.copy(location = 14, tick = 2, id = 3)
        val newDrought = baseDrought.copy(location = 14, tick = 2, id = 2, radius = 0)
        val json = TestingUtils.scenarioJson(emptyList(), listOf(newCity, newDrought))
        assertTrue(quickParse(json), "City should not invalidate another incident in same tick")
    }

    @Test
    fun `City Expansion invalidates another incident in same tick`() {
        val newCity = baseCityExpansion.copy(location = 14, tick = 2, id = 1)
        val newDrought = baseDrought.copy(location = 14, tick = 2, id = 2, radius = 0)
        val json = TestingUtils.scenarioJson(emptyList(), listOf(newCity, newDrought))
        println(json)
        assertFalse(quickParse(json), "City should not invalidate another incident in same tick")
    }

    // Animal Attack
    @Test
    fun `Animal Attack should happen near a forest`() {
        val json = TestingUtils.scenarioJson(emptyList(), listOf(baseAnimalAttack.copy(location = 8)))
        assertTrue(quickParse(json), "Animal Attack should happen near a forest")
    }

    @Test
    fun `Animal Attack without a nearby forest`() {
        val json = TestingUtils.scenarioJson(emptyList(), listOf(baseAnimalAttack.copy(location = 2)))
        assertFalse(quickParse(json), "Animal Attack should not happen without a nearby forest")
    }

    // BeeHappy
    @Test
    fun `BeeHappy no meadow in radius`() {
        val json = TestingUtils.scenarioJson(emptyList(), listOf(baseBeeHappy))
        assertFalse(quickParse(json), "Bee Happy should have a meadow in radius")
    }

    @Test
    fun `BeeHappy has meadow in radius`() {
        val json = TestingUtils.scenarioJson(emptyList(), listOf(baseBeeHappy.copy(location = 8)))
        println(json)
        assertTrue(quickParse(json), "Bee Happy has a meadow in radius")
    }

    @Test
    fun `BeeHappy has meadow but 1 radius`() {
        val json = TestingUtils.scenarioJson(emptyList(), listOf(baseBeeHappy.copy(location = 2)))
        assertTrue(quickParse(json), "Bee Happy should not work in a radius 1")
    } // ????

    @Test
    fun `BeeHappy has 2 meadow in radius`() {
        val json = TestingUtils.scenarioJson(emptyList(), listOf(baseBeeHappy.copy(location = 2, radius = 1)))
        assertTrue(quickParse(json), "Bee Happy should work with multiple meadows in radius")
    }

    @Test
    fun `BeeNoLikeyCity possible`() {
        val cityCopy = baseCityExpansion.copy(location = 2, id = 10)
        val json = TestingUtils.scenarioJson(emptyList(), listOf(baseCityExpansion, cityCopy))
        assertFalse(quickParse(json), "double city ")
    }

    // Cloud Creation
    @Test
    fun `parse Cloud Creation`() {
        val json = TestingUtils.scenarioJson(emptyList(), listOf(baseCloudCreation))
        assertTrue(quickParse(json), "ScenarioParser should parse cloud creation")
    }

    @Test
    fun `parse Cloud Creation on village`() {
        val invalidCloud = baseCloudCreation.copy(location = 6, radius = 0)
        val json = TestingUtils.scenarioJson(emptyList(), listOf(invalidCloud))
        assertFalse(quickParse(json), "Cloud Creation should not parse on only village")
    }

    @Test
    fun `parse 2 Cloud Creation on same tile`() {
        val json = TestingUtils.scenarioJson(emptyList(), listOf(baseCloudCreation, baseCloudCreation))
        assertFalse(quickParse(json), "Cloud Creation should not be in the same tile in the same tick")
    }

    @Test
    fun `parse 2 Cloud Creation on same tile with different radius`() {
        val newCLoudCreation = baseCloudCreation.copy(radius = 3)
        val json = TestingUtils.scenarioJson(emptyList(), listOf(baseCloudCreation, newCLoudCreation))
        assertFalse(quickParse(json), "Cloud Creation should not be in the same tile in the same tick")
    }

    @Test
    fun `parse Cloud Creation with City Expansion`() {
        val invalidCloud = baseCloudCreation.copy(location = 3, radius = 0, tick = 5)
        val cityExpansionSameTile = baseCityExpansion.copy(location = 3, tick = 3)
        val json = TestingUtils.scenarioJson(emptyList(), listOf(invalidCloud, cityExpansionSameTile))
        assertFalse(quickParse(json), "Cloud Creation should not parse with City Expansion on same tile")
    }

    @Test
    fun `2 Cloud Creations with overlapping village`() {
        val validCloudCreation1 = baseCloudCreation.copy(location = 17, radius = 1, tick = 5, id = 6)
        val validCloudCreation2 = baseCloudCreation.copy(location = 15, radius = 1, tick = 5, id = 2)
        val json = TestingUtils.scenarioJson(emptyList(), listOf(validCloudCreation1, validCloudCreation2))
        assertTrue(quickParse(json), "2 CLOUD_CREATION incidents overlap VILLAGE tile is valid")
    }

    @Test
    fun `2 Cloud Creations with overlapping village from CityExpansion`() {
        val validCloudCreation1 = baseCloudCreation.copy(location = 7, radius = 1, tick = 5, id = 6)
        val validCloudCreation2 = baseCloudCreation.copy(location = 18, radius = 1, tick = 5, id = 2)
        val cloudOnTile = baseCloud.copy(location = 14, duration = -1, amount = 100)
        val cityExpansion = baseCityExpansion.copy(location = 14, tick = 3, id = 3)
        val json = TestingUtils.scenarioJson(
            listOf(cloudOnTile),
            listOf(validCloudCreation1, validCloudCreation2, cityExpansion)
        )
        assertTrue(quickParse(json), "2 CLOUD_CREATION incidents overlap VILLAGE tile is valid")
    }

    // Broken Machine
    @Test
    fun `parse broken machine with valid machine id - success`() {
        // SetUp
        val data = SimulationData()
        val tile: Tile = mock()
        val tileId = 1
        whenever(tile.id).thenReturn(tileId)
        data.tilesById[tileId] = tile
        val newMachine = Machine(
            id = 42,
            name = "Born to Fail",
            possibleActions = setOf(ActionType.IRRIGATING, ActionType.SOWING, ActionType.HARVESTING),
            possiblePlants = setOf(PlantType.WHEAT, PlantType.OAT, PlantType.POTATO),
            durationPerAction = 2,
            currentLocation = tile,
            homeLocation = tile,
            brokenUntil = -1,
            isAvailable = true
        )

        data.machinesById[newMachine.id] = newMachine

        val parser = ScenarioParser(data)
        val json = """
{
    "clouds": [],
    "incidents": [
        {
            "id": 1,
            "type": "BROKEN_MACHINE",
            "tick": 5,
            "duration": 3,
            "machineId": ${newMachine.id}
        }
    ]
}
        """.trimIndent()

        // Act
        val parsed = parser.parse(json)

        // Assert
        assertTrue(parsed, "Parser should accept a valid BrokenMachine incident")
        assertTrue(data.incidentsById[1] is BrokenMachine, "Incident should be BrokenMachine")
        val bM = data.incidentsById[1] as BrokenMachine
        assertEquals(newMachine, bM.machine, "BrokenMachine should reference the provided machine")
        assertEquals(tile, bM.location(), "BrokenMachine location should be machine.currentLocation")
        assertEquals(3, bM.duration, "BrokenMachine duration should be set correctly")
        assertEquals(5, bM.tick(), "BrokenMachine tick should be parsed correctly")
    }

    // cloud
    @Test
    fun `parse cloud on village`() {
        val json = TestingUtils.scenarioJson(listOf(baseCloud.copy(location = 6)), emptyList())
        println(json)
        assertTrue(quickParse(json), "ScenarioParser should parse cloud on village")
    } //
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
