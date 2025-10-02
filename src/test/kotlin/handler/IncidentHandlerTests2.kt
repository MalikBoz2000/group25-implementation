package handler

import de.unisaarland.cs.se.selab.enums.ActionType
import de.unisaarland.cs.se.selab.enums.IncidentType
import de.unisaarland.cs.se.selab.enums.PlantType
import de.unisaarland.cs.se.selab.enums.Shape
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.environment.Cloud
import de.unisaarland.cs.se.selab.environment.incident.AnimalAttack
import de.unisaarland.cs.se.selab.environment.incident.CloudCreation
import de.unisaarland.cs.se.selab.farm.Farm
import de.unisaarland.cs.se.selab.handlers.IncidentHandler
import de.unisaarland.cs.se.selab.tile.Coordinates
import de.unisaarland.cs.se.selab.tile.Plant
import de.unisaarland.cs.se.selab.tile.PlantationPlant
import de.unisaarland.cs.se.selab.tile.Tile
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import kotlin.Int
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class IncidentHandlerTests2 {
    private val cloudsById: MutableMap<Int, Cloud> = mutableMapOf()
    private val farmsById: MutableMap<Int, Farm> = mutableMapOf()
    private val tilesByCoordinates: MutableMap<Coordinates, Tile> = mutableMapOf()

    @BeforeEach
    fun setUp() {
        cloudsById.clear()
        tilesByCoordinates.clear()
        farmsById.clear()
    }

    private fun createTestTile(
        id: Int,
        category: TileCategory,
        coordinates: Coordinates,
        soilMoisture: Int = 500,
        plant: Plant? = null,
        farmId: Int = -1,
        fallowUntil: Int
    ): Tile {
        return Tile(
            id = id,
            coordinates = coordinates,
            farmId = farmId,
            category = category,
            shape = Shape.SQUARE,
            soilMoisture = soilMoisture,
            plant = plant,
            fallowUntil = fallowUntil
        )
    }
    // INCIDENT TYPE : ANIMAL_ATTACK

    @Test
    fun `check if Animal Attack resets Mowing for the affected apple tiles`() {
        val incidentTick = 5
        val forestTile = createTestTile(0, TileCategory.FOREST, Coordinates(0, 0), fallowUntil = -1)
        val fieldTile = createTestTile(1, TileCategory.FIELD, Coordinates(0, -2), fallowUntil = -1)

        // plants that require mowing
        val apple = PlantationPlant(PlantType.APPLE, 500, false)
        val plantationTile =
            createTestTile(2, TileCategory.PLANTATION, Coordinates(0, 2), 500, apple, fallowUntil = -1)

        // adding tiles to the map with their coordinates
        tilesByCoordinates[forestTile.coordinates] = forestTile
        tilesByCoordinates[fieldTile.coordinates] = fieldTile
        tilesByCoordinates[plantationTile.coordinates] = plantationTile

        val incident = AnimalAttack(1, incidentTick, forestTile, 0, IncidentType.ANIMAL_ATTACK, tilesByCoordinates)
        val handler = IncidentHandler(mutableMapOf(incidentTick to mutableListOf(incident)))
        handler.executeIncident(incidentTick)

        // now we check the affects

        assertTrue(plantationTile.incidentsApplied.contains(incident), "should contain animal attack")
        assertFalse(plantationTile.missedActions.contains(ActionType.MOWING), "should reset the mowing period")
        // now we check if the last mowed is updated or not
        assertEquals(incidentTick + 1, apple.lastMowed)
    }

    @Test
    fun `check animal attack does not reset mowing for grapes and ignores non farm tiles`() {
        val incidentTick = 5
        val forestTile = createTestTile(1, TileCategory.FOREST, Coordinates(0, 0), fallowUntil = -1)
        val roadTile = createTestTile(2, TileCategory.ROAD, Coordinates(0, 2), fallowUntil = -1)

        val grape = PlantationPlant(PlantType.GRAPE, 1000, false)
        val plantationTile =
            createTestTile(3, TileCategory.PLANTATION, Coordinates(0, -2), plant = grape, fallowUntil = -1)
        plantationTile.missedActions.add(ActionType.MOWING) // mowing is missed

        tilesByCoordinates[forestTile.coordinates] = forestTile
        tilesByCoordinates[roadTile.coordinates] = roadTile
        tilesByCoordinates[plantationTile.coordinates] = plantationTile

        val incident = AnimalAttack(10, incidentTick, forestTile, 0, IncidentType.ANIMAL_ATTACK, tilesByCoordinates)
        val handler = IncidentHandler(mutableMapOf(incidentTick to mutableListOf(incident)))

        handler.executeIncident(incidentTick)

        // check roadTile stays the same
        assertTrue(roadTile.incidentsApplied.isEmpty(), "road tile should not be affected !")

        // grape attacked but mowing stayed the same
        assertTrue(plantationTile.incidentsApplied.contains(incident), "grape marked as attacked")
        assertTrue(
            plantationTile.missedActions.contains(ActionType.MOWING),
            "mowing should not be removed from the missed actions"
        )
    }

    @Test
    fun `check animal attack affects a tile only once even if adjacent to multiple forests`() {
        val incidentTick = 5
        val forestTileA = createTestTile(1, TileCategory.FOREST, Coordinates(0, 0), fallowUntil = -1)
        // field tile is adjacent to both forestA and forestB
        val fieldTile = createTestTile(2, TileCategory.FIELD, Coordinates(0, 2), fallowUntil = -1)
        val forestTileB = createTestTile(3, TileCategory.FOREST, Coordinates(0, 4), fallowUntil = -1)
        tilesByCoordinates[forestTileA.coordinates] = forestTileA
        tilesByCoordinates[forestTileB.coordinates] = forestTileB
        tilesByCoordinates[fieldTile.coordinates] = fieldTile

        // incident is radius 1 should activate both the forest tiles
        val incident = AnimalAttack(10, incidentTick, fieldTile, 1, IncidentType.ANIMAL_ATTACK, tilesByCoordinates)
        val handler = IncidentHandler(mutableMapOf(incidentTick to mutableListOf(incident)))

        handler.executeIncident(incidentTick)
        assertEquals(1, fieldTile.incidentsApplied.size, " field tile should have only 1 incident applied")
        assertTrue(fieldTile.incidentsApplied.contains(incident), "checking if its animal attack")
    }

    @Test
    fun `animal attack with no forests in range has no effect`() {
        val incidentTick = 5
        // no forest in radius
        val fieldTileA = createTestTile(1, TileCategory.FIELD, Coordinates(0, 0), fallowUntil = -1)
        val fieldTileB = createTestTile(2, TileCategory.FIELD, Coordinates(0, 2), fallowUntil = -1)

        tilesByCoordinates[fieldTileA.coordinates] = fieldTileA
        tilesByCoordinates[fieldTileB.coordinates] = fieldTileB

        val incident = AnimalAttack(10, incidentTick, fieldTileA, 1, IncidentType.ANIMAL_ATTACK, tilesByCoordinates)
        val handler = IncidentHandler(mutableMapOf(incidentTick to mutableListOf(incident)))

        handler.executeIncident(incidentTick)

        // no affects
        assertTrue(fieldTileA.incidentsApplied.isEmpty(), "field tile A not affected")
        assertTrue(fieldTileB.incidentsApplied.isEmpty(), "field tile B not affected")
    }

    // INCIDENT TYPE : CLOUD_CREATION
    @Test
    fun `check cloud creation`() {
        val incidentTick = 3
        val tile = createTestTile(1, TileCategory.ROAD, Coordinates(0, 0), fallowUntil = -1)
        tilesByCoordinates[tile.coordinates] = tile

        val incident = CloudCreation(
            id = 1,
            tick = incidentTick,
            location = tile,
            radius = 0,
            incidentType = IncidentType.CLOUD_CREATION,
            cloudsById = cloudsById,
            tilesByCoordinates = tilesByCoordinates,
            duration = 5,
            amount = 1000
        )
        val handler = IncidentHandler(mutableMapOf(incidentTick to mutableListOf(incident)))

        handler.executeIncident(incidentTick)

        assertEquals(1, cloudsById.size, "one cloud should be created")
        val newCloud = cloudsById.values.first()
        assertNotNull(newCloud)
        assertEquals(1000, newCloud.waterAmount)
        assertEquals(5, newCloud.maxDuration)
        assertEquals(tile, newCloud.location)
    }

    @Test
    fun `check cloud creation on village tile`() {
        val incidentTick = 3
        val roadTile = createTestTile(1, TileCategory.ROAD, Coordinates(0, 0), fallowUntil = -1)
        val villageTile = createTestTile(2, TileCategory.VILLAGE, Coordinates(0, 2), fallowUntil = -1)
        tilesByCoordinates[roadTile.coordinates] = roadTile
        tilesByCoordinates[villageTile.coordinates] = villageTile

        val incident = CloudCreation(
            id = 1,
            tick = incidentTick,
            location = roadTile,
            radius = 1,
            incidentType = IncidentType.CLOUD_CREATION,
            cloudsById = cloudsById,
            tilesByCoordinates = tilesByCoordinates,
            duration = 5,
            amount = 1000
        )
        val handler = IncidentHandler(mutableMapOf(incidentTick to mutableListOf(incident)))

        handler.executeIncident(incidentTick)

        assertEquals(1, cloudsById.size, "only one cloud, cloud on village got dissipated")
        val newCloud = cloudsById.values.first()
        assertEquals(roadTile, newCloud.location, "should be on the road tile, not the village.")
    }

    @Test
    fun `check cloud merges on cloud creation when another cloud exists`() {
        val incidentTick = 3
        val tile = createTestTile(1, TileCategory.FIELD, Coordinates(0, 0), fallowUntil = -1)
        tilesByCoordinates[tile.coordinates] = tile

        // 6 ticks of life left
        val existingCloud = Cloud(id = 0, location = tile, waterAmount = 1500, duration = 4, maxDuration = 10)
        cloudsById[existingCloud.id] = existingCloud

        // new cloud with duration 8
        val incident = CloudCreation(
            id = 1, tick = incidentTick, location = tile, radius = 0,
            incidentType = IncidentType.CLOUD_CREATION, cloudsById = cloudsById,
            tilesByCoordinates = tilesByCoordinates, duration = 8, amount = 1000
        )
        val handler = IncidentHandler(mutableMapOf(incidentTick to mutableListOf(incident)))

        handler.executeIncident(incidentTick)

        assertEquals(1, cloudsById.size, "after merging should be one cloud")
        // new cloud ID will be 1 (from incident) then 2 (from merge), so we look for key 2.
        val mergedCloud = cloudsById.values.first()
        assertNotNull(mergedCloud)
        assertEquals(1, mergedCloud.id)
        assertEquals(2500, mergedCloud.waterAmount, "added water amount")
        assertEquals(
            6,
            mergedCloud.maxDuration,
            "duration should be the minimum of remaining lifetimes (min(6, 8))."
        )
        assertNull(cloudsById[0], "original cloud should be removed.")
    }

    @Test
    fun `check cloud creation merges, one unlimited duration`() {
        val incidentTick = 3
        val tile = createTestTile(1, TileCategory.FIELD, Coordinates(0, 0), fallowUntil = -1)
        tilesByCoordinates[tile.coordinates] = tile

        //  unlimited duration
        val existingCloud = Cloud(id = 0, location = tile, waterAmount = 1500, duration = 4, maxDuration = -1)
        cloudsById[0] = existingCloud

        // duration, 5 ticks
        val incident = CloudCreation(
            id = 1, tick = incidentTick, location = tile, radius = 0,
            incidentType = IncidentType.CLOUD_CREATION, cloudsById = cloudsById,
            tilesByCoordinates = tilesByCoordinates, duration = 5, amount = 1000
        )
        val handler = IncidentHandler(mutableMapOf(incidentTick to mutableListOf(incident)))

        handler.executeIncident(incidentTick)

        val mergedCloud = cloudsById.values.first()
        assertNotNull(mergedCloud)
        assertEquals(2500, mergedCloud.waterAmount)
        assertEquals(5, mergedCloud.maxDuration, "should not be unlimited")
    }

    @Test
    fun `check cloud creation, both cloud unlimited duration)`() {
        val incidentTick = 3
        val tile = createTestTile(1, TileCategory.FIELD, Coordinates(0, 0), fallowUntil = -1)
        tilesByCoordinates[tile.coordinates] = tile

        // unlimited duration
        val existingCloud = Cloud(id = 0, location = tile, waterAmount = 1500, duration = 4, maxDuration = -1)
        cloudsById[0] = existingCloud

        // new cloud also with unlimited duration
        val incident = CloudCreation(
            id = 1, tick = incidentTick, location = tile, radius = 0,
            incidentType = IncidentType.CLOUD_CREATION, cloudsById = cloudsById,
            tilesByCoordinates = tilesByCoordinates, duration = -1, amount = 1000
        )
        val handler = IncidentHandler(mutableMapOf(incidentTick to mutableListOf(incident)))

        handler.executeIncident(incidentTick)

        val mergedCloud = cloudsById.values.first()
        assertNotNull(mergedCloud)
        assertEquals(2500, mergedCloud.waterAmount)
        assertEquals(-1, mergedCloud.maxDuration, "new duration unlimited")
    }
}
