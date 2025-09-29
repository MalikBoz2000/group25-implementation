package handler

import de.unisaarland.cs.se.selab.enums.IncidentType
import de.unisaarland.cs.se.selab.enums.PlantType
import de.unisaarland.cs.se.selab.enums.Shape
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.environment.incident.BrokenMachine
import de.unisaarland.cs.se.selab.environment.incident.Drought
import de.unisaarland.cs.se.selab.environment.incident.Incident
import de.unisaarland.cs.se.selab.farm.Machine
import de.unisaarland.cs.se.selab.handlers.IncidentHandler
import de.unisaarland.cs.se.selab.tile.Coordinates
import de.unisaarland.cs.se.selab.tile.FieldPlant
import de.unisaarland.cs.se.selab.tile.Plant
import de.unisaarland.cs.se.selab.tile.PlantationPlant
import de.unisaarland.cs.se.selab.tile.Tile
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import org.mockito.Mockito.mock
import kotlin.test.assertEquals

class IncidentHandlerTests {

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
        fallowUntil: Int
    ): Tile {
        return Tile(
            id = id,
            coordinates = coordinates,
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
    fun `machine is broken for 2 ticks`() {
        val mockMachine = baseMachine.copy()
        val incident = baseBrokenMachine.copy(machine = mockMachine)

        val handler = IncidentHandler(mutableMapOf(1 to mutableListOf(incident)))
        handler.executeIncident(1)

        assertEquals(mockMachine.brokenUntil, 3)
    }

    @Test
    fun `machine is broken permanently`() {
        val mockMachine = baseMachine.copy()
        val incident = baseBrokenMachine.copy(machine = mockMachine, duration = -1)

        val handler = IncidentHandler(mutableMapOf(1 to mutableListOf(incident)))
        handler.executeIncident(1)

        assertEquals(mockMachine.brokenUntil, Int.MAX_VALUE)
    }

    @Test
    fun `executes multiple incidents in ascending order of ID`() {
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
    fun `no incident executed when not in the tick`() {
        val incidentA = Mockito.mock(Incident::class.java)
        Mockito.`when`(incidentA.id()).thenReturn(1)
        val handler = IncidentHandler(mutableMapOf(2 to mutableListOf(incidentA)))
        handler.executeIncident(1)
        Mockito.verify(incidentA, Mockito.never()).execute()
    }

    @Test
    fun `drought incident correctly affects tiles with 0 radius`() {
        val incidentTick = 3

        val testPlant = FieldPlant(
            type = PlantType.POTATO, // Type can be any valid field plant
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
    fun `drought incident correctly affects tiles with radius 1`() {
        val incidentTick = 3

        val testPlant = FieldPlant(
            type = PlantType.POTATO, // Type can be any valid field plant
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
        assertTrue((affectedNeighbor1.plant as PlantationPlant).disabled)
        assertEquals(500, unaffectedTile.soilMoisture)
        // assertEquals(0, testPlant.currentHarvestEstimate)
    }
}
