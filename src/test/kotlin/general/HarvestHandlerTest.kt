package general

import de.unisaarland.cs.se.selab.core.Config
import de.unisaarland.cs.se.selab.core.Simulation
import de.unisaarland.cs.se.selab.enums.ActionType
import de.unisaarland.cs.se.selab.enums.IncidentType
import de.unisaarland.cs.se.selab.enums.PlantType
import de.unisaarland.cs.se.selab.enums.Shape
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.environment.incident.AnimalAttack
import de.unisaarland.cs.se.selab.environment.incident.BeeHappy
import de.unisaarland.cs.se.selab.environment.incident.Drought
import de.unisaarland.cs.se.selab.handlers.HarvestHandler
import de.unisaarland.cs.se.selab.tile.Coordinates
import de.unisaarland.cs.se.selab.tile.FieldPlant
import de.unisaarland.cs.se.selab.tile.PlantationPlant
import de.unisaarland.cs.se.selab.tile.Tile
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class HarvestHandlerTest {

    private val tilesById: MutableMap<Int, Tile> = mutableMapOf()
    private lateinit var handler: HarvestHandler

    @BeforeEach
    fun setUp() {
        tilesById.clear()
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

    val fieldDefault = Tile(
        id = 0,
        coordinates = mock(),
        category = TileCategory.PLANTATION,
        soilMoisture = 10000,
        maxSoilMoisture = 200,
        shape = Shape.OCTAGONAL
    )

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
        val plant = tile.plant as? FieldPlant ?: error("Expected FieldPlant")

        val maxp = plant.type.periods.sowing.max()
        val yearTick1Late = maxp + 1
        Simulation.startYearTick(yearTick1Late)

        val currentSimTick = 11
        plant.lastSowed = currentSimTick // sowed in this tick
        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(currentSimTick)

        // expected: one application of SOW_PENALITY
        val expected = (1000000 * Config.SOW_PENALITY).toInt()
        assertEquals(expected, plant.currentHarvestEstimate)
    }

    @Test
    fun `sunlight damage - potato with excess sunlight and neutral conditions`() {
        val tile = createFieldTile(
            id = 3,
            plantType = PlantType.POTATO,
            harvestEstimate = 1000000,
            soilMoisture = 500,
            sunlight = 180
        )

        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(5)

        assertEquals(810000, tile.plant?.currentHarvestEstimate)
    }

    @Test
    fun `moisture damage only - wheat with deficit and neutral conditions`() {
        val tile = createFieldTile(
            id = 4,
            plantType = PlantType.WHEAT,
            harvestEstimate = 100000,
            soilMoisture = 250,
            sunlight = 90
        )

        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(5)

        assertEquals(99900, tile.plant?.currentHarvestEstimate)
    }

    @Test
    fun `wheat with sunlight and moisture damage - no late sowing`() {
        val tile = createFieldTile(
            id = 7,
            plantType = PlantType.WHEAT,
            harvestEstimate = 1500000,
            soilMoisture = 250,
            sunlight = 115
        )

        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(5)

        val sunlightDamage = 1500000 * 0.9 // 10% loss for 25h excess sun
        val moistureDamage = 100 // 50g loss for 100L deficit
        val expected = (sunlightDamage - moistureDamage).toInt()
        assertEquals(expected, tile.plant?.currentHarvestEstimate)
    }

    @Test
    fun `plantation apple with cutting and mowing missed - no late sowing`() {
        val tile = createPlantationTile(
            id = 10,
            plantType = PlantType.APPLE,
            harvestEstimate = 1700000,
            soilMoisture = 100,
            sunlight = 75
        )

        tile.missedActions.add(ActionType.CUTTING)
        tile.missedActions.add(ActionType.MOWING)

        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(15)

        assertEquals(688500, tile.plant?.currentHarvestEstimate)
    }

    @Test
    fun `extreme case - zero soil moisture kills plant regardless of other factors`() {
        val tile = createFieldTile(
            id = 11,
            plantType = PlantType.POTATO,
            harvestEstimate = 1000000,
            soilMoisture = 0,
            sunlight = 130
        )
        val plant = tile.plant as? FieldPlant ?: error("Expected FieldPlant")
        plant.lastSowed = 10

        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(10)
        assertEquals(0, plant.currentHarvestEstimate, "Harvest should be 0g on zero moisture.")
        assertNull(tile.plant, "Field plant should be removed on zero moisture.")
        assertEquals(10 + Config.FALLOW_TIME, tile.fallowUntil, "Fallow time should be set correctly.")
    }

    @Test
    fun `plantation with zero moisture and perfect other conditions`() {
        val tile = createPlantationTile(
            id = 12,
            plantType = PlantType.GRAPE,
            harvestEstimate = 1200000,
            soilMoisture = 0,
            sunlight = 150
        )
        val plant = tile.plant
        plant?.dead = true

        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(5)

        assertEquals(0, plant?.currentHarvestEstimate)
        assertTrue(tile.plant?.dead == true)
        assertTrue(tile.plant != null)
    }

    @Test
    fun `animal attack on field potato applies correct multiplier`() {
        val tile = createFieldTile(20, PlantType.POTATO, 1000)
        val incident = AnimalAttack(
            id = 1,
            tick = 5,
            location = tile,
            radius = 0,
            incidentType = IncidentType.ANIMAL_ATTACK,
            tilesByCoordinates = mapOf(tile.coordinates to tile)
        )
        tile.incidentsApplied.add(incident)

        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(5)

        assertEquals((1000 * Config.ANIMAL_DAMAGE_FIELD_GRAPE).toInt(), tile.plant?.currentHarvestEstimate)
    }

    @Test
    fun `animal attack on plantation apple uses other multiplier`() {
        val tile = createPlantationTile(21, PlantType.APPLE, 1000)
        val incident = AnimalAttack(
            id = 2,
            tick = 5,
            location = tile,
            radius = 0,
            incidentType = IncidentType.ANIMAL_ATTACK,
            tilesByCoordinates = mapOf(tile.coordinates to tile)
        )
        tile.incidentsApplied.add(incident)

        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(5)

        assertEquals((1000 * Config.ANIMAL_DAMAGE_OTHER).toInt(), tile.plant?.currentHarvestEstimate)
    }

    @Test
    fun `bee happy increases harvest for pumpkin`() {
        val tile = createFieldTile(22, PlantType.PUMPKIN, 1000)
        val incident = BeeHappy(
            id = 3,
            tick = 5,
            location = tile,
            radius = 1,
            incidentType = IncidentType.BEE_HAPPY,
            effect = 10.0,
            tilesByCoordinates = mapOf(tile.coordinates to tile)
        )
        tile.incidentsApplied.add(incident)

        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(5)

        assertEquals(1100, tile.plant?.currentHarvestEstimate)
    }

    @Test
    fun `drought on field kills plant and sets fallow`() {
        val tile = createFieldTile(23, PlantType.WHEAT, 1000)
        val incident = Drought(
            id = 4,
            tick = 5,
            location = tile,
            radius = 1,
            tilesByCoordinates = mapOf(tile.coordinates to tile),
            incidentType = IncidentType.DROUGHT
        )
        tile.incidentsApplied.add(incident)

        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(15)

        assertEquals(0, tile.plant?.currentHarvestEstimate ?: 0)
        assertTrue(tile.plant == null)
        // assertEquals(15 + Config.FALLOW_TIME, tile.fallowUntil, "Fallow time should be set after drought.")
        // the above test line will not hold for this class as it is being done in the drought class, checked by Kaif.
    }

    @Test
    fun `drought on plantation grape zeros harvest but keeps plant`() {
        val tile = createPlantationTile(24, PlantType.GRAPE, 1200000)
        val incident = Drought(
            id = 5,
            tick = 5,
            location = tile,
            radius = 1,
            tilesByCoordinates = mapOf(tile.coordinates to tile),
            incidentType = IncidentType.DROUGHT
        )
        tile.incidentsApplied.add(incident)

        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(5)

        assertEquals(0, tile.plant?.currentHarvestEstimate)
        assertTrue(tile.plant != null)
    }

    @Test
    fun `WHEAT late harvest 1st penalty at MaxTick (Static Setter)`() {
        val initialEstimate = 1000000
        val maxHarvestYearTick = 14 // Target Year Tick: 14 (1st penalty)
        val damageFactor = 0.8 // 20% loss factor
        val currentSimTick = 0 // Start of simulation

        // --- SETUP ---
        val tile = createFieldTile(1, PlantType.WHEAT, initialEstimate, 450, 1000, 90)
        val plant = (tile.plant ?: error("The plant should not be null for this test")) as FieldPlant
        tile.missedActions.add(ActionType.HARVESTING)

        // FIX: CONTROL TIME VIA STATIC SETTER
        // By setting startYearTick = 14, and running handler at Sim Tick 0,
        // getYearTick() returns (0 + 14 - 1) % 24 + 1 = 14.
        Simulation.startYearTick(maxHarvestYearTick)

        // --- EXECUTION ---
        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(currentSimTick)

        // --- ASSERTIONS ---
        val expected = (initialEstimate * damageFactor).toInt() // 800,000

        assertEquals(
            expected,
            plant.currentHarvestEstimate,
            "Harvest should be reduced by 20% at MaxTick (Year Tick 14)."
        )
        assertNotNull(tile.plant, "Plant must still exist.")
    }

    @Test
    fun `CHERRY late harvest at MaxTick applies 70 percent loss (Static Setter)`() {
        val initialEstimate = 1000000
        // Cherry Max Harvest: Year Tick 14 (1st tick of July)
        val maxHarvestYearTick = 14
        // 70% loss means 30% remains (0.3 factor)
        val damageFactor = 0.3
        val currentSimTick = 0

        // --- SETUP ---
        val tile = createPlantationTile(10, PlantType.CHERRY, initialEstimate)
        val plant = tile.plant!!
        tile.missedActions.add(ActionType.HARVESTING)

        //  CONTROL TIME: Force getYearTick() to return 14 (MaxTick)
        Simulation.startYearTick(maxHarvestYearTick)

        // --- EXECUTION ---
        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(currentSimTick)

        // --- ASSERTIONS ---
        val expected = (initialEstimate * damageFactor).toInt() // 300,000

        assertEquals(
            expected,
            plant.currentHarvestEstimate,
            "Harvest should be reduced to 30% at MaxTick (Year Tick 14)."
        )
        assertNotNull(tile.plant, "Plant must still exist.")
    }

    @Test
    fun `harvest lost at max tick for potato`() {
        val potatoPlant = FieldPlant(
            type = PlantType.POTATO,
            currentHarvestEstimate = 50,
            dead = false
        )
        val field = fieldDefault.copy(plant = potatoPlant)
        field.missedActions.add(ActionType.HARVESTING)
        tilesById[field.id] = field
        Simulation.startYearTick(20)

        handler.printMissedActionsAndHarvestEstimate(0)

        assertEquals(0, potatoPlant.currentHarvestEstimate, "Harvest should be lost.")
        assertNull(field.plant, "Plant should be removed.")
    }

    @Test
    fun `harvest lost at max tick for pumpkin`() {
        val potatoPlant = FieldPlant(
            type = PlantType.POTATO,
            currentHarvestEstimate = 50,
            dead = false
        )
        val field = fieldDefault.copy(plant = potatoPlant)
        field.missedActions.add(ActionType.HARVESTING)

        tilesById[field.id] = field
        Simulation.startYearTick(20)
        handler.printMissedActionsAndHarvestEstimate(0)

        assertEquals(0, potatoPlant.currentHarvestEstimate, "Harvest should be lost.")
        assertNull(field.plant, "Plant should be removed.")
    }

    @Test
    fun `harvest lost at max tick for wheat at 2 ticks later`() {
        val wheatPlant = FieldPlant(
            type = PlantType.WHEAT,
            currentHarvestEstimate = PlantType.WHEAT.initialHarvestEstimate,
            dead = false
        )
        val field = fieldDefault.copy(plant = wheatPlant)
        field.missedActions.add(ActionType.HARVESTING)
        tilesById[field.id] = field
        Simulation.startYearTick(15)
        handler.printMissedActionsAndHarvestEstimate(0)

        assertEquals(0, wheatPlant.currentHarvestEstimate, "Harvest should be lost.")
        assertNull(field.plant, "Plant should be removed.")
    }

    @Test
    fun `harvest lost at max tick for oat at 2 ticks later`() {
        val oatPlant = FieldPlant(
            type = PlantType.OAT,
            currentHarvestEstimate = PlantType.OAT.initialHarvestEstimate,
            dead = false
        )
        val field = fieldDefault.copy(plant = oatPlant)
        field.missedActions.add(ActionType.HARVESTING)
        tilesById[field.id] = field
        Simulation.startYearTick(18)
        handler.printMissedActionsAndHarvestEstimate(0)

        assertEquals(0, oatPlant.currentHarvestEstimate, "Harvest should be lost.")
        assertNull(field.plant, "Plant should be removed.")
    }

    @Test
    fun `CHERRY late harvest beyond MaxTick plus one becomes total loss (Static Setter)`() {
        val initialEstimate = 1000000
        // Total loss starts at MaxTick + 1 (Year Tick 15, 1st tick of August)
        val totalLossYearTick = 15
        val currentSimTick = 0

        // --- SETUP ---
        val tile = createPlantationTile(11, PlantType.CHERRY, initialEstimate)
        val plant = tile.plant!!
        tile.missedActions.add(ActionType.HARVESTING)

        //  CONTROL TIME: Force getYearTick() to return 15 (MaxTick + 1)
        Simulation.startYearTick(totalLossYearTick)

        // --- EXECUTION ---
        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(currentSimTick)

        // --- ASSERTIONS ---
        assertEquals(
            0,
            plant.currentHarvestEstimate,
            "Harvest should be 0g at MaxTick + 1 (Year Tick 15)."
        )
        assertNotNull(tile.plant, "Plant must still exist.")
    }

    @Test
    fun `APPLE late harvest at MaxTick applies 50 percent loss (Static Setter)`() {
        val initialEstimate = 1000000
        // Apple Max Harvest: Year Tick 19 (1st tick of October) [cite: 494, 1054]
        val maxHarvestYearTick = 19
        // 50% loss means 50% remains (0.5 factor)
        val damageFactor = 0.5
        val currentSimTick = 0

        // --- SETUP ---
        val tile = createPlantationTile(12, PlantType.APPLE, initialEstimate)
        val plant = tile.plant!!
        tile.missedActions.add(ActionType.HARVESTING)

        // CONTROL TIME: Force getYearTick() to return 19 (MaxTick)
        Simulation.startYearTick(maxHarvestYearTick)

        // --- EXECUTION ---
        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(currentSimTick)

        // --- ASSERTIONS ---
        val expected = (initialEstimate * damageFactor).toInt() // 500,000

        assertEquals(
            expected,
            plant.currentHarvestEstimate,
            "Harvest should be reduced to 50% at MaxTick (Year Tick 19)."
        )
        assertNotNull(tile.plant, "Plant must still exist.")
    }

    @Test
    fun `APPLE late harvest beyond MaxTick becomes total loss (Static Setter)`() {
        val initialEstimate = 1000000
        // Total loss starts at MaxTick + 1 (Year Tick 20)
        val totalLossYearTick = 20
        val currentSimTick = 0

        // --- SETUP ---
        val tile = createPlantationTile(13, PlantType.APPLE, initialEstimate)
        val plant = tile.plant!!
        tile.missedActions.add(ActionType.HARVESTING)

        //  CONTROL TIME: Force getYearTick() to return 20 (MaxTick + 1)
        Simulation.startYearTick(totalLossYearTick)

        // --- EXECUTION ---
        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(currentSimTick)

        // --- ASSERTIONS ---
        assertEquals(
            0,
            plant.currentHarvestEstimate,
            "Harvest should be 0g at MaxTick + 1 (Year Tick 20)."
        )
        assertNotNull(tile.plant, "Plant must still exist.")
    }

    @Test
    fun `ALMOND late harvest at MaxTick applies 10 percent loss (Static Setter)`() {
        val initialEstimate = 1000000
        // Almond Max Harvest: Year Tick 19 (1st tick of October)
        val maxHarvestYearTick = 19
        // 10% loss means 90% remains (0.9 factor)
        val damageFactor = 0.9
        val currentSimTick = 0

        // --- SETUP ---
        val tile = createPlantationTile(14, PlantType.ALMOND, initialEstimate)
        val plant = tile.plant!!
        tile.missedActions.add(ActionType.HARVESTING)

        // CONTROL TIME: Force getYearTick() to return 19 (MaxTick)
        Simulation.startYearTick(maxHarvestYearTick)

        // --- EXECUTION ---
        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(currentSimTick)

        // --- ASSERTIONS ---
        val expected = (initialEstimate * damageFactor).toInt() // 900,000

        assertEquals(
            expected,
            plant.currentHarvestEstimate,
            "Harvest should be reduced to 90% at MaxTick (Year Tick 19)."
        )
        assertNotNull(tile.plant, "Plant must still exist.")
    }

    @Test
    fun `ALMOND late harvest beyond MaxTick becomes total loss (Static Setter)`() {
        val initialEstimate = 1000000
        // Total loss starts at MaxTick + 1 (Year Tick 20)
        val totalLossYearTick = 20
        val currentSimTick = 0

        // --- SETUP ---
        val tile = createPlantationTile(15, PlantType.ALMOND, initialEstimate)
        val plant = tile.plant!!
        tile.missedActions.add(ActionType.HARVESTING)

        // CONTROL TIME: Force getYearTick() to return 20 (MaxTick + 1)
        Simulation.startYearTick(totalLossYearTick)

        // --- EXECUTION ---
        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(currentSimTick)

        // --- ASSERTIONS ---
        assertEquals(
            0,
            plant.currentHarvestEstimate,
            "Harvest should be 0g at MaxTick + 1 (Year Tick 20)."
        )
        assertNotNull(tile.plant, "Plant must still exist.")
    }

    @Test
    fun `GRAPE late harvest 1st penalty at MaxTick plus one (Static Setter)`() {
        val initialEstimate = 1000000
        // Grape Max Harvest: Year Tick 17
        val maxHarvestYearTick = 17
        // 5% loss means 95% remains (0.95 factor)
        val damageFactor = 0.95
        val latePenaltyYearTick = maxHarvestYearTick + 1 // Year Tick 18
        val currentSimTick = 0

        // --- SETUP ---
        val tile = createPlantationTile(16, PlantType.GRAPE, initialEstimate)
        val plant = tile.plant!!
        tile.missedActions.add(ActionType.HARVESTING)

        // CONTROL TIME: Force getYearTick() to return 18 (1st penalty tick)
        Simulation.startYearTick(latePenaltyYearTick)

        // --- EXECUTION ---
        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(currentSimTick)

        // --- ASSERTIONS ---
        val expected = (initialEstimate * damageFactor).toInt() // 950,000

        assertEquals(
            expected,
            plant.currentHarvestEstimate,
            "Harvest should be reduced by 5% (1st penalty tick)."
        )
        assertNotNull(tile.plant, "Plant must still exist.")
    }

    @Test
    fun `GRAPE harvest total loss at MaxTick plus four (Static Setter)`() {
        val initialEstimate = 1000000
        // Total loss starts at MaxTick + 4 (Year Tick 21)
        val totalLossYearTick = 21
        val currentSimTick = 0

        // --- SETUP ---
        val tile = createPlantationTile(18, PlantType.GRAPE, initialEstimate)
        val plant = tile.plant!!
        tile.missedActions.add(ActionType.HARVESTING)

        // CONTROL TIME: Force getYearTick() to return 21 (Total loss tick)
        Simulation.startYearTick(totalLossYearTick)

        // --- EXECUTION ---
        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(currentSimTick)

        // --- ASSERTIONS ---
        assertEquals(
            0,
            plant.currentHarvestEstimate,
            "Harvest should be 0g at MaxTick + 4 (Year Tick 21)."
        )
        assertNotNull(tile.plant, "Plant must still exist.")
    }

    @Test
    fun `POTATO harvest missed but total loss tick not reached (Static Setter)`() {
        val initialEstimate = 1000000
        val maxHarvestYearTick = 20

        // Test Year Tick 19 (MaxTick - 1). This is still inside the safe harvest window.
        val yearTickToTest = maxHarvestYearTick - 1 // Year Tick 19
        val currentSimTick = 0

        // --- SETUP ---
        val tile = createFieldTile(30, PlantType.POTATO, initialEstimate, 500, 1000, 130)
        val plant = (tile.plant ?: error("The plant should not be null for this test")) as FieldPlant
        tile.missedActions.add(ActionType.HARVESTING)

        // CONTROL TIME: Force getYearTick() to return 19
        Simulation.startYearTick(yearTickToTest)

        // --- EXECUTION ---
        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(currentSimTick)

        // --- VERIFICATION ---
        // At Year Tick 19, the logic should bypass the total loss 'if' block.
        assertEquals(
            initialEstimate,
            plant.currentHarvestEstimate,
            "Harvest should be unchanged at Year Tick 19."
        )
        assertNotNull(tile.plant, "Plant must still exist.")
    }

    @Test
    fun `OAT late sowing 1 tick late applies 20 percent penalty (Static Setter)`() {
        val initialEstimate = 1000000
        val maxSowYearTick = 6 // OAT Max Sowing: Year Tick 6
        val currentSimTick = 10 // Arbitrary Sim Tick, needs to match lastSowed
        val sowPenaltyFactor = 0.8 // Assuming Config.SOW_PENALITY = 0.8 (100% - 20%)

        // --- SETUP ---
        // Tile setup with neutral environmental conditions to isolate sowing damage
        val tile = createFieldTile(40, PlantType.OAT, initialEstimate, 300, 1000, 90)
        val plant = (tile.plant ?: error("The plant should not be null for this test")) as FieldPlant

        // Precondition 1: The sowing MUST have occurred in the current simulation tick.
        plant.lastSowed = currentSimTick

        // Precondition 2: Set the Year Tick to MaxTick + 1 (7)
        val yearTick1Late = maxSowYearTick + 1 // Year Tick 7
        Simulation.startYearTick(yearTick1Late)

        // --- EXECUTION ---
        // Running the handler executes calculateLateSowingDamage because lastSowed == tick
        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(currentSimTick)

        // --- ASSERTIONS ---
        val expected = (initialEstimate * sowPenaltyFactor).toInt() // 800,000

        assertEquals(
            expected,
            plant.currentHarvestEstimate,
            "Harvest should be reduced by 20% (1 tick late)."
        )
    }

    @Test
    fun `OAT late sowing 2 ticks late applies subsequent 20 percent penalty (Static Setter)`() {
        val initialEstimate = 1000000
        val maxSowYearTick = 6
        val currentSimTick = 11
        val sowPenaltyFactor = 0.8

        // --- SETUP ---
        val tile = createFieldTile(41, PlantType.OAT, initialEstimate, 300, 1000, 90)
        val plant = (tile.plant ?: error("The plant should not be null for this test")) as FieldPlant

        // Precondition 1: The sowing MUST have occurred in the current simulation tick.
        plant.lastSowed = currentSimTick

        // Precondition 2: Set the Year Tick to MaxTick + 2 (8)
        val yearTick2Late = maxSowYearTick + 2 // Year Tick 8
        Simulation.startYearTick(yearTick2Late)

        // --- EXECUTION ---
        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(currentSimTick)

        // --- ASSERTIONS ---
        // 1st Penalty: 1,000,000 * 0.8 = 800,000
        // 2nd Penalty (subsequent): 800,000 * 0.8 = 640,000
        val expected = (initialEstimate * sowPenaltyFactor * sowPenaltyFactor).toInt() // 640,000

        assertEquals(
            expected,
            plant.currentHarvestEstimate,
            "Harvest should be reduced by 36% (2 ticks late, applied subsequently)."
        )
    }

    @Test
    fun `missed WEEDING applies 10 percent damage when sowed past tick 0`() {
        val initialEstimate = 1200000
        val weedingDamageFactor = 0.9 // Assuming Config.WEEDING_DAMAGE = 0.9 (10% loss)
        val currentSimTick = 10

        // --- SETUP ---
        val tile = createFieldTile(
            id = 50,
            plantType = PlantType.OAT,
            harvestEstimate = initialEstimate,
            soilMoisture = 300, // Optimal for OAT
            sunlight = 90 // Optimal for OAT
        )
        val plant = (tile.plant ?: error("The plant should not be null for this test")) as FieldPlant

        // Precondition 1: Action is missed
        tile.missedActions.add(ActionType.WEEDING)

        // Precondition 2: lastSowed must be >= 1 to bypass the guard clause
        plant.lastSowed = 1

        // --- EXECUTION ---
        // Execute the handler flow. Since no time component affects WEEDING, we don't need the setter.
        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(currentSimTick)

        // --- ASSERTIONS ---
        val expected = (initialEstimate * weedingDamageFactor).toInt() // 1,080,000

        assertEquals(
            expected,
            plant.currentHarvestEstimate,
            "Harvest should be reduced by 10% due to missed WEEDING."
        )
    }
}
