package general

import de.unisaarland.cs.se.selab.enums.PlantType
import de.unisaarland.cs.se.selab.enums.Shape
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.farm.Farm
import de.unisaarland.cs.se.selab.farm.SowingPlan
import de.unisaarland.cs.se.selab.farm.action.Task
import de.unisaarland.cs.se.selab.handlers.FarmHandler
import de.unisaarland.cs.se.selab.handlers.MachineHandler
import de.unisaarland.cs.se.selab.tile.Coordinates
import de.unisaarland.cs.se.selab.tile.Plant
import de.unisaarland.cs.se.selab.tile.Tile
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import kotlin.test.assertTrue

class FarmHandlerTests {

    // Use a mutable Simulation yearTick instead of mocking
    object Simulation {
        var yearTick: Int = 0
    }

    private fun createTestTile(
        id: Int,
        category: TileCategory = TileCategory.MEADOW,
        coordinates: Coordinates,
        soilMoisture: Int = 0,
        sunlight: Int = 100,
        plant: Plant? = null,
        possiblePlants: Set<PlantType>? = emptySet(),
        farmId: Int,
        fallowUntil: Int
    ): Tile {
        return Tile(
            id = id,
            coordinates = coordinates,
            category = category,
            shape = Shape.OCTAGONAL,
            soilMoisture = soilMoisture,
            sunlight = sunlight,
            plant = plant,
            possiblePlants = possiblePlants,
            farmId = farmId,
            fallowUntil = fallowUntil
        )
    }

    private lateinit var machineHandler: MachineHandler
    private lateinit var farmHandler: FarmHandler

    @BeforeEach
    fun setup() {
        machineHandler = mock()
    }

    @Test
    fun `machineHandler should process an empty farm`() {
        Simulation.yearTick = 0
        val fakeFarm = Farm(
            id = 1,
            name = "fakeFarm",
            machines = mutableListOf(),
            sowingPlans = mutableMapOf(0 to mutableListOf()),
            tiles = mutableListOf(),
            harvestStorage = mutableMapOf()
        )

        // Initialize farmHandler here
        farmHandler = FarmHandler(mutableMapOf(1 to fakeFarm), machineHandler)

        // Call the method under test
        farmHandler.performFarmActions(0)

        // Capture the task list argument to verify it is empty
        val taskListCaptor = argumentCaptor<MutableList<Task>>()
        verify(machineHandler).tickActions(eq(fakeFarm), taskListCaptor.capture(), eq(0))

        assertTrue(taskListCaptor.firstValue.isEmpty(), "Expected task list to be empty")
    }

    @Test
    fun `FarmHandler returns no sowing tasks for Potato if sowing plans exist`() {
        Simulation.yearTick = 0
        val tile1 = createTestTile(
            id = 23,
            category = TileCategory.FIELD,
            coordinates = Coordinates(0, 2),
            soilMoisture = 0,
            plant = null,
            farmId = 1,
            fallowUntil = -1
        )
        val sowingPlan = SowingPlan(
            id = 0, // unique plan id
            tick = 0, // plan activates at tick 0
            plant = PlantType.POTATO,
            fields = mutableListOf(tile1)
        )
        val sowingPlansMap: MutableMap<Int, MutableList<SowingPlan>> =
            mutableMapOf(0 to mutableListOf(sowingPlan))

        val fakeFarm = Farm(
            id = 1,
            name = "fakeFarm",
            machines = mutableListOf(),
            sowingPlans = sowingPlansMap, // sow at tick 0
            tiles = mutableListOf(tile1),
            harvestStorage = mutableMapOf()
        )

        farmHandler = FarmHandler(mutableMapOf(1 to fakeFarm), machineHandler)

        farmHandler.performFarmActions(0)

        val taskListCaptor = argumentCaptor<MutableList<Task>>()
        verify(machineHandler).tickActions(eq(fakeFarm), taskListCaptor.capture(), eq(0))

        val tasks = taskListCaptor.firstValue
        assertTrue(tasks.isEmpty(), "No Sowing Season for Potato")
    }

//    @Test
//    fun `FarmHandler returns sowing task for  if sowing plans exist`() {
//        val potatoTick = PlantType.POTATO.periods.sowing
//        val validPotatoTick = potatoTick.first()
//        Simulation.yearTick = validPotatoTick
//        val tile1 = createTestTile(
//            id = 23,
//            category = TileCategory.FIELD,
//            coordinates = Coordinates(0, 2),
//            soilMoisture = 500,
//            plant = null,
//            possiblePlants = setOf(PlantType.POTATO),
//            farmId = 1,
//            fallowUntil = -1
//        )
//        val sowingPlan = SowingPlan(
//            id = 0,
//            tick = validPotatoTick,
//            plant = PlantType.POTATO,
//            fields = mutableListOf(tile1)
//        )
//        val sowingPlansMap: MutableMap<Int, MutableList<SowingPlan>> =
//            mutableMapOf(validPotatoTick to mutableListOf(sowingPlan))
//
//        val fakeFarm = Farm(
//            id = 1,
//            name = "fakeFarm",
//            machines = mutableListOf(),
//            sowingPlans = sowingPlansMap,
//            tiles = mutableListOf(tile1),
//            harvestStorage = mutableMapOf()
//        )
//        farmHandler = FarmHandler(mutableMapOf(1 to fakeFarm), machineHandler)
//        val tasks = farmHandler.getSowingPlans(Simulation.yearTick, fakeFarm)
//        val sowingTask = tasks.first()
//        assertEquals(ActionType.SOWING, sowingTask.actionType)
//        assertEquals(PlantType.POTATO, sowingTask.plantType)
//        assertEquals(tile1, sowingTask.tile)
//    }
}
