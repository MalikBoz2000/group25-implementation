package general

import de.unisaarland.cs.se.selab.core.Simulation
import de.unisaarland.cs.se.selab.enums.PlantType
import de.unisaarland.cs.se.selab.enums.Shape
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.farm.Farm
import de.unisaarland.cs.se.selab.farm.SowingPlan
import de.unisaarland.cs.se.selab.farm.action.Task
import de.unisaarland.cs.se.selab.handlers.FarmHandler
import de.unisaarland.cs.se.selab.handlers.MachineHandler
import de.unisaarland.cs.se.selab.parser.SimulationData
import de.unisaarland.cs.se.selab.tile.Coordinates
import de.unisaarland.cs.se.selab.tile.Plant
import de.unisaarland.cs.se.selab.tile.Tile
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FarmHandlerTests {
    val data = SimulationData()

    // Use a mutable Simulation yearTick instead of mocking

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
    fun `FarmHandler returns no sowing tasks for Potato if sowing plans exist in different tick`() {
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
            id = 0,
            tick = 0, // no sowing period for Potato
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

    // Test to check if it only returns the sowing plan not other tasks
    @Test
    fun `FarmHandler returns sowing task for  if sowing plans exist`() {
        Simulation(data, 10, 7)
        val potatoTick = PlantType.POTATO.periods.sowing
        val validPotatoTick = potatoTick.first()
        val tile1 = createTestTile(
            id = 23,
            category = TileCategory.FIELD,
            coordinates = Coordinates(0, 2),
            soilMoisture = 0,
            plant = null,
            possiblePlants = setOf(PlantType.POTATO),
            farmId = 1,
            fallowUntil = -1
        )
        val sowingPlan = SowingPlan(
            id = 0,
            tick = validPotatoTick,
            plant = PlantType.POTATO,
            fields = mutableListOf(tile1)
        )
        val sowingPlansMap: MutableMap<Int, MutableList<SowingPlan>> =
            mutableMapOf(validPotatoTick to mutableListOf(sowingPlan))

        val fakeFarm = Farm(
            id = 1,
            name = "fakeFarm",
            machines = mutableListOf(),
            sowingPlans = sowingPlansMap,
            tiles = mutableListOf(tile1),
            harvestStorage = mutableMapOf()
        )
        val farms = mutableMapOf(1 to fakeFarm)
        farmHandler = FarmHandler(farms, machineHandler)
        farmHandler.performFarmActions(validPotatoTick)
        val taskListCaptor = argumentCaptor<MutableList<Task>>()
        verify(machineHandler).tickActions(eq(fakeFarm), taskListCaptor.capture(), eq(validPotatoTick))
        val tasks = taskListCaptor.firstValue
        assertEquals(1, tasks.size, "should be 2 tasks.")
        val containsPotatoTask = tasks.any() { it.plantType == PlantType.POTATO }
        assertTrue(containsPotatoTask, "Should Contain Potato")
    }
}
