package farmtests

import de.unisaarland.cs.se.selab.core.PathFinder
import de.unisaarland.cs.se.selab.enums.ActionType
import de.unisaarland.cs.se.selab.enums.Direction
import de.unisaarland.cs.se.selab.enums.PlantType
import de.unisaarland.cs.se.selab.enums.Shape
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.farm.Farm
import de.unisaarland.cs.se.selab.farm.Machine
import de.unisaarland.cs.se.selab.farm.action.Task
import de.unisaarland.cs.se.selab.handlers.MachineHandler
import de.unisaarland.cs.se.selab.parser.FarmParser
import de.unisaarland.cs.se.selab.parser.MapParser
import de.unisaarland.cs.se.selab.parser.SimulationData
import de.unisaarland.cs.se.selab.tile.Coordinates
import de.unisaarland.cs.se.selab.tile.PlantationPlant
import de.unisaarland.cs.se.selab.tile.Tile
import org.junit.jupiter.api.Test
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import kotlin.collections.mutableMapOf
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MachineHandlerTest {
    val farmstead5 = Tile(
        id = 5,
        coordinates = Coordinates(3, 3),
        category = TileCategory.FARMSTEAD,
        farmId = 1,
        shed = true,
        airflowDirection = null,
        shape = Shape.SQUARE
    )
    val farmstead2 = Tile(
        id = 10,
        coordinates = Coordinates(-1, 3),
        category = TileCategory.FARMSTEAD,
        farmId = 0,
        shed = true,
        airflowDirection = null,
        shape = Shape.SQUARE
    )

    val field2 = Tile(
        id = 2,
        coordinates = Coordinates(2, 2),
        category = TileCategory.FIELD,
        farmId = 1,
        maxSoilMoisture = 10000,
        possiblePlants = setOf(PlantType.PUMPKIN, PlantType.WHEAT),
        airflowDirection = Direction.E, // "90"
        shape = Shape.OCTAGONAL,
        neighbors = mutableMapOf(Direction.SE to farmstead5)

    )

    // Machines
    val newMachine = Machine(
        id = 42,
        name = "Born to Fail",
        possibleActions = setOf(ActionType.IRRIGATING, ActionType.SOWING, ActionType.HARVESTING),
        possiblePlants = setOf(PlantType.WHEAT, PlantType.OAT, PlantType.POTATO),
        durationPerAction = 2,
        currentLocation = farmstead5,
        homeLocation = farmstead5,
        brokenUntil = -1,
        isAvailable = true
    )

    // Farms
    val theFirstFarm = Farm(
        id = 1,
        name = "theFirstFarm",
        machines = mutableListOf(newMachine),
        sowingPlans = mutableMapOf(0 to mutableListOf()),
        tiles = mutableListOf(farmstead5, field2),
        harvestStorage = mutableMapOf()
    )

    // Machine Handler
    val data = SimulationData()
    val pF = PathFinder(data.tilesByCoordinates)
    val mH = MachineHandler(pF)

    @Test
    fun `Machine moves to new Tile`() {
        val map: String = "testConfig/small_map_scenario"
        val path = Paths.get("src/systemtest/resources/$map.json")
        val mapJson = Files.readString(path)
        val mapParser = MapParser(data)
        assertTrue(mapParser.parse(mapJson))

        data.machinesById[newMachine.id] = newMachine
        mH.move(newMachine, field2)
        assertEquals(newMachine.currentLocation, field2)
    }

    @Test
    fun `Machine checks shed to return to if one shed`() {
        data.tilesById[farmstead5.id] = farmstead5
        data.tilesById[field2.id] = field2
        data.tilesById[farmstead2.id] = farmstead2
        data.tilesByCoordinates[farmstead5.coordinates] = farmstead5

        val machineCopy = newMachine.copy(currentLocation = field2, homeLocation = farmstead5)
        data.machinesById[machineCopy.id] = machineCopy
        val shed = mH.findShedToReturn(machineCopy)
        assertEquals(farmstead5, shed)
    }

    @Test
    fun `Parsing Test for further MH Tests`() {
        val map: String = "testConfig/small_map_scenario"
        val mapPath = Paths.get("src/systemtest/resources/$map.json")
        val farm = "farm_json/farm_small_map_scenario"
        val farmPath = Paths.get("src/systemtest/resources/$farm.json")

        val mapJson = Files.readString(mapPath)

        val data = SimulationData()

        val mapParser = MapParser(data)
        assertTrue(mapParser.parse(mapJson))

        val farmJson = Files.readString(farmPath)
        val farmParser = FarmParser(data)
        assertTrue(farmParser.parse(farmJson))
    }

    @Test
    fun `Parsing Test for further map Tests`() {
        val map: String = "testConfig/small_map_oats"
        val mapPath = Paths.get("src/systemtest/resources/$map.json")
        val farm = "farm_json/farm_small_map_oats"
        val farmPath = Paths.get("src/systemtest/resources/$farm.json")

        val mapJson = Files.readString(mapPath)

        val data = SimulationData()

        val mapParser = MapParser(data)
        assertTrue(mapParser.parse(mapJson), "Map parsing failed.")
        val farmJson = Files.readString(farmPath)
        val farmParser = FarmParser(data)
        assertTrue(farmParser.parse(farmJson), "Farm parsing failed.")
    }
    // check multiple sheds

    // traversal
    val map: String = "testConfig/small_map_scenario"
    val farm = "farm_json/farm_small_map_scenario"
    val mapPath: Path = Paths.get("src/systemtest/resources/$map.json")
    val farmPath: Path = Paths.get("src/systemtest/resources/$farm.json")
    val mapJson: String = Files.readString(mapPath)
    val farmJson: String = Files.readString(farmPath)
    val newData = SimulationData()
    val mapParser = MapParser(newData)
    val farmParser = FarmParser(newData)

    @Test
    fun `Machine can travers valid tile`() {
        assertTrue(mapParser.parse(mapJson), "Map parsing failed.")
        assertTrue(farmParser.parse(farmJson), "Farm parsing failed.")

        val tile8 = newData.tilesById[8]!!
        val tile1 = newData.tilesById[1]!!
        val machine = newData.machinesById[0]!!
        machine.currentLocation = tile1

        assertTrue(mH.canTraverse(tile8, machine), "Tile 8 should not be traversable.")
    }

    @Test
    fun `Machine can't travers tile of another farm`() {
        assertTrue(mapParser.parse(mapJson), "Map parsing failed.")
        assertTrue(farmParser.parse(farmJson), "Farm parsing failed.")

        val tile2 = newData.tilesById[2]!!
        val othersFarmstead = newData.tilesById[5]!!
        // try for plantation of other plantation
        val tile1 = newData.tilesById[1]!!
        val machine = newData.machinesById[0]!!
        machine.currentLocation = tile1

        assertFalse(mH.canTraverse(tile2, machine), "Tile 2 should not be traversable since dif farm.")
        assertFalse(mH.canTraverse(othersFarmstead, machine), "Tile 5 should not be traversable since dif farm.")
    }

    @Test
    fun `Machine can travers through village if no harvest`() {
        assertTrue(mapParser.parse(mapJson), "Map parsing failed.")
        assertTrue(farmParser.parse(farmJson), "Farm parsing failed.")

        val tile15 = newData.tilesById[15]!!
        val tile16 = newData.tilesById[16]!!
        val machine = newData.machinesById[0]!!
        machine.currentLocation = tile15
        assertTrue(mH.canTraverse(tile16, machine), "machine can traverse village if no harvest.")
    }

    @Test
    fun `Machine can't travers through village if harvested`() {
        assertTrue(mapParser.parse(mapJson), "Map parsing failed.")
        assertTrue(farmParser.parse(farmJson), "Farm parsing failed.")

        val tile15 = newData.tilesById[15]!!
        val tile16 = newData.tilesById[16]!!
        val machine = newData.machinesById[0]!!
        machine.currentLocation = tile15
        machine.carriedHarvest.put(PlantType.POTATO, 10000)

        assertFalse(mH.canTraverse(tile16, machine), "machine can't traverse village if has harvest.")
    }

    @Test
    fun `Machine can't travers through Forrest`() {
        assertTrue(mapParser.parse(mapJson), "Map parsing failed.")
        assertTrue(farmParser.parse(farmJson), "Farm parsing failed.")

        val tile7 = newData.tilesById[7]!!
        val tile11 = newData.tilesById[11]!!
        val machine = newData.machinesById[1]!!
        machine.currentLocation = tile7

        assertFalse(mH.canTraverse(tile11, machine), "machine can't traverse forrest.")
    }

    // Can Perform
    @Test
    fun `Machine can perform action`() {
        assertTrue(mapParser.parse(mapJson), "Map parsing failed.")
        assertTrue(farmParser.parse(farmJson), "Farm parsing failed.")
        val machine = newData.machinesById[1]!!

        val tile2 = newData.tilesById[2]!!
        val tile7 = newData.tilesById[7]!!
        val egTask = Task(ActionType.SOWING, PlantType.POTATO, tile7, 1, 1)
        machine.currentLocation = tile2
        assertTrue(mH.canPerform(machine, egTask, 14), "Machine should be able to perform action.")
    }

    @Test
    fun `Machine can't perform action`() {
        assertTrue(mapParser.parse(mapJson), "Map parsing failed.")
        assertTrue(farmParser.parse(farmJson), "Farm parsing failed.")
        val machine = newData.machinesById[1]!!

        val tile2 = newData.tilesById[2]!!
        val tile7 = newData.tilesById[7]!!
        val egTask = Task(ActionType.WEEDING, PlantType.POTATO, tile7, 1, 1)
        machine.currentLocation = tile2
        assertFalse(mH.canPerform(machine, egTask, 14), "Action not suported by machine")
    }

    @Test
    fun `Machine does not have enough duration`() {
        assertTrue(mapParser.parse(mapJson), "Map parsing failed.")
        assertTrue(farmParser.parse(farmJson), "Farm parsing failed.")
        val machine = newData.machinesById[1]!!

        val tile2 = newData.tilesById[2]!!
        val tile7 = newData.tilesById[7]!!
        val egTask = Task(ActionType.SOWING, PlantType.POTATO, tile7, 1, 1)
        machine.currentLocation = tile2
        assertFalse(mH.canPerform(machine, egTask, 3), "Machine does not have enough time to perform action")
    }

    @Test
    fun `Machine can't do action on another farm's tile`() {
        assertTrue(mapParser.parse(mapJson), "Map parsing failed.")
        assertTrue(farmParser.parse(farmJson), "Farm parsing failed.")

        val tile2 = newData.tilesById[2]!!
        val tile1 = newData.tilesById[1]!!
        val tile10 = newData.tilesById[10]!!
        val tile8 = newData.tilesById[8]!!

        val otherFarmMachine = Machine(
            id = 11,
            name = "OtherFarmMachine",
            currentLocation = tile1,
            homeLocation = tile10,
            possibleActions = setOf(ActionType.IRRIGATING, ActionType.SOWING, ActionType.HARVESTING),
            possiblePlants = setOf(PlantType.APPLE, PlantType.CHERRY, PlantType.GRAPE, PlantType.PUMPKIN),
            sheds = mutableListOf(tile10)
        )
        val egTask = Task(ActionType.IRRIGATING, PlantType.APPLE, tile2)
        assertFalse(mH.canPerform(otherFarmMachine, egTask, 14), "Machine can't do action on another farm's tile.")
        assertTrue(
            mH.canPerform(otherFarmMachine, egTask.copy(tile = tile8), 14),
            "Machine can do action on its own tile."
        )
    }

    @Test
    fun `Machine can't do action if not available or broken`() {
        assertTrue(mapParser.parse(mapJson), "Map parsing failed.")
        assertTrue(farmParser.parse(farmJson), "Farm parsing failed.")

        val tile1 = newData.tilesById[1]!!
        val tile10 = newData.tilesById[10]!!
        val tile8 = newData.tilesById[8]!!

        val otherFarmMachine = Machine(
            id = 11,
            name = "OtherFarmMachine",
            currentLocation = tile1,
            homeLocation = tile10,
            possibleActions = setOf(ActionType.IRRIGATING, ActionType.SOWING, ActionType.HARVESTING),
            possiblePlants = setOf(PlantType.APPLE, PlantType.CHERRY, PlantType.GRAPE, PlantType.PUMPKIN),
            sheds = mutableListOf(tile10),
            isAvailable = false
        )
        val egTask = Task(ActionType.IRRIGATING, PlantType.APPLE, tile8)
        assertFalse(mH.canPerform(otherFarmMachine, egTask, 14), "Machine can do action if its not available.")
    }

    // Possible Machine
    @Test
    fun `Get a valid machines`() {
        assertTrue(mapParser.parse(mapJson), "Map parsing failed.")
        assertTrue(farmParser.parse(farmJson), "Farm parsing failed.")

        val tile1 = newData.tilesById[1]!!
        val tile10 = newData.tilesById[10]!!
        val tile8 = newData.tilesById[8]!!
        val machine = newData.machinesById[0]!!
        val otherFarmMachine = Machine(
            id = 11,
            name = "OtherFarmMachine",
            currentLocation = tile1,
            homeLocation = tile10,
            possibleActions = setOf(ActionType.IRRIGATING, ActionType.SOWING, ActionType.HARVESTING),
            possiblePlants = setOf(PlantType.APPLE, PlantType.CHERRY, PlantType.GRAPE, PlantType.PUMPKIN),
            sheds = mutableListOf(tile10),
            durationPerAction = 6
        )
        val egTask = Task(ActionType.HARVESTING, PlantType.APPLE, tile8)
        val resultMachine = mH.getPossibleMachine(mutableListOf(machine, otherFarmMachine), egTask, 14)
        assertEquals(otherFarmMachine, resultMachine)
        val newResultingMachine = mH.getPossibleMachine(
            mutableListOf(machine, otherFarmMachine.copy(durationPerAction = 8)),
            egTask,
            14
        ) // increased duration so machine is preferable
        assertEquals(machine, newResultingMachine)
    }

    @Test
    fun `Get a invalid machines`() {
        assertTrue(mapParser.parse(mapJson), "Map parsing failed.")
        assertTrue(farmParser.parse(farmJson), "Farm parsing failed.")

        val tile1 = newData.tilesById[1]!!
        val tile10 = newData.tilesById[10]!!
        val tile8 = newData.tilesById[8]!!
        val machine = newData.machinesById[0]!!
        val otherFarmMachine = Machine(
            id = 11,
            name = "OtherFarmMachine",
            currentLocation = tile1,
            homeLocation = tile10,
            possibleActions = setOf(ActionType.IRRIGATING, ActionType.SOWING, ActionType.HARVESTING),
            possiblePlants = setOf(PlantType.APPLE, PlantType.CHERRY, PlantType.PUMPKIN),
            sheds = mutableListOf(tile10),
            durationPerAction = 6
        )
        val egTask = Task(ActionType.HARVESTING, PlantType.ALMOND, tile8)
        val resultMachine = mH.getPossibleMachine(mutableListOf(machine, otherFarmMachine), egTask, 14)
        assertNull(resultMachine, "No possible machine for this planType")
        val egTask2 = Task(ActionType.CUTTING, PlantType.CHERRY, tile8)
        val resultMachine2 = mH.getPossibleMachine(mutableListOf(machine, otherFarmMachine), egTask2, 14)
        assertNull(resultMachine2, "No possible machine for this planType")
    }

    @Test
    fun `Machine actions Harvesting`() {
        assertTrue(mapParser.parse(mapJson), "Map parsing failed.")
        assertTrue(farmParser.parse(farmJson), "Farm parsing failed.")

        val task = Task(ActionType.HARVESTING, PlantType.CHERRY, newData.tilesById[8]!!)

        mH.tickActions(newData.farmsById[0]!!, mutableListOf(task), 14)
        assertEquals(0, newData.tilesById[8]?.plant?.currentHarvestEstimate)
    }

    // Machine actions
    val newMap: String = "testConfig/small_map_unit"
    val newFarm: String = "farm_json/farm_small_map_unit"
    val newMapPath: Path = Paths.get("src/systemtest/resources/$newMap.json")
    val newFarmPath: Path = Paths.get("src/systemtest/resources/$newFarm.json")
    val newDataNew = SimulationData()
    val newMapJson: String = Files.readString(newMapPath)
    val newFarmJson: String = Files.readString(newFarmPath)
    val newMapParser = MapParser(newDataNew)
    val newFarmParser = FarmParser(newDataNew)

    @Test
    fun `Machine actions IRRIGATING`() {
        assertTrue(newMapParser.parse(newMapJson), "Map parsing failed.")
        assertTrue(newFarmParser.parse(newFarmJson), "Farm parsing failed.")

        val tile = newDataNew.tilesById[1] ?: error("Tile not found.")
        val farm = newDataNew.farmsById[0] ?: error("Farm not found.") // detekt suggestion
        val task = Task(ActionType.IRRIGATING, PlantType.APPLE, tile)

        mH.tickActions(farm, mutableListOf(task), 9)
        assertEquals(1000, newDataNew.tilesById[1]?.soilMoisture)
    }

    @Test
    fun `Machine actions Cutting`() {
        assertTrue(newMapParser.parse(newMapJson), "Map parsing failed.")
        assertTrue(newFarmParser.parse(newFarmJson), "Farm parsing failed.")

        val tile = newDataNew.tilesById[1] ?: error("Tile not found.")
        val farm = newDataNew.farmsById[0] ?: error("Farm not found.") // detekt suggestion
        val task = Task(ActionType.CUTTING, PlantType.APPLE, tile)
        val tick = PlantType.APPLE.periods.cutting.min()
        mH.tickActions(farm, mutableListOf(task), tick)
        val plantTile = newDataNew.tilesById[1]?.plant ?: error("no plant")
        val appleTile = plantTile as PlantationPlant
        assertEquals(tick, appleTile.lastCut)
    }

    @Test
    fun `Machine actions Mowing`() {
        assertTrue(newMapParser.parse(newMapJson), "Map parsing failed.")
        assertTrue(newFarmParser.parse(newFarmJson), "Farm parsing failed.")

        val tile2 = newDataNew.tilesById[2] ?: error("Tile not found.")
        val tile14 = newDataNew.tilesById[14] ?: error("Tile not found.")
        val farm = newDataNew.farmsById[1] ?: error("Farm not found.") // detekt suggestion
        val task1 = Task(ActionType.SOWING, PlantType.WHEAT, tile2)
        val task2 = Task(ActionType.SOWING, PlantType.WHEAT, tile14)
        val tick = PlantType.WHEAT.periods.sowing.min()
        mH.tickActions(farm, mutableListOf(task1, task2), tick)
        val fieldTile1 = tile2.plant ?: error("no plant")
        val fieldTile2 = tile14.plant ?: error("no plant")
        assertEquals(PlantType.WHEAT, fieldTile1.type)
        assertEquals(PlantType.WHEAT, fieldTile2.type)
    }
}
