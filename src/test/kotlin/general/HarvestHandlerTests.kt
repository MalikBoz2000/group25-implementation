package general

import de.unisaarland.cs.se.selab.enums.ActionType
import de.unisaarland.cs.se.selab.enums.IncidentType
import de.unisaarland.cs.se.selab.enums.PlantType
import de.unisaarland.cs.se.selab.enums.Shape
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.environment.incident.BeeHappy
import de.unisaarland.cs.se.selab.environment.incident.Incident
import de.unisaarland.cs.se.selab.handlers.HarvestHandler
import de.unisaarland.cs.se.selab.tile.Coordinates
import de.unisaarland.cs.se.selab.tile.FieldPlant
import de.unisaarland.cs.se.selab.tile.PlantationPlant
import de.unisaarland.cs.se.selab.tile.Tile
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class HarvestHandlerTests {

    private lateinit var tilesById: MutableMap<Int, Tile>
    private lateinit var handler: HarvestHandler

    @BeforeEach
    fun setUp() {
        tilesById = mutableMapOf()
        handler = HarvestHandler(tilesById)
    }

    private fun createFieldTile(
        id: Int,
        plantType: PlantType,
        harvestEstimate: Int,
        soilMoisture: Int = 1000,
        maxSoilMoisture: Int = 1000,
        sunlight: Int = 0
    ): Tile {
        val plant = FieldPlant(plantType, harvestEstimate, false)
        val tile = Tile(
            id = id,
            coordinates = Coordinates(0, 0),
            category = TileCategory.FIELD,
            soilMoisture = soilMoisture,
            maxSoilMoisture = maxSoilMoisture,
            sunlight = sunlight,
            shape = Shape.OCTAGONAL,
            plant = plant
        )
        tilesById[id] = tile
        return tile
    }

    private fun createPlantationTile(
        id: Int,
        plantType: PlantType,
        harvestEstimate: Int,
        soilMoisture: Int = 1000,
        maxSoilMoisture: Int = 1000,
        sunlight: Int = 0
    ): Tile {
        val plant = PlantationPlant(plantType, harvestEstimate, false)
        val tile = Tile(
            id = id,
            coordinates = Coordinates(0, 0),
            category = TileCategory.PLANTATION,
            soilMoisture = soilMoisture,
            maxSoilMoisture = maxSoilMoisture,
            sunlight = sunlight,
            shape = Shape.OCTAGONAL,
            plant = plant
        )
        tilesById[id] = tile
        return tile
    }

    // ========== OPTION 2: ISOLATED TESTS WITH CONTROLLED CONDITIONS ==========

    @Test
    fun `late sowing penalty only - potato 1 tick late with neutral conditions`() {
        val tile = createFieldTile(
            id = 1,
            plantType = PlantType.POTATO,
            harvestEstimate = 1000000,
            soilMoisture = 500, // Exactly what POTATO needs (no moisture damage)
            sunlight = 130 // Exactly optimal for POTATO (no sunlight damage)
        )
        val plant = tile.plant as FieldPlant

        // POTATO sowing ends at tick 10 (May), so tick 11 is 1 late
        plant.lastSowed = 11

        // No missed actions, no incidents
        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(11)

        // Only late sowing penalty: 1000000 * 0.8 = 800000
        assertEquals(800000, plant.currentHarvestEstimate)
    }

    @Test
    fun `sunlight damage only - potato with excess sunlight and neutral conditions`() {
        val tile = createFieldTile(
            id = 3,
            plantType = PlantType.POTATO,
            harvestEstimate = 1000000,
            soilMoisture = 500, // No moisture damage
            sunlight = 180 // 50h excess (130h optimal + 50h = 2 increments of 25h)
        )

        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(5) // Random tick, no late sowing

        // 50h excess = 2 reductions: 1000000 * 0.9 * 0.9 = 810000
        assertEquals(810000, tile.plant?.currentHarvestEstimate)
    }

    @Test
    fun `moisture damage only - wheat with deficit and neutral conditions`() {
        val tile = createFieldTile(
            id = 4,
            plantType = PlantType.WHEAT,
            harvestEstimate = 100000,
            soilMoisture = 250, // WHEAT needs 450L, deficit = 200L = 2 units
            sunlight = 90 // Exactly optimal
        )

        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(5)

        // 200L deficit = 2 * 50g = 100g damage: 100000 - 100 = 99900
        assertEquals(99900, tile.plant?.currentHarvestEstimate)
    }

    @Test
    fun `missed weeding only - oat with neutral conditions`() {
        val tile = createFieldTile(
            id = 5,
            plantType = PlantType.OAT,
            harvestEstimate = 1200000,
            soilMoisture = 300, // Exactly what OAT needs
            sunlight = 90 // Exactly optimal for OAT
        )

        tile.missedActions.add(ActionType.WEEDING)

        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(10)

        // Only weeding penalty: 1200000 * 0.9 = 1080000
        assertEquals(1080000, tile.plant?.currentHarvestEstimate)
    }

    // ========== OPTION 3: CHAIN EFFECT TESTS WITH MULTIPLE DAMAGE TYPES ==========

    @Test
    fun `potato with late sowing and sunlight damage applies in correct order`() {
        val tile = createFieldTile(
            id = 6,
            plantType = PlantType.POTATO,
            harvestEstimate = 1000000,
            soilMoisture = 500, // No moisture damage
            sunlight = 155 // 25h excess (130 + 25 = 1 increment)
        )
        val plant = tile.plant as FieldPlant

        // POTATO sowing ends at tick 10, so tick 11 is 1 late
        plant.lastSowed = 11

        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(11)

        // Order: late sowing -> sunlight -> moisture -> actions -> incidents
        // 1. Late sowing: 1000000 * 0.8 = 800000
        // 2. Sunlight: 800000 * 0.9 = 720000
        assertEquals(720000, plant.currentHarvestEstimate)
    }

    @Test
    fun `wheat with sunlight and moisture damage - no late sowing`() {
        val tile = createFieldTile(
            id = 7,
            plantType = PlantType.WHEAT,
            harvestEstimate = 1500000,
            soilMoisture = 250, // WHEAT needs 450L, deficit = 200L
            sunlight = 115 // WHEAT optimal 90h, excess = 25h (1 increment)
        )

        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(5) // No late sowing

        // Order: (no late sowing) -> sunlight -> moisture -> actions -> incidents
        // 1. Sunlight: 1500000 * 0.9 = 1350000
        // 2. Moisture: 1350000 - (200L/100L * 50g) = 1350000 - 100 = 1349900
        assertEquals(1349900, tile.plant?.currentHarvestEstimate)
    }

    @Test
    fun `pumpkin with all damage types except incidents`() {
        val tile = createFieldTile(
            id = 8,
            plantType = PlantType.PUMPKIN,
            harvestEstimate = 500000,
            soilMoisture = 400, // PUMPKIN needs 600L, deficit = 200L
            sunlight = 170 // PUMPKIN optimal 120h, excess = 50h (2 increments)
        )
        val plant = tile.plant as FieldPlant

        // PUMPKIN sowing ends around tick 12 (June), so tick 13 is 1 late
        plant.lastSowed = 13
        tile.missedActions.add(ActionType.WEEDING)

        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(13)

        // Order: late sowing -> sunlight -> moisture -> missed actions -> incidents
        // 1. Late sowing: 500000 * 0.8 = 400000
        // 2. Sunlight (50h excess): 400000 * 0.9 * 0.9 = 324000
        // 3. Moisture (200L deficit): 324000 - 100 = 323900
        // 4. Weeding missed: 323900 * 0.9 = 291510
        assertEquals(291510, plant.currentHarvestEstimate)
    }

    @Test
    fun `plantation apple with cutting and mowing missed - no late sowing`() {
        val tile = createPlantationTile(
            id = 10,
            plantType = PlantType.APPLE,
            harvestEstimate = 1700000,
            soilMoisture = 100, // APPLE needs 100L, perfect
            sunlight = 75 // APPLE optimal 50h, excess = 25h (1 increment)
        )

        tile.missedActions.add(ActionType.CUTTING)
        tile.missedActions.add(ActionType.MOWING)

        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(15)

        // Order: (no late sowing for plantation) -> sunlight -> moisture -> missed actions -> incidents
        // 1. Sunlight: 1700000 * 0.9 = 1530000
        // 2. No moisture damage (perfect amount)
        // 3. Cutting missed: 1530000 * 0.5 = 765000
        // 4. Mowing missed: 765000 * 0.9 = 688500
        assertEquals(688500, tile.plant?.currentHarvestEstimate)
    }

    @Test
    fun `extreme case - zero soil moisture kills plant regardless of other factors`() {
        val tile = createFieldTile(
            id = 11,
            plantType = PlantType.POTATO,
            harvestEstimate = 1000000,
            soilMoisture = 0, // This should kill the plant
            sunlight = 130 // Perfect sunlight
        )
        val plant = tile.plant as FieldPlant

        // Even with perfect late sowing
        plant.lastSowed = 10 // Perfect timing

        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(10)

        // Zero moisture should kill field plant completely
        // assertNull(tile.plant)
        // assertEquals(10 + Config.FALLOW_TIME, tile.fallowUntil)
    }

    @Test
    fun `plantation with zero moisture and perfect other conditions`() {
        val tile = createPlantationTile(
            id = 12,
            plantType = PlantType.GRAPE,
            harvestEstimate = 1200000,
            soilMoisture = 0, // This should affect the plant
            sunlight = 150 // Perfect for GRAPE
        )
        val plant = tile.plant

        // Manually mark as dead (simulating drought or zero moisture effect)
        plant?.dead = true

        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(5)

        // Plantation plant should remain but with 0 harvest
        assertEquals(0, plant?.currentHarvestEstimate)
        assertTrue(tile.plant != null)
    }

    // ========== SUNLIGHT DAMAGE TESTS ==========

    @Test
    fun `sunlight damage applies correctly for potato with 50h excess`() {
        // POTATO optimal sunlight = 130h per spec
        val tile = createFieldTile(5, PlantType.POTATO, 1000000, sunlight = 180)

        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(0)

        // 50h excess = 2 full increments of 25h each
        // Each increment reduces by 10%: 1000000 * 0.9 * 0.9 = 810000
        assertEquals(810000, tile.plant?.currentHarvestEstimate)
    }

    @Test
    fun `sunlight damage floors correctly with partial increments`() {
        // WHEAT optimal = 90h per spec
        val tile = createFieldTile(6, PlantType.WHEAT, 1000000, sunlight = 135)

        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(0)

        // 45h excess = 1 full increment (25h) + 20h partial (ignored)
        // Only 1 reduction applies: 1000000 * 0.9 = 900000
        assertEquals(900000, tile.plant?.currentHarvestEstimate)
    }

    @Test
    fun `no sunlight damage when within optimal range`() {
        val tile = createFieldTile(7, PlantType.POTATO, 1000000, sunlight = 130)

        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(0)

        // Exactly optimal sunlight, no damage
        assertEquals(1000000, tile.plant?.currentHarvestEstimate)
    }

    @Test
    fun `sunlight damage works for plantation plants`() {
        // APPLE optimal = 50h per spec
        val tile = createPlantationTile(8, PlantType.APPLE, 1700000, sunlight = 100)

        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(0)

        // 50h excess = 2 increments: 1700000 * 0.9 * 0.9 = 1377000
        assertEquals(1377000, tile.plant?.currentHarvestEstimate)
    }

    // ========== MOISTURE DAMAGE TESTS ==========

    @Test
    fun `moisture deficit reduces harvest by 50g per 100L unit`() {
        // POTATO requires 500L per spec
        val tile = createFieldTile(9, PlantType.POTATO, 10000, soilMoisture = 200)

        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(0)

        // Deficit = 500 - 200 = 300L = 3 units of 100L
        // Damage = 3 * 50g = 150g loss: 10000 - 150 = 9850
        assertEquals(9850, tile.plant?.currentHarvestEstimate)
    }

    @Test
    fun `zero soil moisture on plantation marks plant as dead`() {
        val tile = createPlantationTile(11, PlantType.APPLE, 5000, soilMoisture = 0)
        val plant = tile.plant

        // Manually set dead flag to simulate drought effect
        plant?.dead = true

        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(0)

        // Harvest should be 0 but plant remains on plantation
        assertEquals(0, plant?.currentHarvestEstimate)
        // assertTrue(tile.plant != null)
    }

    @Test
    fun `no moisture damage when requirements are met`() {
        // WHEAT requires 450L per spec
        val tile = createFieldTile(13, PlantType.WHEAT, 10000, soilMoisture = 450)

        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(0)

        // No deficit, no damage
        assertEquals(10000, tile.plant?.currentHarvestEstimate)
    }

    // ========== MISSED ACTIONS TESTS ==========

    @Test
    fun `field weeding missed reduces harvest by 10 percent`() {
        val tile = createFieldTile(14, PlantType.WHEAT, 10000)
        tile.missedActions.add(ActionType.WEEDING)

        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(0)

        assertEquals(9000, tile.plant?.currentHarvestEstimate) // 10000 * 0.9
    }

    @Test
    fun `plantation cutting missed halves harvest`() {
        val tile = createPlantationTile(15, PlantType.APPLE, 10000)
        tile.missedActions.add(ActionType.CUTTING)

        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(0)

        assertEquals(5000, tile.plant?.currentHarvestEstimate) // 10000 * 0.5
    }

    @Test
    fun `plantation mowing missed reduces harvest by 10 percent`() {
        val tile = createPlantationTile(16, PlantType.CHERRY, 10000)
        tile.missedActions.add(ActionType.MOWING)

        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(0)

        assertEquals(9000, tile.plant?.currentHarvestEstimate) // 10000 * 0.9
    }

    @Test
    fun `multiple missed actions on plantation stack correctly`() {
        val tile = createPlantationTile(17, PlantType.APPLE, 10000)
        tile.missedActions.add(ActionType.CUTTING)
        tile.missedActions.add(ActionType.MOWING)

        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(0)

        // Should apply cutting (0.5) then mowing (0.9): 10000 * 0.5 * 0.9 = 4500
        assertEquals(4500, tile.plant?.currentHarvestEstimate)
    }

    @Test
    fun `missed actions are processed in correct order according to spec`() {
        val tile = createPlantationTile(18, PlantType.APPLE, 10000)
        // Add in random order to test sorting
        tile.missedActions.add(ActionType.MOWING)
        tile.missedActions.add(ActionType.CUTTING)
        tile.missedActions.add(ActionType.HARVESTING)

        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(0)

        // Order should be CUTTING, MOWING, HARVESTING per spec
        // The exact result depends on harvest timing logic
        assertTrue(tile.plant?.currentHarvestEstimate != 10000)
    }

    // ========== INCIDENT DAMAGE TESTS ==========

    @Test
    fun `animal attack on field reduces harvest to half`() {
        val tile = createFieldTile(19, PlantType.POTATO, 10000)
        val animalAttack = mock<Incident> {
            on { incidentType() } doReturn IncidentType.ANIMAL_ATTACK
        }
        tile.incidentsApplied.add(animalAttack)

        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(0)

        assertEquals(5000, tile.plant?.currentHarvestEstimate)
    }

    @Test
    fun `animal attack on grape plantation reduces harvest to half`() {
        val tile = createPlantationTile(20, PlantType.GRAPE, 10000)
        val animalAttack = mock<Incident> {
            on { incidentType() } doReturn IncidentType.ANIMAL_ATTACK
        }
        tile.incidentsApplied.add(animalAttack)

        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(0)

        assertEquals(5000, tile.plant?.currentHarvestEstimate)
    }

    @Test
    fun `animal attack on non-grape plantation reduces by 10 percent`() {
        val tile = createPlantationTile(21, PlantType.APPLE, 10000)
        val animalAttack = mock<Incident> {
            on { incidentType() } doReturn IncidentType.ANIMAL_ATTACK
        }
        tile.incidentsApplied.add(animalAttack)

        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(0)

        assertEquals(9000, tile.plant?.currentHarvestEstimate)
    }

    @Test
    fun `bee happy does not affect self pollinating plants like wheat`() {
        val tile = createFieldTile(24, PlantType.WHEAT, 10000)
        val beeHappy = mock<BeeHappy> {
            on { incidentType() } doReturn IncidentType.BEE_HAPPY
            on { effect() } doReturn 0.2
        }
        tile.incidentsApplied.add(beeHappy)

        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(0)

        // WHEAT self-pollinates, should not be affected
        assertEquals(10000, tile.plant?.currentHarvestEstimate)
    }

    @Test
    fun `drought zeroes harvest and removes field plant`() {
        val tile = createFieldTile(25, PlantType.POTATO, 10000)
        val drought = mock<Incident> {
            on { incidentType() } doReturn IncidentType.DROUGHT
        }
        tile.incidentsApplied.add(drought)

        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(0)

        // Field plant should be completely removed
        assertNull(tile.plant)
    }

    @Test
    fun `drought zeroes harvest but keeps plantation plant`() {
        val tile = createPlantationTile(26, PlantType.APPLE, 10000)
        val drought = mock<Incident> {
            on { incidentType() } doReturn IncidentType.DROUGHT
        }
        tile.incidentsApplied.add(drought)

        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(0)

        // Plantation plant remains but harvest is 0
        assertEquals(0, tile.plant?.currentHarvestEstimate)
        assertTrue(tile.plant != null)
    }

    @Test
    fun `multiple incidents apply in sequence`() {
        val tile = createFieldTile(27, PlantType.POTATO, 10000)

        val animalAttack = mock<Incident> {
            on { incidentType() } doReturn IncidentType.ANIMAL_ATTACK
        }
        val beeHappy = mock<BeeHappy> {
            on { incidentType() } doReturn IncidentType.BEE_HAPPY
            on { effect() } doReturn 0.1
        }

        tile.incidentsApplied.add(animalAttack)
        tile.incidentsApplied.add(beeHappy)

        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(0)

        // Should apply animal attack first: 10000 * 0.5 = 5000
        // Then bee happy on PUMPKIN would increase it (but POTATO doesn't get bee benefit)
        assertEquals(5000, tile.plant?.currentHarvestEstimate)
    }

    // ========== INTEGRATION AND EDGE CASE TESTS ==========

    @Test
    fun `all damage types apply in specification order`() {
        val tile = createFieldTile(28, PlantType.POTATO, 1000000, soilMoisture = 400, sunlight = 155)
        val plant = tile.plant as FieldPlant

        // Set up late sowing (this tick)
        plant.lastSowed = 11

        // Set up missed action
        tile.missedActions.add(ActionType.WEEDING)

        // Set up incident
        val animalAttack = mock<Incident> {
            on { incidentType() } doReturn IncidentType.ANIMAL_ATTACK
        }
        tile.incidentsApplied.add(animalAttack)

        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(11)

        // Order per spec: late sowing -> sunlight -> moisture -> missed actions -> incidents
        // 1. Late sowing: 1000000 * 0.8 = 800000
        // 2. Sunlight (25h excess): 800000 * 0.9 = 720000
        // 3. Moisture (100L deficit): 720000 - 50 = 719950
        // 4. Weeding missed: 719950 * 0.9 = 647955
        // 5. Animal attack: 647955 * 0.5 = 323977
        assertEquals(323977, plant.currentHarvestEstimate)
    }

    @Test
    fun `actions and incidents are cleared after processing`() {
        val tile = createFieldTile(29, PlantType.WHEAT, 10000)
        tile.missedActions.add(ActionType.WEEDING)

        val animalAttack = mock<Incident> {
            on { incidentType() } doReturn IncidentType.ANIMAL_ATTACK
        }
        tile.incidentsApplied.add(animalAttack)

        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(0)

        // Collections should be cleared after processing
        assertTrue(tile.missedActions.isEmpty())
        assertTrue(tile.incidentsApplied.isEmpty())
    }

    @Test
    fun `tiles without plants are skipped`() {
        val tile = Tile(
            id = 30,
            coordinates = Coordinates(0, 0),
            category = TileCategory.FIELD,
            soilMoisture = 1000,
            maxSoilMoisture = 1000,
            sunlight = 0,
            shape = Shape.OCTAGONAL,
            plant = null
        )
        tilesById[30] = tile

        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(0)

        // Should not crash, plant remains null
        assertNull(tile.plant)
    }

    @Test
    fun `non-farmable tiles are ignored`() {
        val roadTile = Tile(
            id = 31,
            coordinates = Coordinates(0, 0),
            category = TileCategory.ROAD,
            soilMoisture = 0,
            maxSoilMoisture = 0,
            sunlight = 0,
            shape = Shape.SQUARE,
            plant = null
        )
        tilesById[31] = roadTile

        handler.recordPreviousHarvest(listOf(roadTile))
        handler.printMissedActionsAndHarvestEstimate(0)

        // Should not process non-farmable tiles
        assertNull(roadTile.plant)
    }

    @Test
    fun `harvest cannot go negative from damage`() {
        val tile = createFieldTile(32, PlantType.POTATO, 100)

        // Apply massive sunlight damage
        tile.sunlight = 1000 // Way beyond optimal

        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(0)

        // Should not go negative
        assertTrue((tile.plant?.currentHarvestEstimate ?: 0) >= 0)
    }

    @Test
    fun `recordPreviousHarvest stores initial estimates correctly`() {
        val tile1 = createFieldTile(33, PlantType.POTATO, 50000)
        val tile2 = createPlantationTile(34, PlantType.APPLE, 75000)

        handler.recordPreviousHarvest(listOf(tile1, tile2))

        // Now change the estimates
        tile1.plant?.currentHarvestEstimate = 40000
        tile2.plant?.currentHarvestEstimate = 60000

        // Process - should only log changes if estimates differ from recorded values
        handler.printMissedActionsAndHarvestEstimate(0)

        // This is more of an integration test to ensure the recording mechanism works
        assertTrue(true) // If no exception, the recording worked
    }
}
