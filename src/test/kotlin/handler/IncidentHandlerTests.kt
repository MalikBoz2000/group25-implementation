package handler

import de.unisaarland.cs.se.selab.enums.ActionType
import de.unisaarland.cs.se.selab.enums.IncidentType
import de.unisaarland.cs.se.selab.enums.PlantType
import de.unisaarland.cs.se.selab.enums.Shape
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.environment.Cloud
import de.unisaarland.cs.se.selab.environment.incident.AnimalAttack
import de.unisaarland.cs.se.selab.environment.incident.BrokenMachine
import de.unisaarland.cs.se.selab.environment.incident.CityExpansion
import de.unisaarland.cs.se.selab.environment.incident.Drought
import de.unisaarland.cs.se.selab.environment.incident.Incident
import de.unisaarland.cs.se.selab.farm.Farm
import de.unisaarland.cs.se.selab.farm.Machine
import de.unisaarland.cs.se.selab.handlers.IncidentHandler
import de.unisaarland.cs.se.selab.tile.Coordinates
import de.unisaarland.cs.se.selab.tile.FieldPlant
import de.unisaarland.cs.se.selab.tile.Plant
import de.unisaarland.cs.se.selab.tile.PlantationPlant
import de.unisaarland.cs.se.selab.tile.Tile
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import org.mockito.Mockito.mock
import kotlin.Int
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class IncidentHandlerTests {
    private val cloudsById: MutableMap<Int, Cloud> = mutableMapOf()
    private val farmsById: MutableMap<Int, Farm> = mutableMapOf()
    private val tilesByCoordinates: MutableMap<Coordinates, Tile> = mutableMapOf()

    @BeforeEach
    fun setUp() {
        cloudsById.clear()
    }

    val baseMachine = Machine(
        id = 0,
        name = "Sus",
        currentLocation = mock(),
        homeLocation = mock()
    )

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

    val baseBrokenMachine = BrokenMachine(
        id = 0,
        tick = 1,
        location = mock(),
        duration = 2,
        machine = mock(),
        incidentType = IncidentType.BROKEN_MACHINE
    )

    @Test
    fun `check executes() multiple incidents in ascending order of ID`() {
        // Incidents with IDs
        val incidentA = Mockito.mock(Incident::class.java)
        Mockito.`when`(incidentA.id()).thenReturn(5)

        val incidentB = Mockito.mock(Incident::class.java)
        Mockito.`when`(incidentB.id()).thenReturn(2)

        val incidentC = Mockito.mock(Incident::class.java)
        Mockito.`when`(incidentC.id()).thenReturn(10)

        // The handler should execute them in order: B, A, C
        val incidentsForTick = mutableListOf(incidentA, incidentB, incidentC)
        val handler = IncidentHandler(mutableMapOf(1 to incidentsForTick))

        // order verifier
        val order = Mockito.inOrder(incidentA, incidentB, incidentC)

        // Call to the handler
        handler.executeIncident(1)
        // Verify that execute() was called on each mock, in the correct order
        order.verify(incidentB).execute()
        order.verify(incidentA).execute()
        order.verify(incidentC).execute()
    }

    @Test
    fun `check no incident executed when not in the tick`() { // the incidents should not be executed
        val incidentA = Mockito.mock(Incident::class.java)
        Mockito.`when`(incidentA.id()).thenReturn(1)
        val handler = IncidentHandler(mutableMapOf(2 to mutableListOf(incidentA)))
        handler.executeIncident(1)
        Mockito.verify(incidentA, Mockito.never()).execute()
    }

// INCIDENT TYPE : BROKEN_MACHINE
    @Test
    fun `check machine is broken for 2 ticks`() {
        val mockMachine = baseMachine.copy()
        val incident = baseBrokenMachine.copy(machine = mockMachine)

        val handler = IncidentHandler(mutableMapOf(1 to mutableListOf(incident)))
        handler.executeIncident(1)

        assertEquals(mockMachine.brokenUntil, 3)
    }

    @Test
    fun `check machine is broken permanently`() {
        val mockMachine = baseMachine.copy()
        val incident = baseBrokenMachine.copy(machine = mockMachine, duration = -1)

        val handler = IncidentHandler(mutableMapOf(1 to mutableListOf(incident)))
        handler.executeIncident(1)

        assertEquals(mockMachine.brokenUntil, Int.MAX_VALUE)
    }

    // this check is to check if there is a new broken duration for the machine, it overrides the shorter one

    @Test
    fun `check new incident overrides shorter broken duration`() {
        val incidentTick = 4
        val baseMachine = baseMachine.copy()
        baseMachine.brokenUntil = 3 // already broken until 3
        val incident = baseBrokenMachine.copy(
            0,
            incidentTick,
            mock(),
            baseMachine,
            3,
            incidentType = IncidentType.BROKEN_MACHINE
        )

        // for 3 more ticks (i.e., until tick 4 + 3 = 7)
        val handler = IncidentHandler(mutableMapOf(incidentTick to mutableListOf(incident)))
        handler.executeIncident(incidentTick)

        assertEquals(7, baseMachine.brokenUntil, "The longer broken duration is there.")
    }

    @Test
    fun `check new incident do not override longer broken duration`() {
        val incidentTick = 2
        val baseMachine = baseMachine.copy()
        baseMachine.brokenUntil = 10 // Already broken until tick 10
        val incident = baseBrokenMachine.copy(
            0,
            incidentTick,
            mock(),
            baseMachine,
            3,
            incidentType = IncidentType.BROKEN_MACHINE
        )

        // does not change anything
        val handler = IncidentHandler(mutableMapOf(incidentTick to mutableListOf(incident)))
        handler.executeIncident(incidentTick)

        assertEquals(10, baseMachine.brokenUntil, "The shoter broken duration is overridden.")
    }

    @Test
    fun `check broken does not affect the permanently broken machine`() {
        val incidentTick = 2
        val baseMachine = baseMachine.copy()
        baseMachine.brokenUntil = Int.MAX_VALUE // Already broken until tick 10
        val incident = baseBrokenMachine.copy(
            0,
            incidentTick,
            mock(),
            baseMachine,
            3,
            incidentType = IncidentType.BROKEN_MACHINE
        )

        // does not change anything
        val handler = IncidentHandler(mutableMapOf(incidentTick to mutableListOf(incident)))
        handler.executeIncident(incidentTick)

        assertEquals(Int.MAX_VALUE, baseMachine.brokenUntil, "The longer broken duration is there.")
    }

    @Test
    fun `check permanent break incident does not affect already permanently broken machine`() {
        val incidentTick = 2
        val machine = baseMachine.copy()
        machine.brokenUntil = Int.MAX_VALUE // permanently broken already

        // apply the permanent broken incident again
        val incident = baseBrokenMachine.copy(
            tick = incidentTick,
            machine = machine,
            duration = -1
        )
        val handler = IncidentHandler(mutableMapOf(incidentTick to mutableListOf(incident)))

        handler.executeIncident(incidentTick)

        // it remains the same
        assertEquals(Int.MAX_VALUE, machine.brokenUntil, "Machine should remain permanently broken.")
    }

    @Test
    fun `check drought on plantation tile with no plant does nothing`() {
        val incidentTick = 4
        val plantationTile = createTestTile(
            1,
            TileCategory.PLANTATION,
            Coordinates(0, 0),
            soilMoisture = 600,
            plant = null, // plant is null now
            fallowUntil = -1
        )
        val tilesByCoordinates = mapOf(plantationTile.coordinates to plantationTile)
        val incident = Drought(
            1,
            incidentTick,
            plantationTile,
            0,
            tilesByCoordinates,
            IncidentType.DROUGHT
        )

        val handler = IncidentHandler(mutableMapOf(incidentTick to mutableListOf(incident)))
        handler.executeIncident(incidentTick)

        // early return triggered no incident
        assertEquals(600, plantationTile.soilMoisture, "Soil moisture remains unaffected.")
    }

    // INCIDENT TYPE : DROUGHT

    @Test
    fun `check drought correctly affects tiles with 0 radius`() {
        val incidentTick = 3

        val testPlant = FieldPlant(
            type = PlantType.POTATO,
            currentHarvestEstimate = 1000,
            dead = false
        )
        val centerTile = createTestTile(
            1,
            TileCategory.FIELD,
            Coordinates(0, 0),
            soilMoisture = 500,
            plant = testPlant,
            fallowUntil = -1
        )
        val tilesByCoordinates = mapOf(
            centerTile.coordinates to centerTile,
        )
        val droughtIncident = Drought(
            id = 1,
            tick = incidentTick,
            location = centerTile,
            radius = 0,
            tilesByCoordinates = tilesByCoordinates,
            incidentType = IncidentType.DROUGHT
        )

        val handler = IncidentHandler(mutableMapOf(incidentTick to mutableListOf(droughtIncident)))

        handler.executeIncident(incidentTick)

        assertEquals(0, centerTile.soilMoisture, "Drought should set FIELD moisture to 0.")
        assertEquals(7, centerTile.fallowUntil)
        // assertEquals(0, testPlant.currentHarvestEstimate)
    }

    @Test
    fun `check drought correctly affects tiles with radius 1`() {
        val incidentTick = 3

        val testPlant = FieldPlant(
            type = PlantType.POTATO,
            currentHarvestEstimate = 1000,
            dead = false
        )
        val testPlant2 = PlantationPlant(type = PlantType.POTATO, currentHarvestEstimate = 1000, dead = false)
        val centerTile = createTestTile(
            1,
            TileCategory.FIELD,
            Coordinates(0, 0),
            soilMoisture = 500,
            plant = testPlant,
            fallowUntil = -1
        )
        val affectedNeighbor1 = createTestTile(
            2,
            TileCategory.PLANTATION,
            Coordinates(0, 2),
            soilMoisture = 700,
            testPlant2,
            fallowUntil = -1
        )
        val unaffectedTile = createTestTile(
            4,
            TileCategory.FIELD,
            Coordinates(0, 4),
            soilMoisture = 500,
            fallowUntil = -1
        )
        val tilesByCoordinates = mapOf(
            centerTile.coordinates to centerTile,
            affectedNeighbor1.coordinates to affectedNeighbor1,
            unaffectedTile.coordinates to unaffectedTile
        )
        val droughtIncident = Drought(
            id = 1,
            tick = incidentTick,
            location = centerTile,
            radius = 1,
            tilesByCoordinates = tilesByCoordinates,
            incidentType = IncidentType.DROUGHT
        )

        val handler = IncidentHandler(mutableMapOf(incidentTick to mutableListOf(droughtIncident)))

        handler.executeIncident(incidentTick)

        assertEquals(0, centerTile.soilMoisture, "Drought should set FIELD moisture to 0.")
        assertEquals(7, centerTile.fallowUntil)
        // assertEquals(true, centerTile.plant!!.dead)
        assertEquals(0, affectedNeighbor1.soilMoisture)
        assertEquals(500, unaffectedTile.soilMoisture)
    }

    @Test
    fun `check no tiles affected`() { // no tiles should get affected as there is no FIELD and PLANTATIOn
        val incidentTick = 3

        val centerTile = createTestTile(
            1,
            TileCategory.ROAD,
            Coordinates(0, 0),
            soilMoisture = 500,
            fallowUntil = -1
        )
        val unaffectedNeighbor1 = createTestTile(
            2,
            TileCategory.VILLAGE,
            Coordinates(0, 2),
            soilMoisture = 700,
            fallowUntil = -1
        )

        val tilesByCoordinates = mapOf(
            centerTile.coordinates to centerTile,
            unaffectedNeighbor1.coordinates to unaffectedNeighbor1
        )
        val droughtIncident = Drought(
            id = 1,
            tick = incidentTick,
            location = centerTile,
            radius = 1,
            tilesByCoordinates = tilesByCoordinates,
            incidentType = IncidentType.DROUGHT
        )

        val handler = IncidentHandler(mutableMapOf(incidentTick to mutableListOf(droughtIncident)))

        handler.executeIncident(incidentTick)

        assertEquals(500, centerTile.soilMoisture, "Drought shooud.")
        assertEquals(700, unaffectedNeighbor1.soilMoisture)
    }

    @Test
    fun `check drought does not resets fallow period on an already fallow field`() {
        val incidentTick = 3
        // assume drought already occurred on this Tile
        val fallowedTile = createTestTile(
            1,
            TileCategory.FIELD,
            Coordinates(0, 0),
            soilMoisture = 0,
            fallowUntil = 4
        )
        val tilesByCoordinates = mapOf(fallowedTile.coordinates to fallowedTile)

        val droughtIncident = Drought(
            id = 1,
            tick = incidentTick,
            location = fallowedTile,
            radius = 0,
            tilesByCoordinates = tilesByCoordinates,
            incidentType = IncidentType.DROUGHT
        )
        val handler = IncidentHandler(mutableMapOf(incidentTick to mutableListOf(droughtIncident)))

        handler.executeIncident(incidentTick)
        // should not affect the fallow thing
        assertEquals(4, fallowedTile.fallowUntil, "Drought should not change fallow period.")
        assertEquals(0, fallowedTile.soilMoisture, "Soil moisture should still be set to 0.")
    }

    @Test
    fun `check drought does not affect already affected plantation tile`() {
        val incidentTick = 5
        val plant = PlantationPlant(PlantType.APPLE, 0, true)
        plant.disabled = true // Plantation is already dead

        val plantationTile = createTestTile(
            1,
            TileCategory.PLANTATION,
            Coordinates(0, 0),
            soilMoisture = 0,
            plant = plant,
            fallowUntil = -1
        )
        val tilesByCoordinates = mapOf(plantationTile.coordinates to plantationTile)

        val incident = Drought(
            id = 1,
            tick = incidentTick,
            location = plantationTile,
            radius = 0,
            tilesByCoordinates = tilesByCoordinates,
            incidentType = IncidentType.DROUGHT
        )
        val handler = IncidentHandler(mutableMapOf(incidentTick to mutableListOf(incident)))

        handler.executeIncident(incidentTick)
        assertTrue(plant.disabled, "Plant should remain disabled.")
        assertEquals(0, plantationTile.soilMoisture, "Moisture should remain 0.")
    }

    // INCIDENT TYPE : CITY_EXPANSION
    @Test
    fun `check city expansion destroys plant on field tile and field gets converted to village`() {
        val incidentTick = 5
        // adding plant to check
        val fieldPlant = FieldPlant(PlantType.WHEAT, 1500, false)
        val fieldTile = createTestTile(
            1,
            TileCategory.FIELD,
            Coordinates(0, 0),
            plant = fieldPlant,
            fallowUntil = -1,
            farmId = 1
        )
        val farm = Farm(1, "FakeFarm", mutableListOf(fieldTile), mutableListOf(), mutableMapOf(), mutableMapOf())
        farmsById[1] = farm

        val incident = CityExpansion(
            id = 1,
            tick = incidentTick,
            location = fieldTile,
            incidentType = IncidentType.CITY_EXPANSION,
            cloudsById = mutableMapOf(),
            farmsById = farmsById
        )
        val handler = IncidentHandler(mutableMapOf(incidentTick to mutableListOf(incident)))
        assertTrue(farm.tiles.contains(fieldTile), "Precondition")

        handler.executeIncident(incidentTick)
        // Field tile affected due to CITY_EXPANSION -> Village
        assertEquals(TileCategory.VILLAGE, fieldTile.category, "Change to village.")
        assertNull(fieldTile.plant, "No plant anymore")
        assertFalse(farm.tiles.contains(fieldTile), "Postcondition")
    }

    @Test
    fun `cityExpansion does nothing on invalid tile type`() {
        val incidentTick = 5
        val forestTile = createTestTile(1, TileCategory.FOREST, Coordinates(0, 0), fallowUntil = -1)

        val incident = CityExpansion(1, incidentTick, forestTile, IncidentType.CITY_EXPANSION, cloudsById, farmsById)
        val handler = IncidentHandler(mutableMapOf(incidentTick to mutableListOf(incident)))

        handler.executeIncident(incidentTick)
        assertEquals(TileCategory.FOREST, forestTile.category, "Incident should have no effect on a FOREST tile.")
    }

    @Test
    fun `check city expansion dissipates the cloud on a field tile`() {
        val incidentTick = 5
        val fieldTile = createTestTile(1, TileCategory.FIELD, Coordinates(0, 0), fallowUntil = -1)
        createTestTile(2, TileCategory.VILLAGE, Coordinates(0, 2), fallowUntil = -1)
        val cloud = Cloud(1, fieldTile, 4000, 0, -1) // for validation purposes
        cloudsById[1] = cloud

        val incident = CityExpansion(
            id = 1,
            tick = incidentTick,
            location = fieldTile,
            incidentType = IncidentType.CITY_EXPANSION,
            cloudsById = cloudsById,
            farmsById = farmsById
        )
        val handler = IncidentHandler(mutableMapOf(incidentTick to mutableListOf(incident)))

        // cloud should dissipate and cloudsById should be empty
        handler.executeIncident(incidentTick)
        assertTrue(cloudsById.isEmpty(), "Cloud should dissipate.")
    }

    @Test
    fun `check machine on new tile remains available`() {
        val incidentTick = 5
        val roadTile = createTestTile(1, TileCategory.ROAD, Coordinates(0, 0), fallowUntil = -1)
        val fakeMachine = baseMachine.copy(currentLocation = roadTile)
        farmsById[1] = Farm(1, "FakeFarm", mutableListOf(), mutableListOf(fakeMachine), mutableMapOf(), mutableMapOf())
        val incident = CityExpansion(1, incidentTick, roadTile, IncidentType.CITY_EXPANSION, cloudsById, farmsById)
        val handler = IncidentHandler(mutableMapOf(incidentTick to mutableListOf(incident)))

        handler.executeIncident(incidentTick)
        // machine should stay unaffected
        assertTrue(fakeMachine.isAvailable, "Machine unaffected !")
        assertEquals(TileCategory.VILLAGE, roadTile.category)
    }

    @Test
    fun `cityExpansion can chain off another expansion in the same tick`() {
        val incidentTick = 6
        val roadTileA = createTestTile(2, TileCategory.ROAD, Coordinates(0, 2), fallowUntil = -1)
        val fieldTileB = createTestTile(3, TileCategory.FIELD, Coordinates(0, 4), fallowUntil = -1)

        val incident1 = CityExpansion(10, incidentTick, roadTileA, IncidentType.CITY_EXPANSION, cloudsById, farmsById)

        val incident2 = CityExpansion(20, incidentTick, fieldTileB, IncidentType.CITY_EXPANSION, cloudsById, farmsById)

        val handler = IncidentHandler(mutableMapOf(incidentTick to mutableListOf(incident1, incident2)))

        handler.executeIncident(incidentTick)

        assertEquals(TileCategory.VILLAGE, roadTileA.category, "Incident 1 should convert Road A to a Village.")
        assertEquals(
            TileCategory.VILLAGE,
            fieldTileB.category,
            "Incident 2 should chain off of Incident 1 and also succeed."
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
}
