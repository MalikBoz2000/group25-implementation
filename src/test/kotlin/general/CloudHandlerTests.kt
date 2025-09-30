package general

import de.unisaarland.cs.se.selab.core.Config
import de.unisaarland.cs.se.selab.enums.Direction
import de.unisaarland.cs.se.selab.enums.Shape
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.environment.Cloud
import de.unisaarland.cs.se.selab.handlers.CloudHandler
import de.unisaarland.cs.se.selab.tile.Coordinates
import de.unisaarland.cs.se.selab.tile.Tile
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import kotlin.test.assertNotEquals

class CloudHandlerTests {

    // Make the reference immutable, only mutate the map itself
    private val cloudsById: MutableMap<Int, Cloud> = mutableMapOf()
    private lateinit var cloudHandler: CloudHandler

    @BeforeEach
    fun setUp() {
        cloudsById.clear() // reset map for each test
        cloudHandler = CloudHandler(cloudsById)
    }

    private fun createTestTile(
        id: Int,
        category: TileCategory = TileCategory.MEADOW,
        coordinates: Coordinates,
        airflow: Direction? = null,
        soilMoisture: Int = 0,
        maxSoilMoisture: Int = 1000,
        sunlight: Int = 100
    ): Tile {
        return Tile(
            id = id,
            coordinates = coordinates,
            category = category,
            shape = Shape.SQUARE,
            airflowDirection = airflow,
            soilMoisture = soilMoisture,
            maxSoilMoisture = maxSoilMoisture,
            sunlight = sunlight
        )
    }

    // Move tests
    @Test
    fun `cloud moves in the direction of airflow`() {
        val tile23 = createTestTile(id = 23, TileCategory.FOREST, Coordinates(10, 4), airflow = Direction.NW)
        val tile22 = createTestTile(id = 22, TileCategory.FOREST, Coordinates(8, 4), airflow = Direction.W)

        val cloud = Cloud(3, tile23, 4000, 0, -1)
        cloudsById[3] = cloud

        cloudHandler.updateClouds()
        assertNotEquals(tile22, cloud.location)
    }

    @Test
    fun `cloud should not move as no airflow`() {
        val tile23 = createTestTile(id = 23, TileCategory.FOREST, Coordinates(10, 4))
        val tile22 = createTestTile(id = 22, TileCategory.FOREST, Coordinates(8, 4), airflow = Direction.W)
        tile23.neighbors[Direction.NW] = tile22

        val cloud = Cloud(3, tile23, 4000, 0, -1)
        cloudsById[3] = cloud

        cloudHandler.updateClouds()
        assertTrue(tile23 == cloud.location)
    }

    @Test
    fun `cloud stops moving after the 10-move limit`() {
        val finalTiles = (0..11).map { i ->
            createTestTile(
                id = i,
                coordinates = Coordinates(0, i + 2),
                airflow = if (i <= 10) Direction.N else null
            )
        }

        for (i in 0..10) {
            finalTiles[i].neighbors[Direction.N] = finalTiles[i + 1]
        }

        val startTile = finalTiles.first()
        val expectedEndTile = finalTiles[10]

        val cloud = Cloud(id = 1, location = startTile, waterAmount = 1000, duration = 0, maxDuration = -1)
        cloudsById[1] = cloud

        cloudHandler.updateClouds()

        assertEquals(expectedEndTile, cloud.location)
        assertEquals(10, cloud.moveCount)
    }

    @Test
    fun `cloud does not move when path is immediately blocked`() {
        val startTile = createTestTile(id = 1, coordinates = Coordinates(0, 0), airflow = Direction.N)
        val cloud = Cloud(id = 1, location = startTile, waterAmount = 1000, duration = 0, maxDuration = -1)
        cloudsById[1] = cloud

        cloudHandler.updateClouds()

        assertEquals(startTile, cloud.location)
    }

    @Test
    fun `cloud stops moving when hole in that direction`() {
        val tileB = createTestTile(id = 2, coordinates = Coordinates(1, 1), airflow = Direction.NW)
        val cloud = Cloud(id = 1, location = tileB, waterAmount = 1000, duration = 0, maxDuration = -1)
        cloudsById[1] = cloud

        cloudHandler.updateClouds()

        assertEquals(tileB, cloud.location)
    }

    @Test
    fun `cloud moves once and reduces sunlight on old tile`() {
        val tile1 = createTestTile(id = 1, coordinates = Coordinates(0, 0), airflow = Direction.E, sunlight = 100)
        val tile2 = createTestTile(id = 2, coordinates = Coordinates(1, 0), sunlight = 100)
        tile1.neighbors[Direction.E] = tile2

        val cloud = Cloud(id = 1, location = tile1, waterAmount = 4000, duration = 0, maxDuration = -1)
        cloudsById[1] = cloud

        cloudHandler.updateClouds()

        assertEquals(100 - Config.SUNLIGHT_AT_CLOUD_MOVE, tile1.sunlight)
        assertEquals(100 - Config.SUNLIGHT_AT_CLOUD_END, tile2.sunlight)
    }

