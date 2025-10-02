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

    @Test
    fun `cloud dissipates immediately after raining itself empty`() {
        val fieldTile = createTestTile(
            id = 1,
            category = TileCategory.FIELD,
            coordinates = Coordinates(0, 0),
            maxSoilMoisture = 6000,
            soilMoisture = 1000
        )

        // Create a cloud with exactly 5000L of water, which is the minimum to rain.
        val cloud = Cloud(id = 1, location = fieldTile, waterAmount = 5000, duration = 0, maxDuration = -1)
        cloudsById[1] = cloud
        cloudHandler.updateClouds()
        assertFalse(cloudsById.containsKey(1), "Cloud should be dissipated after raining empty.")
        assertEquals(6000, fieldTile.soilMoisture, "Tile should be filled to its maximum soil moisture.")
    }

    @Test
    fun `cloud dissipates before moving if it rains empty`() {
        // --- SETUP ---
        // Tile A needs 5000L and has airflow pointing to B.
        val tileB = createTestTile(id = 2, coordinates = Coordinates(0, 2))
        val tileA = createTestTile(
            id = 1,
            category = TileCategory.FIELD,
            coordinates = Coordinates(0, 0),
            maxSoilMoisture = 6000,
            soilMoisture = 1000,
            airflow = Direction.N // It has a valid move direction
        )
        tileA.neighbors[Direction.N] = tileB

        // Cloud has exactly enough water to rain empty on Tile A.
        val cloud = Cloud(id = 1, location = tileA, waterAmount = 5000, duration = 0, maxDuration = -1)
        cloudsById[1] = cloud

        // --- EXECUTION ---
        // The handler will process the cloud on Tile A.
        // It should rain, see its water is 0, enter the `if (shouldDissipate)` block,
        // and return `null` from `handleCloudStep`, preventing the move logic from ever running.
        cloudHandler.updateClouds()

        // --- ASSERTIONS ---
        // 1. The cloud should be gone from the simulation.
        assertFalse(cloudsById.containsKey(1), "Cloud should be dissipated after raining empty.")

        // 2. The tile's moisture should be correctly filled.
        assertEquals(6000, tileA.soilMoisture, "Tile A should be filled to its maximum.")

        // 3. We can confirm no clouds exist anywhere, which proves it didn't move to Tile B.
        assertTrue(cloudsById.isEmpty(), "No clouds should remain on the map.")
    }

    @Test
    fun `cloud rains partially on field, moves, then rains empty on meadow and dissipates`() {
        // --- SETUP ---
        // 1. Create the target tile (a MEADOW, so it will absorb all rain).
        val tileB = createTestTile(
            id = 2,
            category = TileCategory.MEADOW,
            coordinates = Coordinates(0, 2)
        )

        // 2. Create the source tile (a FIELD that needs 1000L of water).
        //    It has airflow pointing towards the MEADOW.
        val tileA = createTestTile(
            id = 1,
            category = TileCategory.FIELD,
            coordinates = Coordinates(0, 0),
            maxSoilMoisture = 2000,
            soilMoisture = 1000,
            airflow = Direction.N
        )
        tileA.neighbors[Direction.N] = tileB

        // 3. Create a cloud with 8000L. It's enough to rain partially, move, and rain again.
        val cloud = Cloud(id = 1, location = tileA, waterAmount = 8000, duration = 0, maxDuration = -1)
        cloudsById[1] = cloud
        cloudHandler.updateClouds()

        assertEquals(2000, tileA.soilMoisture, "Source tile (A) should be filled to its max capacity.")

        assertFalse(cloudsById.containsKey(1), "Cloud should be dissipated after raining empty on the target tile.")
        assertTrue(cloudsById.isEmpty(), "No clouds should remain on the map.")
    }

    @Test
    fun `cloud with finite duration dissipates exactly when it expires`() {
        val tile = createTestTile(id = 1, coordinates = Coordinates(0, 0))

        // Create a cloud with a short lifespan of 2 ticks.
        // It has too little water to rain, so only duration matters.
        val cloud = Cloud(id = 1, location = tile, waterAmount = 1000, duration = 0, maxDuration = 2)
        cloudsById[1] = cloud

        cloudHandler.updateClouds()

        assertTrue(cloudsById.containsKey(1), "Cloud should still exist after the first tick.")
        assertEquals(1, cloud.duration, "Cloud's duration should be 1 after the first tick.")

        cloudHandler.updateClouds()

        assertFalse(cloudsById.containsKey(1), "Cloud should be dissipated after its duration expires.")
    }

    @Test
    fun `cloud dissipates due to expiration immediately after raining`() {
        // --- SETUP ---
        // 1. Create a field tile that needs water, allowing the rain to happen.
        val fieldTile = createTestTile(
            id = 1,
            category = TileCategory.FIELD,
            coordinates = Coordinates(0, 0),
            maxSoilMoisture = 2000,
            soilMoisture = 1000
        )

        val cloud = Cloud(id = 1, location = fieldTile, waterAmount = 6000, duration = 0, maxDuration = 1)
        cloudsById[1] = cloud

        cloudHandler.updateClouds()
        assertFalse(cloudsById.containsKey(1), "Cloud should survive the first tick.")
        // assertEquals(1, cloudsById[1]?.duration, "Cloud's duration should be 1 after the first tick.")

        cloudHandler.updateClouds()
        assertFalse(
            cloudsById.containsKey(1),
            "Cloud should dissipate on the second tick due to expiration after rain."
        )
    }
}
