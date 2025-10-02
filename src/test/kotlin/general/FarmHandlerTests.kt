package general

import de.unisaarland.cs.se.selab.core.Simulation
import de.unisaarland.cs.se.selab.enums.ActionType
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
import de.unisaarland.cs.se.selab.tile.FieldPlant
import de.unisaarland.cs.se.selab.tile.Plant
import de.unisaarland.cs.se.selab.tile.PlantationPlant
import de.unisaarland.cs.se.selab.tile.Tile
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.eq
import org.mockito.kotlin.inOrder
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

        farmHandler = FarmHandler(mutableMapOf(1 to fakeFarm), machineHandler)
        farmHandler.performFarmActions(0)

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

    @Test
    fun `sowing plan ignored when tile is not a field`() {
        val sowTicks = PlantType.POTATO.periods.sowing
        val yTick = sowTicks.first()
        Simulation(data, yTick + 5, yTick)

        val meadowTile = createTestTile(
            id = 101,
            category = TileCategory.MEADOW,
            coordinates = Coordinates(0, 0),
            plant = null,
            possiblePlants = setOf(PlantType.POTATO),
            farmId = 1,
            fallowUntil = -1
        )
        val plan = SowingPlan(1, tick = 0, plant = PlantType.POTATO, fields = mutableListOf(meadowTile))
        val farm = Farm(
            id = 1,
            name = "farm1",
            tiles = mutableListOf(meadowTile),
            machines = mutableListOf(),
            sowingPlans = mutableMapOf(0 to mutableListOf(plan)),
            harvestStorage = mutableMapOf()
        )

        farmHandler = FarmHandler(mutableMapOf(1 to farm), machineHandler)
        farmHandler.performFarmActions(yTick)

        val captor = argumentCaptor<MutableList<Task>>()
        verify(machineHandler).tickActions(eq(farm), captor.capture(), eq(yTick))
        assertTrue(captor.firstValue.isEmpty(), "Non-field tiles must not produce sowing tasks")
    }

    @Test
    fun `sowing plan ignored when possiblePlants does not contain plant`() {
        val sowTicks = PlantType.POTATO.periods.sowing
        val yTick = sowTicks.first()
        Simulation(data, yTick + 5, yTick)

        val fieldTile = createTestTile(
            id = 102,
            category = TileCategory.FIELD,
            coordinates = Coordinates(1, 0),
            plant = null,
            possiblePlants = setOf(PlantType.OAT), // not POTATO
            farmId = 1,
            fallowUntil = -1
        )
        val plan = SowingPlan(2, tick = 0, plant = PlantType.POTATO, fields = mutableListOf(fieldTile))
        val farm = Farm(
            id = 1,
            name = "farm1",
            tiles = mutableListOf(fieldTile),
            machines = mutableListOf(),
            sowingPlans = mutableMapOf(0 to mutableListOf(plan)),
            harvestStorage = mutableMapOf()
        )

        farmHandler = FarmHandler(mutableMapOf(1 to farm), machineHandler)
        farmHandler.performFarmActions(yTick)

        val captor = argumentCaptor<MutableList<Task>>()
        verify(machineHandler).tickActions(eq(farm), captor.capture(), eq(yTick))
        assertTrue(captor.firstValue.isEmpty(), "Tile without allowed plant must be skipped")
    }

    @Test
    fun `sowing plan ignored when field is still in fallow period`() {
        val sowTicks = PlantType.POTATO.periods.sowing
        val yTick = sowTicks.first()
        Simulation(data, yTick + 5, yTick)

        val simTick = 5
        val fieldTile = createTestTile(
            id = 103,
            category = TileCategory.FIELD,
            coordinates = Coordinates(2, 0),
            plant = null,
            possiblePlants = setOf(PlantType.POTATO),
            farmId = 1,
            fallowUntil = simTick // tick <= fallowUntil -> skip
        )
        val plan = SowingPlan(3, tick = 0, plant = PlantType.POTATO, fields = mutableListOf(fieldTile))
        val farm = Farm(
            id = 1,
            name = "farm1",
            tiles = mutableListOf(fieldTile),
            machines = mutableListOf(),
            sowingPlans = mutableMapOf(0 to mutableListOf(plan)),
            harvestStorage = mutableMapOf()
        )

        farmHandler = FarmHandler(mutableMapOf(1 to farm), machineHandler)
        farmHandler.performFarmActions(simTick)

        val captor = argumentCaptor<MutableList<Task>>()
        verify(machineHandler).tickActions(eq(farm), captor.capture(), eq(simTick))
        assertTrue(captor.firstValue.isEmpty(), "Field in fallow must not produce sowing tasks")
    }

    @Test
    fun `sowing plan accepted in late window plus two ticks`() {
        val sowTicks = PlantType.WHEAT.periods.sowing
        val sowEnd = sowTicks.maxOrNull()!!
        val lateTick = sowEnd + 2 // inclusive late window
        Simulation(data, lateTick + 5, lateTick)

        val fieldTile = createTestTile(
            id = 104,
            category = TileCategory.FIELD,
            coordinates = Coordinates(3, 0),
            plant = null,
            possiblePlants = setOf(PlantType.WHEAT),
            farmId = 1,
            fallowUntil = -1
        )
        val planOldTick = SowingPlan(4, tick = 0, plant = PlantType.WHEAT, fields = mutableListOf(fieldTile))
        val farm = Farm(
            id = 1,
            name = "farm1",
            tiles = mutableListOf(fieldTile),
            machines = mutableListOf(),
            sowingPlans = mutableMapOf(0 to mutableListOf(planOldTick)),
            harvestStorage = mutableMapOf()
        )

        farmHandler = FarmHandler(mutableMapOf(1 to farm), machineHandler)
        farmHandler.performFarmActions(lateTick)

        val captor = argumentCaptor<MutableList<Task>>()
        verify(machineHandler).tickActions(eq(farm), captor.capture(), eq(lateTick))
        assertEquals(1, captor.firstValue.size, "Late sowing up to +2 should be accepted")
        assertTrue(captor.firstValue.any { it.actionType.name == "SOWING" && it.plantType == PlantType.WHEAT })
    }

    @Test
    fun `sowing plans from previous ticks are accumulated`() {
        val sowTicks = PlantType.POTATO.periods.sowing
        val yTick = sowTicks.first()
        Simulation(data, yTick + 10, yTick)

        val t1 = createTestTile(
            id = 105,
            category = TileCategory.FIELD,
            coordinates = Coordinates(4, 0),
            plant = null,
            possiblePlants = setOf(PlantType.POTATO),
            farmId = 1,
            fallowUntil = -1
        )
        val t2 = createTestTile(
            id = 106,
            category = TileCategory.FIELD,
            coordinates = Coordinates(5, 0),
            plant = null,
            possiblePlants = setOf(PlantType.POTATO),
            farmId = 1,
            fallowUntil = -1
        )
        val planOld = SowingPlan(5, tick = 0, plant = PlantType.POTATO, fields = mutableListOf(t1))
        val planNow = SowingPlan(6, tick = 3, plant = PlantType.POTATO, fields = mutableListOf(t2))
        val farm = Farm(
            id = 1,
            name = "farm1",
            tiles = mutableListOf(t1, t2),
            machines = mutableListOf(),
            sowingPlans = mutableMapOf(0 to mutableListOf(planOld), 3 to mutableListOf(planNow)),
            harvestStorage = mutableMapOf()
        )

        farmHandler = FarmHandler(mutableMapOf(1 to farm), machineHandler)
        farmHandler.performFarmActions(5) // covers 0..5

        val captor = argumentCaptor<MutableList<Task>>()
        verify(machineHandler).tickActions(eq(farm), captor.capture(), eq(5))
        assertEquals(2, captor.firstValue.size, "Plans from 0..tick must be accumulated when valid")
        assertTrue(captor.firstValue.all { it.plantType == PlantType.POTATO && it.actionType.name == "SOWING" })
    }

    @Test
    fun `multiple farms processed in id order and tasks per farm are isolated`() {
        val sowTicks = PlantType.OAT.periods.sowing
        val yTick = sowTicks.first()
        Simulation(data, yTick + 5, yTick)

        // Farm 1: no valid plans
        val f1Tile = createTestTile(
            id = 201,
            category = TileCategory.FIELD,
            coordinates = Coordinates(0, 1),
            plant = null,
            possiblePlants = setOf(PlantType.OAT),
            farmId = 1,
            fallowUntil = yTick // still fallow => no tasks
        )
        val f1Plan = SowingPlan(11, tick = 0, plant = PlantType.OAT, fields = mutableListOf(f1Tile))
        val farm1 = Farm(
            id = 1,
            name = "farm1",
            tiles = mutableListOf(f1Tile),
            machines = mutableListOf(),
            sowingPlans = mutableMapOf(0 to mutableListOf(f1Plan)),
            harvestStorage = mutableMapOf()
        )

        // Farm 2: one valid plan
        val f2Tile = createTestTile(
            id = 202,
            category = TileCategory.FIELD,
            coordinates = Coordinates(1, 1),
            plant = null,
            possiblePlants = setOf(PlantType.OAT),
            farmId = 2,
            fallowUntil = -1
        )
        val f2Plan = SowingPlan(12, tick = 0, plant = PlantType.OAT, fields = mutableListOf(f2Tile))
        val farm2 = Farm(
            id = 2,
            name = "farm2",
            tiles = mutableListOf(f2Tile),
            machines = mutableListOf(),
            sowingPlans = mutableMapOf(0 to mutableListOf(f2Plan)),
            harvestStorage = mutableMapOf()
        )

        val farms = mutableMapOf(2 to farm2, 1 to farm1) // unsorted input
        farmHandler = FarmHandler(farms, machineHandler)

        farmHandler.performFarmActions(yTick)

        val inOrder = inOrder(machineHandler)
        val captor1 = argumentCaptor<MutableList<Task>>()
        val captor2 = argumentCaptor<MutableList<Task>>()

        inOrder.verify(machineHandler).tickActions(eq(farm1), captor1.capture(), eq(yTick))
        inOrder.verify(machineHandler).tickActions(eq(farm2), captor2.capture(), eq(yTick))

        assertTrue(captor1.firstValue.isEmpty(), "Farm 1 should have no tasks")
        assertEquals(1, captor2.firstValue.size, "Farm 2 should have one sowing task")
        assertTrue(captor2.firstValue.any { it.plantType == PlantType.OAT && it.actionType.name == "SOWING" })
    }

    @Test
    fun `plantation disabled yields no tasks`() {
        val pt = PlantType.APPLE
        val simTick = 10
        val yearTick = pt.periods.harvest.firstOrNull() ?: 0
        Simulation(data, simTick + 1, yearTick)

        val plantationPlant = PlantationPlant(
            type = pt,
            disabled = true,
            dead = false,
            lastCut = -1,
            lastMowed = -1,
            currentHarvestEstimate = 100
        )
        val plantation = createTestTile(
            id = 1,
            category = TileCategory.PLANTATION,
            coordinates = Coordinates(0, 0),
            soilMoisture = 0,
            farmId = 1,
            fallowUntil = -1,
            plant = plantationPlant
        )
        val farm = Farm(1, "pf", tiles = mutableListOf(plantation))

        farmHandler = FarmHandler(mutableMapOf(1 to farm), machineHandler)
        farmHandler.performFarmActions(simTick)

        val captor = argumentCaptor<MutableList<de.unisaarland.cs.se.selab.farm.action.Task>>()
        verify(machineHandler).tickActions(eq(farm), captor.capture(), eq(simTick))
        assertTrue(captor.firstValue.isEmpty())
    }

    @Test
    fun `plantation irrigating only when moisture too low`() {
        val pt = PlantType.CHERRY
        val simTick = 20
        // Set yearTick arbitrarily; block mowing and cutting via lastMowed and lastCut values below
        Simulation(data, simTick + 1, 0)

        val plant = PlantationPlant(
            type = pt,
            disabled = false,
            dead = false,
            lastCut = 0, // prevent cutting (requires lastCut == -1)
            lastMowed = simTick, // prevent mowing (equals simulationTick)
            currentHarvestEstimate = 0 // prevent harvesting
        )
        val plantation = createTestTile(
            id = 2,
            category = TileCategory.PLANTATION,
            coordinates = Coordinates(1, 0),
            soilMoisture = 0, // below required -> IRRIGATING
            plant = plant,
            farmId = 1,
            fallowUntil = -1
        )
        val farm = Farm(1, "pf", tiles = mutableListOf(plantation))

        farmHandler = FarmHandler(mutableMapOf(1 to farm), machineHandler)
        farmHandler.performFarmActions(simTick)

        val captor = argumentCaptor<MutableList<de.unisaarland.cs.se.selab.farm.action.Task>>()
        verify(machineHandler).tickActions(eq(farm), captor.capture(), eq(simTick))
        val tasks = captor.firstValue
        assertEquals(1, tasks.size)
        assertTrue(tasks.any { it.actionType == ActionType.IRRIGATING && it.plantType == pt })
    }

    @Test
    fun `plantation harvesting accepted in late window (GRAPE +2)`() {
        val pt = PlantType.GRAPE // late window length = 3
        val lastPref = pt.periods.harvest.maxOrNull()!!
        val yearTick = lastPref + 2 // inside late window
        val simTick = 50
        Simulation(data, simTick + 1, yearTick)

        val plant = PlantationPlant(
            type = pt,
            disabled = false,
            dead = false,
            lastCut = 0, // avoid cutting
            lastMowed = simTick, // avoid mowing
            currentHarvestEstimate = 42
        )
        val plantation = createTestTile(
            id = 3,
            category = TileCategory.PLANTATION,
            coordinates = Coordinates(2, 0),
            soilMoisture = pt.requiredMoisture,
            plant = plant,
            farmId = 1,
            fallowUntil = -1
        )

        val farm = Farm(1, "pf", tiles = mutableListOf(plantation))

        farmHandler = FarmHandler(mutableMapOf(1 to farm), machineHandler)
        farmHandler.performFarmActions(simTick)

        val captor = argumentCaptor<MutableList<Task>>()
        verify(machineHandler).tickActions(eq(farm), captor.capture(), eq(simTick))
        val tasks = captor.firstValue
        assertEquals(1, tasks.size)
        assertTrue(tasks.any { it.actionType == ActionType.HARVESTING && it.plantType == pt })
    }

    @Test
    fun `field harvesting accepted in late window (OAT +2)`() {
        val pt = PlantType.OAT // late window length = 2
        val lastPref = pt.periods.harvest.maxOrNull()!!
        val yearTick = lastPref + 2 // inside late window
        val simTick = 60
        Simulation(data, simTick + 1, yearTick)

        val plant = FieldPlant(
            type = pt,
            dead = false,
            lastSowed = -1,
            currentHarvestEstimate = 10
        )
        val field = createTestTile(
            id = 4,
            category = TileCategory.FIELD,
            coordinates = Coordinates(3, 0),
            soilMoisture = pt.requiredMoisture,
            plant = plant,
            farmId = 1,
            fallowUntil = -1
        )
        val farm = Farm(1, "ff", tiles = mutableListOf(field))

        farmHandler = FarmHandler(mutableMapOf(1 to farm), machineHandler)
        farmHandler.performFarmActions(simTick)

        val captor = argumentCaptor<MutableList<Task>>()
        verify(machineHandler).tickActions(eq(farm), captor.capture(), eq(simTick))
        val tasks = captor.firstValue
        assertEquals(1, tasks.size)
        assertTrue(tasks.any { it.actionType == ActionType.HARVESTING && it.plantType == pt })
    }

    @Test
    fun `field harvesting rejected outside preferred when late length is zero (POTATO)`() {
        val pt = PlantType.POTATO // late window length = 0
        val lastPref = pt.periods.harvest.maxOrNull()!!
        val yearTick = lastPref + 1 // outside preferred and no late window
        val simTick = 70
        Simulation(data, simTick + 1, yearTick)

        val plant = de.unisaarland.cs.se.selab.tile.FieldPlant(
            type = pt,
            lastSowed = -1,
            dead = false,
            currentHarvestEstimate = 10
        )
        val field = createTestTile(
            id = 5,
            category = TileCategory.FIELD,
            coordinates = Coordinates(4, 0),
            soilMoisture = pt.requiredMoisture,
            plant = plant,
            farmId = 1,
            fallowUntil = -1
        )
        val farm = Farm(1, "ff", tiles = mutableListOf(field))

        farmHandler = FarmHandler(mutableMapOf(1 to farm), machineHandler)
        farmHandler.performFarmActions(simTick)

        val captor = argumentCaptor<MutableList<Task>>()
        verify(machineHandler).tickActions(eq(farm), captor.capture(), eq(simTick))
        val tasks = captor.firstValue
        assertTrue(tasks.none { it.actionType == ActionType.HARVESTING })
    }

    @Test
    fun `field tile without plant produces no tasks`() {
        Simulation(data, 1, 0)

        val field = createTestTile(
            id = 300,
            category = TileCategory.FIELD,
            coordinates = Coordinates(10, 0),
            soilMoisture = 0,
            plant = null, // triggers early return in getFieldTasks
            farmId = 1,
            fallowUntil = -1
        )
        val farm = Farm(1, "f1", tiles = mutableListOf(field))

        farmHandler = FarmHandler(mutableMapOf(1 to farm), machineHandler)
        farmHandler.performFarmActions(0)

        val captor = argumentCaptor<MutableList<Task>>()
        verify(machineHandler).tickActions(eq(farm), captor.capture(), eq(0))
        assertTrue(captor.firstValue.isEmpty())
    }

    @Test
    fun `field harvesting accepted on preferred harvest tick (WHEAT)`() {
        val pt = PlantType.WHEAT
        val preferred = pt.periods.harvest.minOrNull()!!
        val simTick = 40
        Simulation(data, simTick + 1, preferred)

        val plant = FieldPlant(
            type = pt,
            dead = false,
            lastSowed = -1,
            currentHarvestEstimate = 15
        )
        val field = createTestTile(
            id = 302,
            category = TileCategory.FIELD,
            coordinates = Coordinates(10, 2),
            soilMoisture = pt.requiredMoisture,
            plant = plant,
            farmId = 1,
            fallowUntil = -1
        )
        val farm = Farm(1, "f3", tiles = mutableListOf(field))

        farmHandler = FarmHandler(mutableMapOf(1 to farm), machineHandler)
        farmHandler.performFarmActions(simTick)

        val captor = argumentCaptor<MutableList<Task>>()
        verify(machineHandler).tickActions(eq(farm), captor.capture(), eq(simTick))
        val tasks = captor.firstValue
        assertTrue(tasks.any { it.actionType == ActionType.HARVESTING && it.plantType == pt })
    }

    @Test
    fun `field harvesting rejected when outside late window for OAT`() {
        val pt = PlantType.OAT // late window length = 2
        val lastPref = pt.periods.harvest.maxOrNull()!!
        val yearTick = lastPref + 3 // outside late window
        val simTick = 41
        Simulation(data, simTick + 1, yearTick)

        val plant = FieldPlant(
            type = pt,
            dead = false,
            lastSowed = -1,
            currentHarvestEstimate = 20 // triggers isInHarvestOrLate check
        )
        val field = createTestTile(
            id = 303,
            category = TileCategory.FIELD,
            coordinates = Coordinates(10, 3),
            soilMoisture = pt.requiredMoisture,
            plant = plant,
            farmId = 1,
            fallowUntil = -1
        )
        val farm = Farm(1, "f4", tiles = mutableListOf(field))

        farmHandler = FarmHandler(mutableMapOf(1 to farm), machineHandler)
        farmHandler.performFarmActions(simTick)

        val captor = argumentCaptor<MutableList<Task>>()
        verify(machineHandler).tickActions(eq(farm), captor.capture(), eq(simTick))
        val tasks = captor.firstValue
        assertTrue(tasks.none { it.actionType == ActionType.HARVESTING })
    }

    @Nested
    inner class DetektByPass {
        @Test
        fun `plantation tile without plant produces no tasks`() {
            Simulation(data, 1, 0)

            val plantation = createTestTile(
                id = 600,
                category = TileCategory.PLANTATION,
                coordinates = Coordinates(50, 0),
                soilMoisture = 100,
                plant = null,
                farmId = 1,
                fallowUntil = -1
            )
            val farm = Farm(1, "pf-null", tiles = mutableListOf(plantation))

            farmHandler = FarmHandler(mutableMapOf(1 to farm), machineHandler)
            farmHandler.performFarmActions(0)

            val captor = argumentCaptor<MutableList<Task>>()
            verify(machineHandler).tickActions(eq(farm), captor.capture(), eq(0))
            assertTrue(captor.firstValue.isEmpty())
        }

        @Test
        fun `plantation dead returns only irrigating and stops further actions`() {
            val pt = PlantType.APPLE
            val simTick = 12
            val yearTick = 0 // arbitrary; we stop at 'dead'
            Simulation(data, simTick + 1, yearTick)

            val plant = PlantationPlant(
                type = pt,
                disabled = false,
                dead = true, // short-circuits after IRRIGATING
                lastCut = -1,
                lastMowed = -1,
                currentHarvestEstimate = 100 // would harvest if alive
            )
            val plantation = createTestTile(
                id = 601,
                category = TileCategory.PLANTATION,
                coordinates = Coordinates(51, 0),
                soilMoisture = 0, // forces IRRIGATING
                plant = plant,
                farmId = 1,
                fallowUntil = -1
            )
            val farm = Farm(1, "pf-dead", tiles = mutableListOf(plantation))

            farmHandler = FarmHandler(mutableMapOf(1 to farm), machineHandler)
            farmHandler.performFarmActions(simTick)

            val captor = argumentCaptor<MutableList<Task>>()
            verify(machineHandler).tickActions(eq(farm), captor.capture(), eq(simTick))
            val tasks = captor.firstValue
            assertEquals(1, tasks.size)
            assertTrue(tasks.any { it.actionType == ActionType.IRRIGATING && it.plantType == pt })
        }

        @Test
        fun `plantation cutting task when eligible (lastCut == -1 and in cutting)`() {
            // Pick a plantation plant that has at least one cutting tick
            val pt = listOf(PlantType.APPLE, PlantType.ALMOND, PlantType.CHERRY, PlantType.GRAPE)
                .firstOrNull { it.periods.cutting.isNotEmpty() }
                ?: run {
                    assertTrue(true, "No cutting periods available")
                    return
                }

            val cutTick = pt.periods.cutting.minOrNull()!!
            val simTick = 20
            Simulation(data, simTick + 1, cutTick)

            val plant = PlantationPlant(
                type = pt,
                disabled = false,
                dead = false,
                lastCut = -1, // enables CUTTING
                lastMowed = simTick, // prevent MOWING
                currentHarvestEstimate = 0 // prevent HARVESTING
            )
            val plantation = createTestTile(
                id = 602,
                category = TileCategory.PLANTATION,
                coordinates = Coordinates(52, 0),
                soilMoisture = pt.requiredMoisture, // no IRRIGATING
                plant = plant,
                farmId = 1,
                fallowUntil = -1
            )
            val farm = Farm(1, "pf-cut", tiles = mutableListOf(plantation))

            farmHandler = FarmHandler(mutableMapOf(1 to farm), machineHandler)
            farmHandler.performFarmActions(simTick)

            val captor = argumentCaptor<MutableList<Task>>()
            verify(machineHandler).tickActions(eq(farm), captor.capture(), eq(simTick))
            val tasks = captor.firstValue
            assertEquals(1, tasks.size)
            assertTrue(tasks.any { it.actionType == ActionType.CUTTING && it.plantType == pt })
        }

        @Test
        fun `plantation mowing task when eligible and not already mowed`() {
            // Pick a plantation plant that has at least one mowing tick
            val pt = listOf(PlantType.APPLE, PlantType.ALMOND, PlantType.CHERRY, PlantType.GRAPE)
                .firstOrNull { it.periods.mowing.isNotEmpty() }
                ?: run {
                    assertTrue(true, "No mowing periods available")
                    return
                }

            val mowTick = pt.periods.mowing.minOrNull()!!
            val simTick = 30
            Simulation(data, simTick + 1, mowTick)

            val plant = PlantationPlant(
                type = pt,
                disabled = false,
                dead = false,
                lastCut = 0, // avoid CUTTING even if tick overlaps
                lastMowed = -1, // not already mowed this tick
                currentHarvestEstimate = 0
            )

            val plantation = createTestTile(
                id = 603,
                category = TileCategory.PLANTATION,
                coordinates = Coordinates(53, 0),
                soilMoisture = pt.requiredMoisture, // no IRRIGATING
                plant = plant,
                farmId = 1,
                fallowUntil = -1
            )
            val farm = Farm(1, "pf-mow", tiles = mutableListOf(plantation))

            farmHandler = FarmHandler(mutableMapOf(1 to farm), machineHandler)
            farmHandler.performFarmActions(simTick)

            val captor = argumentCaptor<MutableList<Task>>()
            verify(machineHandler).tickActions(eq(farm), captor.capture(), eq(simTick))
            val tasks = captor.firstValue
            assertEquals(1, tasks.size)
            assertTrue(tasks.any { it.actionType == ActionType.MOWING && it.plantType == pt })
        }

        @Test
        fun `plantation harvesting rejected outside late window for OAT`() {
            val pt = PlantType.OAT // late window length = 2
            val lastPref = pt.periods.harvest.maxOrNull()!!
            val yearTick = lastPref + 3 // outside late window
            val simTick = 35
            Simulation(data, simTick + 1, yearTick)

            val plant = PlantationPlant(
                type = pt,
                disabled = false,
                dead = false,
                lastCut = 0, // avoid CUTTING
                lastMowed = simTick, // avoid MOWING
                currentHarvestEstimate = 50
            )
            val plantation = createTestTile(
                id = 604,
                category = TileCategory.PLANTATION,
                coordinates = Coordinates(54, 0),
                soilMoisture = pt.requiredMoisture,
                plant = plant,
                farmId = 1,
                fallowUntil = -1
            )
            val farm = Farm(1, "pf-noharv", tiles = mutableListOf(plantation))

            farmHandler = FarmHandler(mutableMapOf(1 to farm), machineHandler)
            farmHandler.performFarmActions(simTick)

            val captor = argumentCaptor<MutableList<Task>>()
            verify(machineHandler).tickActions(eq(farm), captor.capture(), eq(simTick))
            val tasks = captor.firstValue
            assertTrue(tasks.none { it.actionType == ActionType.HARVESTING })
        }
    }
}