    @Test
    fun `cloud reduces sunlight multiple times when moving several steps`() {
        val tile1 = createTestTile(1, coordinates = Coordinates(0, 0), airflow = Direction.E, sunlight = 100)
        val tile2 = createTestTile(2, coordinates = Coordinates(1, 0), airflow = Direction.E, sunlight = 100)
        val tile3 = createTestTile(3, coordinates = Coordinates(2, 0), sunlight = 100)
        tile1.neighbors[Direction.E] = tile2
        tile2.neighbors[Direction.E] = tile3

        val cloud = Cloud(id = 1, location = tile1, waterAmount = 4000, duration = 0, maxDuration = -1)
        cloudsById[1] = cloud

        cloudHandler.updateClouds()

        assertEquals(100 - Config.SUNLIGHT_AT_CLOUD_MOVE, tile1.sunlight)
        assertEquals(100 - Config.SUNLIGHT_AT_CLOUD_MOVE, tile2.sunlight)
        assertEquals(100 - Config.SUNLIGHT_AT_CLOUD_END, tile3.sunlight)
        assertEquals(tile3, cloud.location)
    }

    @Test
    fun `cloud dissipated this tick does not reduce sunlight at end`() {
        val start = createTestTile(1, coordinates = Coordinates(0, 0), airflow = Direction.E, sunlight = 100)
        val village = createTestTile(
            2,
            coordinates = Coordinates(1, 0),
            category = TileCategory.VILLAGE,
            sunlight = 100
        )
        start.neighbors[Direction.E] = village
        val cloud = Cloud(1, start, waterAmount = 4000, duration = 0, maxDuration = -1)
        cloudsById[1] = cloud

        cloudHandler.updateClouds()

        assertEquals(100, village.sunlight)
        assertTrue(!cloudsById.containsKey(1))
    }

    @Test
    fun `cloud stops after 10 moves and does not apply 11th`() {
        val tiles = (0..14).map { i ->
            createTestTile(
                i,
                coordinates = Coordinates(i, 0),
                airflow = if (i < 14) Direction.E else null,
                sunlight = 100
            )
        }
        for (i in 0 until 14) {
            tiles[i].neighbors[Direction.E] = tiles[i + 1]
        }

        val cloud = Cloud(1, location = tiles[0], waterAmount = 4000, duration = 0, maxDuration = -1)
        cloudsById[1] = cloud

        cloudHandler.updateClouds()

        assertEquals(tiles[10], cloud.location)
        assertEquals(10, cloud.moveCount)
    }

    // Rain conditional testing
    @Test
    fun `rain the whole water amount in cloud`() {
        val tile23 =
            createTestTile(
                id = 23,
                TileCategory.FOREST,
                Coordinates(10, 4),
                maxSoilMoisture = -1,
                soilMoisture = 0,
                airflow = Direction.W
            )
        val tile22 = createTestTile(
            id = 22,
            TileCategory.FOREST,
            Coordinates(8, 4),
            maxSoilMoisture = -1,
            soilMoisture = 0,
            airflow = Direction.W
        )
        tile23.neighbors[Direction.W] = tile22

        val cloud = Cloud(3, tile23, 7000, 0, -1)
        cloudsById[3] = cloud
        assertTrue(cloudsById.containsKey(cloud.id))

        cloudHandler.updateClouds()
        assertTrue(tile23.soilMoisture == 0)
        assertTrue(!cloudsById.containsKey(cloud.id))
    }

    @Test
    fun `rain possible on tile with soilMoisture lt maxSoilMoisture`() {
        val tile23 =
            createTestTile(
                id = 23,
                TileCategory.FIELD,
                Coordinates(10, 4),
                maxSoilMoisture = 2000,
                soilMoisture = 0,
                airflow = Direction.W
            )
        val tile22 =
            createTestTile(
                id = 22,
                TileCategory.FIELD,
                Coordinates(8, 4),
                maxSoilMoisture = 2000,
                soilMoisture = 0,
                airflow = Direction.W
            )
        tile23.neighbors[Direction.W] = tile22

        val cloud = Cloud(3, tile23, 7000, 0, -1)
        cloudsById[3] = cloud
        assertTrue(cloudsById.containsKey(cloud.id))

        cloudHandler.updateClouds()
        assertTrue(tile23.soilMoisture == 2000)
        assertTrue(cloudsById.containsKey(cloud.id))

        cloudHandler.updateClouds()
        assertTrue(tile22.soilMoisture == 2000)
        assertTrue(cloud.waterAmount == 3000)
    }

