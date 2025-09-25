package general

import de.unisaarland.cs.se.selab.enums.Direction
import de.unisaarland.cs.se.selab.enums.PlantType
import de.unisaarland.cs.se.selab.enums.Shape
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.handlers.EnvironmentHandler
import de.unisaarland.cs.se.selab.tile.Coordinates
import de.unisaarland.cs.se.selab.tile.Plant
import de.unisaarland.cs.se.selab.tile.Tile
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class EnvironmentTests {
    // Make the reference immutable, only mutate the map itself
    private val tilesById: MutableMap<Int, Tile> = mutableMapOf()
    private lateinit var environmentHandler: EnvironmentHandler

    val baseField = createTestTile(
        id = 0,
        TileCategory.FIELD,
        Coordinates(4, 4),
        plant = null,
        possiblePlants = setOf(PlantType.OAT, PlantType.WHEAT),
        soilMoisture = 0
    )

    val basePlantation =
        createTestTile(
            id = 2,
            TileCategory.PLANTATION,
            Coordinates(0, 2),
            plant = null,
            possiblePlants = null,
            soilMoisture = 0
        )

    @BeforeEach
    fun setUp() {
        tilesById.clear() // reset map for each test
        environmentHandler = EnvironmentHandler(tilesById)
    }

    private fun createTestTile(
        id: Int,
        category: TileCategory,
        coordinates: Coordinates,
        airflow: Direction? = null,
        soilMoisture: Int = 0,
        maxSoilMoisture: Int = 1000,
        sunlight: Int = 100,
        plant: Plant?,
        possiblePlants: Set<PlantType>? = emptySet()
    ): Tile {
        return Tile(
            id = id,
            coordinates = coordinates,
            category = category,
            shape = Shape.SQUARE,
            airflowDirection = airflow,
            soilMoisture = soilMoisture,
            maxSoilMoisture = maxSoilMoisture,
            sunlight = sunlight,
            plant = plant,
            possiblePlants = possiblePlants
        )
    }

    // moisture tests
    @Test
    fun `moisture is reduced by 100 when plant is growing on field`() {
        val moistureBefore = 500
        val expectedReduction = 100
        val plant = Plant(type = PlantType.POTATO, currentHarvestEstimate = 700)
        val tile23 =
            createTestTile(
                id = 23,
                TileCategory.FIELD,
                Coordinates(10, 4),
                plant = plant,
                possiblePlants = setOf(PlantType.POTATO),
                soilMoisture = moistureBefore
            )
        tilesById[23] = tile23
        environmentHandler.reduceMoistureAll()
        val expectedMoisture = moistureBefore - expectedReduction
        assertEquals(expectedMoisture, tile23.soilMoisture)
    }

    @Test
    fun `moisture is reduced by 100 when plant is growing on plantation`() {
        val moistureBefore = 500
        val expectedReduction = 100
        val plant = Plant(type = PlantType.APPLE, currentHarvestEstimate = 700)
        val tile23 =
            createTestTile(
                id = 23,
                TileCategory.PLANTATION,
                Coordinates(10, 4),
                plant = plant,
                possiblePlants = setOf(PlantType.APPLE),
                soilMoisture = moistureBefore
            )
        tilesById[23] = tile23
        environmentHandler.reduceMoistureAll()
        val expectedMoisture = moistureBefore - expectedReduction
        assertEquals(expectedMoisture, tile23.soilMoisture)
    }

    @Test
    fun `moisture is reduced by 70 when no plant is growing on plantation`() {
        val moistureBefore = 400
        val expectedReduction = 70
        val tile1 =
            createTestTile(
                id = 1,
                TileCategory.PLANTATION,
                Coordinates(10, 4),
                plant = null,
                soilMoisture = moistureBefore
            )
        tilesById[1] = tile1
        environmentHandler.reduceMoistureAll()
        val expectedMoisture = moistureBefore - expectedReduction
        assertEquals(expectedMoisture, tile1.soilMoisture)
    }

    @Test
    fun `moisture is reduced by 70 when no plant is growing on field`() {
        val moistureBefore = 400
        val expectedReduction = 70
        val tile2 =
            createTestTile(
                id = 2,
                TileCategory.FIELD,
                Coordinates(10, 4),
                plant = null,
                soilMoisture = moistureBefore
            )
        tilesById[2] = tile2
        environmentHandler.reduceMoistureAll()
        val expectedMoisture = moistureBefore - expectedReduction
        assertEquals(expectedMoisture, tile2.soilMoisture)
    }

    @Test
    fun `moisture is reduced by 70 when harvest estimate is 0`() {
        val plant = Plant(type = PlantType.PUMPKIN, currentHarvestEstimate = 0)
        val moistureBefore = 400
        val expectedReduction = 70
        val tile2 =
            createTestTile(
                id = 2,
                TileCategory.FIELD,
                Coordinates(10, 4),
                plant = plant,
                possiblePlants = setOf(PlantType.PUMPKIN),
                soilMoisture = moistureBefore
            )
        tilesById[2] = tile2
        environmentHandler.reduceMoistureAll()
        val expectedMoisture = moistureBefore - expectedReduction
        assertEquals(expectedMoisture, tile2.soilMoisture)
    }

    @Test
    fun `moisture level doesn't go below zero with plant`() {
        val moistureBefore = 50
        val plant = Plant(type = PlantType.APPLE, currentHarvestEstimate = 700)
        val tile3 =
            createTestTile(
                id = 3,
                TileCategory.PLANTATION,
                Coordinates(10, 4),
                plant = plant,
                possiblePlants = setOf(PlantType.APPLE),
                soilMoisture = moistureBefore
            )
        tilesById[3] = tile3
        environmentHandler.reduceMoistureAll()
        val expectedMoisture = 0
        assertEquals(expectedMoisture, tile3.soilMoisture)
    }

    @Test
    fun `moisture level doesn't go below zero without plant`() {
        val moistureBefore = 40
        val tile3 =
            createTestTile(
                id = 3,
                TileCategory.FIELD,
                Coordinates(10, 4),
                plant = null,
                possiblePlants = setOf(PlantType.PUMPKIN),
                soilMoisture = moistureBefore
            )
        tilesById[3] = tile3
        environmentHandler.reduceMoistureAll()
        val expectedMoisture = 0
        assertEquals(expectedMoisture, tile3.soilMoisture)
    }

    @Test
    fun `moisture level isn't changed on forest`() {
        val moistureBefore = 100
        val tile3 =
            createTestTile(
                id = 3,
                TileCategory.FOREST,
                Coordinates(10, 4),
                plant = null,
                soilMoisture = moistureBefore
            )
        environmentHandler.reduceMoistureAll()
        tilesById[3] = tile3
        assertEquals(moistureBefore, tile3.soilMoisture)
    }

    @Test
    fun `moisture level reduction for many tiles`() {
        val oat = Plant(type = PlantType.OAT, currentHarvestEstimate = 700)
        val moistures = listOf(200, 20, 75, 55, 71)
        val field0 =
            baseField.copy(
                plant = oat,
                possiblePlants = setOf(PlantType.OAT, PlantType.WHEAT),
                soilMoisture = moistures[0]
            )
        val plantation1 =
            basePlantation.copy(id = 1, soilMoisture = moistures[1])
        val village2 =
            createTestTile(
                id = 2,
                TileCategory.VILLAGE,
                Coordinates(2, 2),
                plant = null,
                soilMoisture = moistures[2]
            )
        val road3 =
            createTestTile(
                id = 3,
                TileCategory.ROAD,
                Coordinates(6, 2),
                plant = null,
                soilMoisture = moistures[3]
            )
        val emptyField4 =
            createTestTile(
                id = 4,
                TileCategory.FIELD,
                Coordinates(20, 2),
                plant = null,
                possiblePlants = setOf(PlantType.POTATO, PlantType.WHEAT),
                soilMoisture = moistures[4]
            )
        tilesById.putAll(
            mapOf(
                0 to field0,
                1 to plantation1,
                2 to village2,
                3 to road3,
                4 to emptyField4
            )
        )
        environmentHandler.reduceMoistureAll()
        val expectedMoistures = listOf(100, 0, 75, 55, 1)
        for (i in 0..4) {
            val expectedMoisture = expectedMoistures[i]
            val tile = tilesById[i]
            assertEquals(
                expectedMoisture,
                tile?.soilMoisture,
                "Wrong result for tile of category ${tile?.category} that grows ${tile?.plant?.type ?: "nothing"}"
            )
        }
    }
}
