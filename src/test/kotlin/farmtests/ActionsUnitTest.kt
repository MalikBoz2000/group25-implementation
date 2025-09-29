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
import de.unisaarland.cs.se.selab.farm.action.Weeding
import de.unisaarland.cs.se.selab.tile.Coordinates
import de.unisaarland.cs.se.selab.tile.FieldPlant
import de.unisaarland.cs.se.selab.tile.Plant
import de.unisaarland.cs.se.selab.tile.PlantationPlant
import de.unisaarland.cs.se.selab.tile.Tile
import org.junit.jupiter.api.Assertions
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
            neighbors = mutableMapOf()
        )
    }

    // Irrigation
    @Test
    fun `increases soilMoisture to max`() {
        val tile = makeTile(category = TileCategory.FIELD, soilMoisture = 50, maxSoilMoisture = 80)
        val tick = 0

        Irrigating(tile).execute()

        // Adjust expected delta to your implementation.
        // For example, if you add +10 but clamp to max, expect 55.
        assertEquals(tile.maxSoilMoisture, tile.soilMoisture)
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

    // Weeding
    @Test
    fun `execute sets lastWeed to tick on field plants`() {
        val plant = FieldPlant(type = PlantType.WHEAT, currentHarvestEstimate = 500, lastWeed = -1, dead = false)
        val tile = makeTile(category = TileCategory.FIELD, plant = plant)
        val tick = 10

        Weeding(tile, tick).execute()

        assertEquals(tick, plant.lastWeed)
    }

    // Mowing
    @Test
    fun `sets lastMowed to tick on plantation plants`() {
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

        val ex = Assertions.assertThrows(IllegalArgumentException::class.java) {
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
    /*


        @Test
    fun `sowing with disallowed plant type`() {
        val type = PlantType.WHEAT
        val tick = type.periods.sowing.minOrNull() ?: 0
        val tile = makeTile(TileCategory.FIELD, possiblePlants = setOf(PlantType.POTATO))

        assertThrows<IllegalArgumentException> {
            Sowing(tile, type, tick).execute()
        }
        // Optionally assert message if you have a stable one:
        // assertEquals("WHEAT not allowed on this tile", ex.message)
    } // fail but checked in FarmHandler now

    @Test
    fun `cannot sow on a field tile that already has a plant`() {
        val existing = FieldPlant(type = PlantType.POTATO, currentHarvestEstimate = 100, lastSowed = -1, dead = false)
        val typeToSow = PlantType.WHEAT
        val tick = typeToSow.periods.sowing.minOrNull() ?: 0 // valid sow tick

        val tile = makeTile(
            category = TileCategory.FIELD,
            plant = existing,
            possiblePlants = setOf(PlantType.POTATO, typeToSow) // allow WHEAT to isolate the "already has plant" rule
        )

        // Try sowing; implementation may throw or be a no-op. In all cases, the existing plant must remain.
        try {
            Sowing(tile, typeToSow, tick).execute()
        } catch (_: Exception) {
            // acceptable: throwing is a valid way to prevent overwriting
        }

        // Verify no overwrite happened
        val after = tile.plant as FieldPlant
        assertSame(existing, after, "Existing plant instance should remain on the tile")
        Assertions.assertEquals(PlantType.POTATO, after.type, "Tile plant type should remain unchanged")
        Assertions.assertEquals(-1, after.lastSowed, "Existing plant metadata should remain unchanged")
    } // fail here but checked in FarmHandler now

    */
}
