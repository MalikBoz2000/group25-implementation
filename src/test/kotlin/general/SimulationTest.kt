package general

import de.unisaarland.cs.se.selab.core.Simulation
import de.unisaarland.cs.se.selab.handlers.CloudHandler
import de.unisaarland.cs.se.selab.handlers.EnvironmentHandler
import de.unisaarland.cs.se.selab.handlers.FarmHandler
import de.unisaarland.cs.se.selab.handlers.HarvestHandler
import de.unisaarland.cs.se.selab.handlers.IncidentHandler
import de.unisaarland.cs.se.selab.parser.SimulationData
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.anyInt
import org.mockito.Mockito.mock
import org.mockito.Mockito.times
import org.mockito.kotlin.verify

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
}
