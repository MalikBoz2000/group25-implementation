package cloudtests

import de.unisaarland.cs.se.selab.enums.Direction
import de.unisaarland.cs.se.selab.enums.PlantType
import de.unisaarland.cs.se.selab.enums.Shape
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.environment.Cloud
import de.unisaarland.cs.se.selab.handlers.CloudHandler
import de.unisaarland.cs.se.selab.tile.Coordinates
import de.unisaarland.cs.se.selab.tile.Tile
import org.junit.jupiter.api.Nested
import kotlin.test.Test
import kotlin.test.assertTrue

class CloudHandlerTests {

    @Nested
    inner class CloudHandlerUnitTests {
        @Test
        fun cloudShouldRainAboveThreshold() {
            val tile = Tile(
                id = 42,
                coordinates = Coordinates(2, 4),
                category = TileCategory.FIELD, // Example: a FIELD tile
                soilMoisture = 800, // current soil moisture
                maxSoilMoisture = 1000, // capacity
                sunlight = 90, // hours this tick
                farmId = 1, // owned by farm 1
                missedActions = mutableListOf(),
                incidentsApplied = mutableListOf(),
                airflowDirection = Direction.NE,
                plant = null, // no plant currently growing
                possiblePlants = setOf(PlantType.POTATO, PlantType.WHEAT),
                shed = false, // only FARMSTEAD tiles may have sheds
                shape = Shape.OCTAGONAL,
                neighbors = mutableMapOf(), // can be filled later
                fallowUntil = -1
            )

            val cloud =
                Cloud(id = 0, location = tile, waterAmount = 6000, duration = 0, maxDuration = -1, moveCount = 0)
            val handler = CloudHandler(mutableMapOf(cloud.id to cloud))

            handler.updateClouds()

            assertTrue(tile.soilMoisture > 0)
            assertTrue(cloud.waterAmount < 6000)
        }
    }
}
