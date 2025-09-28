package handler

import de.unisaarland.cs.se.selab.enums.PlantType
import de.unisaarland.cs.se.selab.enums.Shape
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.handlers.EnvironmentHandler
import de.unisaarland.cs.se.selab.tile.Plant
import de.unisaarland.cs.se.selab.tile.Tile
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.kotlin.whenever
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class EnvironmentTests {

    val baseTile = Tile(
        id = 0,
        coordinates = mock(),
        category = TileCategory.FIELD,
        soilMoisture = 150,
        maxSoilMoisture = 200,
        shape = Shape.SQUARE,
    )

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

//    @Test
//    fun `reduceMoisture reduces by 70 when harvestEstimate is 0`() {
//        val mockPlantType = mock<PlantType>().apply {
//            whenever(requiredMoisture).thenReturn(80)
//        }
//        val mockPlant = mock<Plant>().apply {
//            whenever(currentHarvestEstimate).thenReturn(0)
//            whenever(type).thenReturn(mockPlantType)
//        }
//        val tile = baseTile.copy(plant = mockPlant)
//
//        val handler = EnvironmentHandler(mutableMapOf(0 to tile))
//        handler.reduceMoistureAll()
//
//        assertEquals(80, tile.soilMoisture)
//    }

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
