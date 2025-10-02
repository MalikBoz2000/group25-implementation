package handler

import de.unisaarland.cs.se.selab.core.Simulation
import de.unisaarland.cs.se.selab.enums.PlantType
import de.unisaarland.cs.se.selab.enums.Shape
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.handlers.EnvironmentHandler
import de.unisaarland.cs.se.selab.parser.SimulationData
import de.unisaarland.cs.se.selab.tile.Plant
import de.unisaarland.cs.se.selab.tile.PlantationPlant
import de.unisaarland.cs.se.selab.tile.Tile
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.kotlin.whenever
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * This class contains Plantation reset tests, interaction of moisture reduction and presence of plants.
 */
class EnvironmentTests {
    private lateinit var simulation: Simulation

    val baseTile = Tile(
        id = 0,
        coordinates = mock(),
        category = TileCategory.FIELD,
        soilMoisture = 150,
        maxSoilMoisture = 200,
        shape = Shape.OCTAGONAL,
    )

    val plantationDefault = Tile(
        id = 0,
        coordinates = mock(),
        category = TileCategory.PLANTATION,
        soilMoisture = 150,
        maxSoilMoisture = 200,
        shape = Shape.OCTAGONAL
    )

    @Test
    fun `reset plantation test`() {
        val mockPlantType = mock<PlantType>().apply {
            whenever(initialHarvestEstimate).thenReturn(100000)
        }
        val mockPlant = PlantationPlant(
            type = mockPlantType,
            currentHarvestEstimate = 50,
            dead = false
        )
        val plantation = plantationDefault.copy(plant = mockPlant)
        val handler = EnvironmentHandler(mutableMapOf(0 to plantation))
        val data = SimulationData()
        simulation = Simulation(data, maxTicks = 10, startYearTick = 21)
        handler.resetPlantationHarvest()

        assertEquals(100000, plantation.plant?.currentHarvestEstimate ?: 0)
    }

    @Test
    fun `reset plantation test not november`() {
        val mockPlantType = mock<PlantType>().apply {
            whenever(initialHarvestEstimate).thenReturn(100000)
        }
        val mockPlant = PlantationPlant(
            type = mockPlantType,
            currentHarvestEstimate = 50,
            dead = false
        )
        val plantation = plantationDefault.copy(plant = mockPlant)
        val handler = EnvironmentHandler(mutableMapOf(0 to plantation))
        val data = SimulationData()
        simulation = Simulation(data, maxTicks = 10, startYearTick = 20)
        handler.resetPlantationHarvest()

        assertEquals(50, plantation.plant?.currentHarvestEstimate ?: 0)
    }

    @Test
    fun `reset plantation test on disabled plantation by drought`() {
        val mockPlantType = mock<PlantType>().apply {
            whenever(initialHarvestEstimate).thenReturn(100000)
        }
        val mockPlant = PlantationPlant(
            type = mockPlantType,
            currentHarvestEstimate = 0,
            dead = false,
            disabled = true
        )
        val plantation = plantationDefault.copy(plant = mockPlant)
        val handler = EnvironmentHandler(mutableMapOf(0 to plantation))
        val data = SimulationData()
        simulation = Simulation(data, maxTicks = 10, startYearTick = 21)
        handler.resetPlantationHarvest()

        assertEquals(0, plantation.plant?.currentHarvestEstimate ?: 0)
    }

    @Test
    fun `reset plantation test died by moisture reduction`() {
        val mockPlantType = mock<PlantType>().apply {
            whenever(initialHarvestEstimate).thenReturn(100000)
        }
        val mockPlant = PlantationPlant(
            type = mockPlantType,
            currentHarvestEstimate = 0,
            dead = true
        )
        val plantation = plantationDefault.copy(plant = mockPlant)
        val handler = EnvironmentHandler(mutableMapOf(0 to plantation))
        val data = SimulationData()
        simulation = Simulation(data, maxTicks = 10, startYearTick = 21)
        handler.resetPlantationHarvest()

        assertEquals(100000, plantation.plant?.currentHarvestEstimate ?: 0)
    }

    @Test
    fun `reset plantation test on multiple plantations`() {
        val applePlant = PlantationPlant(type = PlantType.APPLE, currentHarvestEstimate = 0, dead = false)
        val grapePlant = PlantationPlant(type = PlantType.GRAPE, currentHarvestEstimate = 0, dead = false)
        val cherryPlant = PlantationPlant(type = PlantType.CHERRY, currentHarvestEstimate = 0, dead = false)
        val almondPlant = PlantationPlant(type = PlantType.ALMOND, currentHarvestEstimate = 0, dead = false)

        val plantation1 = plantationDefault.copy(plant = applePlant)
        val plantation2 = plantationDefault.copy(plant = grapePlant)
        val plantation3 = plantationDefault.copy(plant = cherryPlant)
        val plantation4 = plantationDefault.copy(plant = almondPlant)

        val plantationMap = mutableMapOf(1 to plantation1, 2 to plantation2, 3 to plantation3, 4 to plantation4)
        val handler = EnvironmentHandler(
            mutableMapOf(
                1 to plantation1,
                2 to plantation2,
                3 to plantation3,
                4 to plantation4
            )
        )
        val initialHarvestMap = mutableMapOf(1 to 1700000, 2 to 1200000, 3 to 1200000, 4 to 800000)

        val data = SimulationData()
        simulation = Simulation(data, maxTicks = 10, startYearTick = 21)
        handler.resetPlantationHarvest()

        for (i in 1..4) {
            assertEquals(initialHarvestMap[i], plantationMap[i]?.plant?.currentHarvestEstimate ?: 0)
        }
    }