    @Test
    fun `Rain does not increase soil moisture`() {
        val tile23 =
            createTestTile(
                id = 23,
                TileCategory.FIELD,
                Coordinates(10, 4),
                maxSoilMoisture = 2000,
                soilMoisture = 0,
                airflow = Direction.W
            )
        val cloud = Cloud(3, tile23, 4999, 0, -1)
        cloudsById[3] = cloud
        cloudHandler.updateClouds()
        assertTrue(tile23.soilMoisture == 0)
    }

//    @Test
//    fun `multiple clouds should interact with sun and rain correctly in one tick`() {
//        // Arrange: Set up two independent paths, A->B and C->D.
//        // Path 1: Cloud 1 will move from A to B and rain.
//        val tileB = createTestTile(id = 2, coordinates = Coordinates(0, 0), airflow = null, soilMoisture = 500)
//        val tileA = createTestTile(id = 1, coordinates = Coordinates(0, 2), airflow = Direction.N)
//        tileA.neighbors[Direction.N] = tileB
//
//        // Path 2: Cloud 2 will move from C to D and will not rain.
//        val tileD = createTestTile(id = 4, coordinates = Coordinates(4, 6), airflow = null)
//        val tileC = createTestTile(id = 3, coordinates = Coordinates(4, 8), airflow = Direction.N)
//        tileC.neighbors[Direction.N] = tileD
//
//        // Cloud 1 is heavy enough to rain.
//        val cloud1 = Cloud(id = 1, location = tileA, waterAmount = 6000, duration = 0, maxDuration = -1)
//        // Cloud 2 is too light to rain.
//        val cloud2 = Cloud(id = 2, location = tileC, waterAmount = 4000, duration = 0, maxDuration = -1)
//
//        cloudsById[1] = cloud1
//        cloudsById[2] = cloud2
//
//        // Act
//        cloudHandler.updateClouds()
//        assertEquals(tileB, cloud1.location, "Cloud 1 should be on Tile B.")
//        assertEquals(4500, cloud1.waterAmount, "Cloud 1 should rain 1500L.")
//        assertEquals(tileD, cloud2.location, "Cloud 2 should be on Tile D.")
//        assertEquals(4000, cloud2.waterAmount, "Cloud 1 should rain 1500L.")
//
//        assertEquals(97, tileA.sunlight, "Traversed Tile A should lose 3 sunlight.")
//        assertEquals(50, tileB.sunlight, "Final position Tile B should lose 50 sunlight.")
//        assertEquals(97, tileC.sunlight, "Traversed Tile C should lose 3 sunlight.")
//        assertEquals(50, tileD.sunlight, "Final position Tile D should lose 50 sunlight.")
//        // Assert: Group all assertions to verify the complex final state
//    }

    @Test
    fun `cloud with duration 1 dissipates after exactly one tick`() {
        val start = createTestTile(1, coordinates = Coordinates(0, 0))
        val cloud = Cloud(1, start, waterAmount = 1000, duration = 0, maxDuration = 1)
        cloudsById[1] = cloud
        cloudHandler.updateClouds()
        assertFalse(cloudsById.containsKey(1))

        // gone on second tick
    }

    @Test
    fun `debug cloud merging step by step`() {
        // Setup tiles with proper connectivity
        val t1 = createTestTile(
            20,
            coordinates = Coordinates(6, 4),
            airflow = Direction.W,
            category = TileCategory.FOREST,
            soilMoisture = 1000,
            maxSoilMoisture = 1000
        )
        val t2 = createTestTile(
            18,
            coordinates = Coordinates(1, 0),
            category = TileCategory.PLANTATION,
            soilMoisture = 1000,
            maxSoilMoisture = 1000
        )
        t1.neighbors[Direction.W] = t2

        // Create clouds with consistent IDs
        val c1 = Cloud(3, t1, waterAmount = 4000, duration = 0, maxDuration = -1)
        val c2 = Cloud(5, t2, waterAmount = 2000, duration = 0, maxDuration = -1)

        // Store them with correct keys
        cloudsById[3] = c1
        cloudsById[5] = c2

        cloudHandler.updateClouds()

        // Assertions
        assertEquals(1, cloudsById.size, "Should have exactly 1 cloud after merging")
        val mergedCloud = cloudsById.values.first()
        assertEquals(6000, mergedCloud.waterAmount, "Water should be combined")
        assertEquals(t2, mergedCloud.location, "Should be on target tile")
    }

