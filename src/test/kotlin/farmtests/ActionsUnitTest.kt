package farmtests

import de.unisaarland.cs.se.selab.enums.ActionType
import de.unisaarland.cs.se.selab.enums.Direction
import de.unisaarland.cs.se.selab.enums.PlantType
import de.unisaarland.cs.se.selab.enums.Shape
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.environment.incident.Incident
import de.unisaarland.cs.se.selab.farm.Machine
import de.unisaarland.cs.se.selab.farm.action.Cutting
import de.unisaarland.cs.se.selab.farm.action.Harvesting
import de.unisaarland.cs.se.selab.farm.action.Irrigating
import de.unisaarland.cs.se.selab.farm.action.Mowing
import de.unisaarland.cs.se.selab.farm.action.Sowing
import de.unisaarland.cs.se.selab.farm.action.Task
import de.unisaarland.cs.se.selab.farm.action.Weeding
import de.unisaarland.cs.se.selab.tile.Coordinates
import de.unisaarland.cs.se.selab.tile.FieldPlant
import de.unisaarland.cs.se.selab.tile.Plant
import de.unisaarland.cs.se.selab.tile.PlantationPlant
import de.unisaarland.cs.se.selab.tile.Tile
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.assertThrows
import org.mockito.Mockito.mock
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class ActionsUnitTest {
    /**
     * Test helpers
     */
    private fun coords(x: Int = 0, y: Int = 0) = Coordinates(x, y)

    private fun makeTile(
        category: TileCategory,
        plant: Plant? = null,
        soilMoisture: Int = 10,
        maxSoilMoisture: Int = 100,
        sunlight: Int = 0,
        possiblePlants: Set<PlantType> = emptySet(),
        airflowDirection: Direction? = null,
        shape: Shape = Shape.SQUARE,
    ): Tile {
        return Tile(
            id = 1,
            coordinates = coords(),
            category = category,
            soilMoisture = soilMoisture,
            maxSoilMoisture = maxSoilMoisture,
            sunlight = sunlight,
            farmId = 42,
            missedActions = mutableListOf<ActionType>(),
            incidentsApplied = mutableListOf<Incident>(),
            airflowDirection = airflowDirection,
            plant = plant,
            possiblePlants = possiblePlants,
            shed = false,
            shape = shape,
            neighbors = mutableMapOf(),
        )
    }

    // Irrigation
    @Test
    fun `increases soilMoisture to max`() {
        val tile = makeTile(category = TileCategory.FIELD, soilMoisture = 50, maxSoilMoisture = 80)
        val tick = 0

        Irrigating(tile).execute()
        assertEquals(tile.maxSoilMoisture, tile.soilMoisture)
    }

    @Test
    fun `Irrigation on disabled tile`() {
        val tile = makeTile(category = TileCategory.PLANTATION, soilMoisture = 50, maxSoilMoisture = 80)
        val plant = PlantationPlant(type = PlantType.APPLE, currentHarvestEstimate = 1000, dead = true, disabled = true)
        val tick = 1

        Irrigating(tile).execute()

        assertEquals(50, tile.soilMoisture)
    }

    // Cutting
    @Test
    fun `sets lastCut to tick on plantation plants`() {
        val plant = PlantationPlant(type = PlantType.APPLE, currentHarvestEstimate = 1000, lastCut = -1, dead = false)
        val tile = makeTile(category = TileCategory.PLANTATION, plant = plant)
        val tick = 7

        Cutting(tile, tick).execute()

        assertEquals(tick, plant.lastCut)
    }

    @Test
    fun `Cutting a field plant`() {
        val plant = FieldPlant(type = PlantType.OAT, currentHarvestEstimate = 100, dead = false)
        val tile = makeTile(category = TileCategory.FIELD, plant = plant)
        val tick = 7
        val ex = assertThrows<IllegalArgumentException> {
            Cutting(tile, tick).execute()
        }
        assertEquals("Cutting requires PlantationPlant", ex.message)
    }

    // Weeding
    @Test
    fun `execute sets lastWeed to tick on field plants`() {
        val plant = FieldPlant(type = PlantType.WHEAT, currentHarvestEstimate = 500, lastWeed = -1, dead = false)
        val tile = makeTile(category = TileCategory.FIELD, plant = plant)
        val tick = 10

        Weeding(tile, tick).execute()

        assertEquals(tick, plant.lastWeed)
    }

    @Test
    fun `weeding on plantation plant`() {
        val plant = PlantationPlant(type = PlantType.APPLE, currentHarvestEstimate = 500, dead = false)
        val tile = makeTile(category = TileCategory.PLANTATION, plant = plant)
        val tick = 10

        val ex = assertThrows<IllegalArgumentException> {
            Weeding(tile, tick).execute()
        }
        assertEquals("Weeding requires FieldPlant", ex.message)
    }

    // Mowing
    @Test
    fun `set lastMowed to tick on plantation plants`() {
        val plant = PlantationPlant(type = PlantType.GRAPE, currentHarvestEstimate = 800, lastMowed = -1, dead = false)
        val tile = makeTile(category = TileCategory.PLANTATION, plant = plant)
        val tick = 5

        Mowing(tile, tick).execute()

        assertEquals(tick, plant.lastMowed)
    }

    @Test
    fun `mowing on field plant not possible`() {
        val plant = FieldPlant(type = PlantType.WHEAT, currentHarvestEstimate = 500, dead = false)
        val tile = makeTile(category = TileCategory.FIELD, plant = plant)
        val tick = 7

        val ex = assertThrows<IllegalArgumentException> {
            Mowing(tile, tick).execute()
        }
        assertEquals("Mowing requires PlantationPlant", ex.message)
    }

    // Sowing
    @Test
    fun `sow a FieldPlant if tile has no plant`() {
        val tile = makeTile(category = TileCategory.FIELD, plant = null)
        val tick = 5

        // If your Sowing creates and assigns a FieldPlant, this test verifies it.
        // If not, delete/adjust this test to match your behavior.
        Sowing(tile, PlantType.OAT, tick).execute()

        val assigned = tile.plant as? FieldPlant
        assertNotNull(assigned, "Expected Sowing to attach a FieldPlant to the tile")
        assertEquals(tick, assigned.lastSowed)
    } // sows a plant if tile HAS a plant too. SHOULD NOT HAPPEN

    @Test
    fun `only sow during sowingPeriod for Field Plants`() {
        val tick = 7
        val types = listOf(
            PlantType.POTATO,
            PlantType.WHEAT,
            PlantType.OAT,
            PlantType.PUMPKIN
        )

        for (type in types) {
            val tile = makeTile(
                category = TileCategory.FIELD,
                plant = null,
                possiblePlants = setOf(type)
            )

            Sowing(tile, type, tick).execute()

            val planted = tile.plant as? FieldPlant
            assertNotNull(planted, "Expected sowing for $type at tick $tick")
            assertEquals(type, planted.type, "Planted type should match")
            assertEquals(tick, planted.lastSowed, "lastSowed should equal current tick")
        }
    }

    @Test
    fun `Harvesting on Field plant`() {
        val plant = FieldPlant(type = PlantType.POTATO, currentHarvestEstimate = 1200, dead = false)
        val tile = makeTile(category = TileCategory.FIELD, plant = plant)
        val tick = 11
        val machine = mock<Machine>()

        Harvesting(tile, machine, 11).execute()

        assertEquals(0, plant.currentHarvestEstimate)
        assertNull(tile.plant, "Field Plant should be removed after harvest")
        assertEquals(tick + 4, tile.fallowUntil, "Fallowing should be for tick+2")
    }

    @Test
    fun `Harvesting Plantation Plant`() {
        val plant = PlantationPlant(type = PlantType.APPLE, currentHarvestEstimate = 1200, dead = false)
        val tile = makeTile(category = TileCategory.PLANTATION, plant = plant)
        val tick = 11
        val machine = mock<Machine>()

        Harvesting(tile, machine, 11).execute()

        assertEquals(0, plant.currentHarvestEstimate)
        assertNotNull(tile.plant, "Plantation Plant should not be removed after harvest")
    }

    // Task
    @Test
    fun `Task comparator`() {
        // Arrange
        val plantationTile = makeTile(category = TileCategory.PLANTATION)
        val fieldTile = makeTile(category = TileCategory.FIELD)
        val tasks = mutableListOf(
            Task(ActionType.IRRIGATING, PlantType.WHEAT, fieldTile),
            Task(ActionType.SOWING, PlantType.WHEAT, fieldTile, sowingPlanTick = 10, sowingPlanId = 2),
            Task(ActionType.HARVESTING, PlantType.APPLE, plantationTile),
            Task(ActionType.CUTTING, PlantType.APPLE, plantationTile),
            Task(ActionType.HARVESTING, PlantType.WHEAT, fieldTile),
            Task(ActionType.SOWING, PlantType.WHEAT, fieldTile, sowingPlanTick = 5, sowingPlanId = 1)
        )
        tasks.sort()
        assertEquals(ActionType.SOWING, tasks[0].actionType)
        assertEquals(5, tasks[0].sowingPlanTick)
        assertEquals(ActionType.SOWING, tasks[1].actionType)
        assertEquals(10, tasks[1].sowingPlanTick)
        assertEquals(ActionType.HARVESTING, tasks[2].actionType)
        assertEquals(TileCategory.PLANTATION, tasks[2].tile.category)
        assertEquals(ActionType.HARVESTING, tasks[3].actionType)
        assertEquals(TileCategory.FIELD, tasks[3].tile.category)
        assertEquals(ActionType.CUTTING, tasks[4].actionType)
        assertEquals(ActionType.IRRIGATING, tasks[5].actionType)
    }
}