    @Test
    fun `reduceMoisture reduces 100 when field growing`() {
        val mockPlantType = mock<PlantType>().apply {
            whenever(requiredMoisture).thenReturn(80)
        }
        val mockPlant = mock<Plant>().apply {
            whenever(currentHarvestEstimate).thenReturn(50)
            whenever(type).thenReturn(mockPlantType)
        }

        val tile = baseTile.copy(plant = mockPlant)
        val handler = EnvironmentHandler(mutableMapOf(0 to tile))
        handler.reduceMoistureAll()

        assertEquals(50, tile.soilMoisture)
    }

    @Test
    fun `reduceMoisture reduces 100 when plantation growing`() {
        val mockPlantType = mock<PlantType>().apply {
            whenever(requiredMoisture).thenReturn(80)
        }
        val mockPlant = mock<Plant>().apply {
            whenever(currentHarvestEstimate).thenReturn(50)
            whenever(type).thenReturn(mockPlantType)
        }

        val tile = baseTile.copy(plant = mockPlant, category = TileCategory.PLANTATION)
        val handler = EnvironmentHandler(mutableMapOf(0 to tile))
        handler.reduceMoistureAll()

        assertEquals(50, tile.soilMoisture)
    }

    @Test
    fun `reduceMoisture does not go below zero`() {
        val tile = baseTile.copy(soilMoisture = 50)

        val handler = EnvironmentHandler(mutableMapOf(0 to tile))
        handler.reduceMoistureAll()

        assertEquals(0, tile.soilMoisture)
    }

    @Test
    fun `reduceMoisture reduces to exactly 0`() {
        val tile = baseTile.copy(soilMoisture = 70)

        val handler = EnvironmentHandler(mutableMapOf(0 to tile))
        handler.reduceMoistureAll()

        assertEquals(0, tile.soilMoisture)
    }

    @Test
    fun `reduceMoisture counts low moisture when below requirement`() {
        val mockPlantType = mock<PlantType>().apply {
            whenever(requiredMoisture).thenReturn(80)
        }
        val mockPlant = mock<Plant>().apply {
            whenever(currentHarvestEstimate).thenReturn(50)
            whenever(type).thenReturn(mockPlantType)
        }
        val tile = baseTile.copy(plant = mockPlant)

        val handler = EnvironmentHandler(mutableMapOf(0 to tile))
        handler.reduceMoistureAll()

        assertTrue(tile.soilMoisture < mockPlantType.requiredMoisture)
    }

    @Test
    fun `reduceMoisture reduces 70 when no plant in field`() {
        val tile = baseTile.copy(soilMoisture = 80)
        val handler = EnvironmentHandler(mutableMapOf(0 to tile))
        handler.reduceMoistureAll()

        assertEquals(10, tile.soilMoisture)
    }

    @Test
    fun `reduceMoisture reduces 70 when no plant in plantation`() {
        val tile = baseTile.copy(soilMoisture = 80, category = TileCategory.PLANTATION)
        val handler = EnvironmentHandler(mutableMapOf(0 to tile))
        handler.reduceMoistureAll()

        assertEquals(10, tile.soilMoisture)
    }

    @Test
    fun `reduceMoisture does no reduce on village tiles`() {
        val tile = baseTile.copy(category = TileCategory.VILLAGE)
        val handler = EnvironmentHandler(mutableMapOf(0 to tile))
        handler.reduceMoistureAll()

        assertEquals(150, tile.soilMoisture)
    }

    @Test
    fun `reduceMoisture reduction in multiple tiles`() {
        val tile0 = baseTile.copy(category = TileCategory.FOREST)
        val tile1 = baseTile.copy(id = 1, category = TileCategory.FIELD)

        val mockPlantType = mock<PlantType>().apply {
            whenever(requiredMoisture).thenReturn(80)
        }
        val mockPlant = mock<Plant>().apply {
            whenever(currentHarvestEstimate).thenReturn(50)
            whenever(type).thenReturn(mockPlantType)
        }
        val tile2 = baseTile.copy(id = 2, category = TileCategory.PLANTATION, plant = mockPlant)
        val handler = EnvironmentHandler(mutableMapOf(0 to tile0, 1 to tile1, 2 to tile2))
        handler.reduceMoistureAll()

        assertEquals(150, tile0.soilMoisture)
        assertEquals(80, tile1.soilMoisture)
        assertEquals(50, tile2.soilMoisture)
    }

    @Test
    fun `reduceMoisture does not count moisture exactly equal to required`() {
        val mockPlantType = mock<PlantType>().apply {
            whenever(requiredMoisture).thenReturn(50)
        }
        val mockPlant = mock<Plant>().apply {
            whenever(currentHarvestEstimate).thenReturn(50)
            whenever(type).thenReturn(mockPlantType)
        }
        val tile = baseTile.copy(plant = mockPlant)

        val handler = EnvironmentHandler(mutableMapOf(0 to tile))
        handler.reduceMoistureAll()

        assertEquals(50, tile.soilMoisture)
        assertFalse(tile.soilMoisture < mockPlantType.requiredMoisture)
    }
}