    @Test
    fun `cloud dissipates immediately when moving to village tile`() {
        val start = createTestTile(1, coordinates = Coordinates(0, 0), airflow = Direction.E)
        val village = createTestTile(2, coordinates = Coordinates(1, 0), category = TileCategory.VILLAGE)
        start.neighbors[Direction.E] = village

        val cloud = Cloud(1, start, waterAmount = 6000, duration = 0, maxDuration = -1)
        cloudsById[1] = cloud

        cloudHandler.updateClouds()
        assertFalse(cloudsById.containsKey(1)) // Should be dissipated
    }

    @Test
    fun `sunlight reduced correctly for traversed and final tiles`() {
        val a = createTestTile(1, coordinates = Coordinates(0, 0), airflow = Direction.E, sunlight = 100)
        val b = createTestTile(2, coordinates = Coordinates(1, 0), airflow = Direction.E, sunlight = 100)
        val c = createTestTile(3, coordinates = Coordinates(2, 0), sunlight = 100)
        a.neighbors[Direction.E] = b
        b.neighbors[Direction.E] = c

        val cloud = Cloud(1, a, waterAmount = 3000, duration = 0, maxDuration = -1)
        cloudsById[1] = cloud

        cloudHandler.updateClouds()

        assertEquals(97, a.sunlight) // -3
        assertEquals(97, b.sunlight) // -3
        assertEquals(50, c.sunlight) // -50
    }

    @Test
    fun `cloud rains exactly needed to fill soil and continues`() {
        val field = createTestTile(
            1,
            category = TileCategory.FIELD,
            coordinates = Coordinates(0, 0),
            maxSoilMoisture = 2000,
            soilMoisture = 1500
        )
        val cloud = Cloud(1, field, waterAmount = 5000, duration = 0, maxDuration = -1)
        cloudsById[1] = cloud

        cloudHandler.updateClouds()

        assertEquals(2000, field.soilMoisture) // filled to max
        assertEquals(4500, cloud.waterAmount) // leftover water remains
        assertTrue(cloudsById.containsKey(1)) // cloud survives
    }

    @Test
    fun `merge chooses finite duration when one cloud is unlimited (original -1)`() {
        // Setup tiles with proper connectivity
        val t1 = createTestTile(
            20,
            coordinates = Coordinates(6, 4),
            airflow = Direction.W,
            category = TileCategory.FOREST,
            soilMoisture = 1000,
            maxSoilMoisture = 1000
        )
        val t2 = createTestTile(
            18,
            coordinates = Coordinates(1, 0),
            category = TileCategory.PLANTATION,
            soilMoisture = 1000,
            maxSoilMoisture = 1000
        )
        t1.neighbors[Direction.W] = t2

        // Create clouds with consistent IDs
        val c1 = Cloud(3, t1, waterAmount = 4000, duration = 0, maxDuration = -1)
        val c2 = Cloud(5, t2, waterAmount = 2000, duration = 0, maxDuration = 3)

        // Store them with correct keys
        cloudsById[3] = c1
        cloudsById[5] = c2

        cloudHandler.updateClouds()

        // Assertions
        assertEquals(1, cloudsById.size, "Should have exactly 1 cloud after merging")
        val mergedCloud = cloudsById.values.first()
        assertEquals(6000, mergedCloud.waterAmount, "Water should be combined")
        assertEquals(t2, mergedCloud.location, "Should be on target tile")
        assertTrue(mergedCloud.maxDuration == 3)
    }

    @Test
    fun `merge chooses minimum duration when both clouds are finite`() {
        // Setup tiles with proper connectivity
        val t1 = createTestTile(
            20,
            coordinates = Coordinates(6, 4),
            airflow = Direction.W,
            category = TileCategory.FOREST,
            soilMoisture = 1000,
            maxSoilMoisture = 1000
        )
        val t2 = createTestTile(
            18,
            coordinates = Coordinates(1, 0),
            category = TileCategory.PLANTATION,
            soilMoisture = 1000,
            maxSoilMoisture = 1000
        )
        t1.neighbors[Direction.W] = t2

        // Create clouds with consistent IDs
        val c1 = Cloud(3, t1, waterAmount = 4000, duration = 0, maxDuration = 3)
        val c2 = Cloud(5, t2, waterAmount = 2000, duration = 0, maxDuration = 5)

        // Store them with correct keys
        cloudsById[3] = c1
        cloudsById[5] = c2

        cloudHandler.updateClouds()

        // Assertions
        assertEquals(1, cloudsById.size, "Should have exactly 1 cloud after merging")
        val mergedCloud = cloudsById.values.first()
        assertEquals(6000, mergedCloud.waterAmount, "Water should be combined")
        assertEquals(t2, mergedCloud.location, "Should be on target tile")
        assertTrue(mergedCloud.maxDuration == 3)
    }
}
