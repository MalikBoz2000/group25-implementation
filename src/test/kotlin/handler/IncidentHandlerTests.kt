package handler

import de.unisaarland.cs.se.selab.enums.IncidentType
import de.unisaarland.cs.se.selab.environment.incident.BrokenMachine
import de.unisaarland.cs.se.selab.farm.Machine
import de.unisaarland.cs.se.selab.handlers.IncidentHandler
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import kotlin.test.assertEquals

class IncidentHandlerTests {

    val baseMachine = Machine(
        id = 0,
        name = "Sus",
        currentLocation = mock(),
        homeLocation = mock()
    )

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
}
