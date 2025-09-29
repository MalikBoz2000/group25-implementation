package general

import de.unisaarland.cs.se.selab.enums.ActionType
import de.unisaarland.cs.se.selab.enums.PlantType
import de.unisaarland.cs.se.selab.enums.Shape
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.farm.Farm
import de.unisaarland.cs.se.selab.farm.SowingPlan
import de.unisaarland.cs.se.selab.farm.action.Task
import de.unisaarland.cs.se.selab.handlers.FarmHandler
import de.unisaarland.cs.se.selab.handlers.MachineHandler
import de.unisaarland.cs.se.selab.tile.FieldPlant
import de.unisaarland.cs.se.selab.tile.PlantationPlant
import de.unisaarland.cs.se.selab.tile.Tile
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.mockito.Mockito.mock
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever
import kotlin.test.Test

class FarmHandlerTest {

    private lateinit var farm: Farm
    private lateinit var handler: FarmHandler

    // we’ll use this to capture tasks from tickActions
    private val recordedTasks = mutableListOf<Task>()
    private val machineHandler: MachineHandler = mock()

    @BeforeEach
    fun setup() {
        farm = Farm(id = 1, name = "TestFarm")
        recordedTasks.clear()

        // capture tickActions calls
        whenever(machineHandler.tickActions(any(), any(), any())).thenAnswer { invocation ->
            val tasks = invocation.getArgument<MutableList<Task>>(1)
            recordedTasks.addAll(tasks)
            null
        }

        handler = FarmHandler(mutableMapOf(farm.id to farm), machineHandler)
    }

    // ------------ Helpers ------------
    private fun makeFieldTile(id: Int, plant: FieldPlant? = null): Tile =
        Tile(
            id = id,
            coordinates = mock(), // coordinates don’t matter in these tests
            category = TileCategory.FIELD,
            soilMoisture = 200,
            maxSoilMoisture = 500,
            shape = Shape.OCTAGONAL,
            plant = plant,
            possiblePlants = setOf(PlantType.WHEAT)
        )

    private fun makePlantationTile(id: Int, plant: PlantationPlant): Tile =
        Tile(
            id = id,
            coordinates = mock(),
            category = TileCategory.PLANTATION,
            soilMoisture = 200,
            maxSoilMoisture = 500,
            shape = Shape.OCTAGONAL,
            plant = plant
        )

    // ------------ Tests ------------
//
//    @Test
//    fun `sowing plan creates sowing task`() {
//        val tile = makeFieldTile(1)
//        farm.tiles += tile
//        farm.sowingPlans[0] = mutableListOf(
//            SowingPlan(10, 0, PlantType.WHEAT, mutableListOf(tile))
//        )
//
//        handler.performFarmActions(0)
//
//        assertTrue(recordedTasks.any { it.actionType == ActionType.SOWING })
//    }

//    @Test
//    fun `field ready for harvest adds harvesting task`() {
//        val fieldPlant = FieldPlant(PlantType.WHEAT, currentHarvestEstimate = 100, dead = false, lastSowed = 0)
//        val tile = makeFieldTile(2, fieldPlant)
//        farm.tiles += tile
//
//        // inside WHEAT harvest period
//        handler.performFarmActions(5)
//
//        assertTrue(recordedTasks.any { it.actionType == ActionType.HARVESTING })
//    }

//    @Test
//    fun `plantation adds cutting and irrigating tasks`() {
//        val plantationPlant = PlantationPlant(PlantType.APPLE, 500, dead = false, lastCut = -1)
//        val tile = makePlantationTile(3, plantationPlant).apply { soilMoisture = 0 }
//        farm.tiles += tile
//
//        // valid cutting period
//        handler.performFarmActions(5)
//
//        assertTrue(recordedTasks.any { it.actionType == ActionType.CUTTING })
//        assertTrue(recordedTasks.any { it.actionType == ActionType.IRRIGATING })
//    }

//    @Test
//    fun `field needing weeding adds weeding task`() {
//        val fieldPlant = FieldPlant(PlantType.POTATO, 100, dead = false, lastSowed = 0)
//        val tile = makeFieldTile(4, fieldPlant)
//        farm.tiles += tile
//
//        // inside POTATO weeding period
//        handler.performFarmActions(3)
//
//        assertTrue(recordedTasks.any { it.actionType == ActionType.WEEDING })
//    }

    @Test
    fun `disabled plantation produces no tasks`() {
        val plantationPlant = PlantationPlant(PlantType.APPLE, 500, dead = false, disabled = true)
        val tile = makePlantationTile(5, plantationPlant)
        farm.tiles += tile

        handler.performFarmActions(5)

        assertTrue(recordedTasks.isEmpty())
    }

    @Test
    fun `sowing skipped when tile already has a plant`() {
        val tile = makeFieldTile(6, FieldPlant(PlantType.WHEAT, 100, dead = false))
        farm.tiles += tile
        farm.sowingPlans[0] = mutableListOf(
            SowingPlan(99, 0, PlantType.WHEAT, mutableListOf(tile))
        )

        handler.performFarmActions(0)

        assertFalse(recordedTasks.any { it.actionType == ActionType.SOWING })
    }

    @Test
    fun `sowing skipped when too late`() {
        val tile = makeFieldTile(7)
        farm.tiles += tile
        farm.sowingPlans[0] = mutableListOf(
            SowingPlan(55, 0, PlantType.WHEAT, mutableListOf(tile))
        )

        handler.performFarmActions(0)

        assertFalse(recordedTasks.any { it.actionType == ActionType.SOWING })
    }
}
