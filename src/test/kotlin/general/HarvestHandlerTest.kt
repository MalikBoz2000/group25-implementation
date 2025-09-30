package general

import de.unisaarland.cs.se.selab.core.Config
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
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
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

        plant.lastSowed = 11
        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(11)

        assertEquals(1000000, plant.currentHarvestEstimate)
    }

    @Test
    fun `sunlight damage only - potato with excess sunlight and neutral conditions`() {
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

//    @Test
//    fun `missed weeding only - oat with neutral conditions`() {
//        val tile = createFieldTile(
//            id = 5,
//            plantType = PlantType.OAT,
//            harvestEstimate = 1200000,
//            soilMoisture = 300,
//            sunlight = 90
//        )
//
//        tile.missedActions.add(ActionType.WEEDING)
//
//        handler.recordPreviousHarvest(listOf(tile))
//        handler.printMissedActionsAndHarvestEstimate(10)
//
//        assertEquals(1080000, tile.plant?.currentHarvestEstimate)
//    }

    /* @Test
    fun `potato with late sowing and sunlight damage applies in correct order`() {
        val tile = createFieldTile(
            id = 6,
            plantType = PlantType.POTATO,
            harvestEstimate = 1000000,
            soilMoisture = 500,
            sunlight = 155
        )
        val plant = tile.plant as? FieldPlant ?: error("Expected FieldPlant")

        plant.lastSowed = 11
        handler.recordPreviousHarvest(listOf(tile))
        handler.printMissedActionsAndHarvestEstimate(11)

        assertEquals(720000, plant.currentHarvestEstimate)
    } */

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

        assertEquals(1349900, tile.plant?.currentHarvestEstimate)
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
        // assertTrue(tile.fallowUntil == 19)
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
}
