package general

import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.core.Simulation
import de.unisaarland.cs.se.selab.enums.LogLevel
import de.unisaarland.cs.se.selab.enums.PlantType
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.handlers.CloudHandler
import de.unisaarland.cs.se.selab.handlers.EnvironmentHandler
import de.unisaarland.cs.se.selab.handlers.FarmHandler
import de.unisaarland.cs.se.selab.handlers.HarvestHandler
import de.unisaarland.cs.se.selab.handlers.IncidentHandler
import de.unisaarland.cs.se.selab.parser.SimulationData
import de.unisaarland.cs.se.selab.tile.PlantationPlant
import de.unisaarland.cs.se.selab.tile.Tile
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.anyInt
import org.mockito.Mockito.mock
import org.mockito.Mockito.times
import org.mockito.Mockito.verify
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.whenever
import java.io.ByteArrayOutputStream
import java.io.PrintWriter
import org.mockito.kotlin.mock as kmock

class SimulationTest {

    @Test
    fun `startYearTick method should update the static variable`() {
        Simulation.startYearTick(5)
        val result = Simulation.getYearTick()
        assertEquals(5, result)
    }

    @Test
    fun `getYearTick should go back after 24`() {
        Simulation.startYearTick(10)

        // (29) % 24 + 1 = 5 + 1 = 6
        val privateSimulationTick = Simulation::class.java.getDeclaredField("simulationTick")
        privateSimulationTick.isAccessible = true
        privateSimulationTick.setInt(null, 20)

        val result = Simulation.getYearTick()
        assertEquals(6, result)
    }

    @Test
    fun `run should increment simulationTick up to maxTicks`() {
        val data = SimulationData()

        val sim = Simulation(data, maxTicks = 5, startYearTick = 1)
        sim.run()
        val expectedYearTick = (5 + 1 - 1) % 24 + 1
        assertEquals(expectedYearTick, Simulation.getYearTick())
    }

    @Test
    fun `run should call each handler once per tick`() {
        val env = mock(EnvironmentHandler::class.java)
        val cloud = mock(CloudHandler::class.java)
        val farm = mock(FarmHandler::class.java)
        val incident = mock(IncidentHandler::class.java)
        val harvest = mock(HarvestHandler::class.java)

        val data = SimulationData()

        val sim = Simulation(data, maxTicks = 3, startYearTick = 1)

        fun setField(name: String, value: Any) {
            val field = Simulation::class.java.getDeclaredField(name)
            field.isAccessible = true
            field.set(sim, value)
        }
        setField("environmentHandler", env)
        setField("cloudHandler", cloud)
        setField("farmHandler", farm)
        setField("incidentHandler", incident)
        setField("harvestHandler", harvest)

        sim.run()

        verify(env, times(3)).resetPlantationHarvest()
        verify(env, times(3)).updateSunlight()
        verify(env, times(3)).reduceMoistureAll()
        verify(cloud, times(3)).updateClouds()
        verify(farm, times(3)).performFarmActions(anyInt())
        verify(incident, times(3)).executeIncident(anyInt())
        verify(harvest, times(3)).printMissedActionsAndHarvestEstimate(anyInt())
    }

    @Test
    fun `printEndStats prints expected farm and plant totals`() {
        // --- Arrange a minimal SimulationData ---
        val data = SimulationData()

        val machine1 = kmock<de.unisaarland.cs.se.selab.farm.Machine> {
            on { carriedHarvest } doReturn mutableMapOf(PlantType.APPLE to 25)
        }

        // Farms
        val farm1 = kmock<de.unisaarland.cs.se.selab.farm.Farm> {
            on { id } doReturn 1
            on { harvestStorage } doReturn mutableMapOf(
                PlantType.POTATO to 100,
                PlantType.GRAPE to 50
            )
            on { machines } doReturn mutableListOf(machine1)
        }
        val farm2 = kmock<de.unisaarland.cs.se.selab.farm.Farm> {
            on { id } doReturn 2
            on { harvestStorage } doReturn mutableMapOf(
                PlantType.WHEAT to 70
            )
            on { machines } doReturn mutableListOf()
        }
        data.farmsById[1] = farm1
        data.farmsById[2] = farm2

        // Tiles with pending harvest (remaining estimate)
        fun plantationTileWithEstimate(estimate: Int): Tile {
            val plant = kmock<PlantationPlant>()
            whenever(plant.currentHarvestEstimate).thenReturn(estimate)
            whenever(plant.disabled).thenReturn(false)
            whenever(plant.dead).thenReturn(false)

            val tile = kmock<Tile>()
            whenever(tile.category).thenReturn(TileCategory.PLANTATION)
            whenever(tile.plant).thenReturn(plant)
            return tile
        }

        fun fieldTileWithEstimate(estimate: Int): Tile {
            val plant = kmock<PlantationPlant>()
            whenever(plant.currentHarvestEstimate).thenReturn(estimate)
            whenever(plant.disabled).thenReturn(false)
            whenever(plant.dead).thenReturn(false)

            val tile = kmock<Tile>()
            whenever(tile.category).thenReturn(TileCategory.FIELD)
            whenever(tile.plant).thenReturn(plant)
            return tile
        }
        data.tilesById[10] = plantationTileWithEstimate(300)
        data.tilesById[11] = fieldTileWithEstimate(700) // total remaining = 1000

        // We don't need real handlers for this test; Simulation constructs them but we won't call run().
        val sim = Simulation(data, maxTicks = 0, startYearTick = 1)

        // --- Use the REAL Logger: capture its output via Logger.init ---
        val baos = ByteArrayOutputStream()
        val pw = PrintWriter(baos, true)
        Logger.init(pw, LogLevel.IMPORTANT) // ensure IMPORTANT logs are printed

        // Act
        sim.printEndStats()

        val output = baos.toString()

        // --- Build the exact expected lines based on your Logger formatting ---
        val expected = listOf(
            "[IMPORTANT] Simulation Info: Simulation statistics are calculated.",
            "[IMPORTANT] Simulation Statistics: Farm 1 collected 175 g of harvest.",
            "[IMPORTANT] Simulation Statistics: Farm 2 collected 70 g of harvest.",
            "[IMPORTANT] Simulation Statistics: Total amount of POTATO harvested: 100 g.",
            "[IMPORTANT] Simulation Statistics: Total amount of WHEAT harvested: 70 g.",
            "[IMPORTANT] Simulation Statistics: Total amount of OAT harvested: 0 g.",
            "[IMPORTANT] Simulation Statistics: Total amount of PUMPKIN harvested: 0 g.",
            "[IMPORTANT] Simulation Statistics: Total amount of APPLE harvested: 25 g.",
            "[IMPORTANT] Simulation Statistics: Total amount of GRAPE harvested: 50 g.",
            "[IMPORTANT] Simulation Statistics: Total amount of ALMOND harvested: 0 g.",
            "[IMPORTANT] Simulation Statistics: Total amount of CHERRY harvested: 0 g.",
            "[IMPORTANT] Simulation Statistics: Total harvest estimate still in fields and plantations: 1000 g."
        )

        // Assert each expected line appears in the output
        expected.forEach { line ->
            assertTrue(
                output.contains(line),
                "Expected log line not found:\n$line\n\nActual output was:\n$output"
            )
        }
    }
}
