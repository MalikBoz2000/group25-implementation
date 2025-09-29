package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents

import de.unisaarland.cs.se.selab.systemtest.selab25.SystemTestRegistration.assertEventually
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension
/**
 * System test for checking if CE makes drought invalid in the same tick if it is executed first
 */
class BrokenMachineTest : ExampleSystemTestExtension() {
    override val name = "BROKEN_MACHINE happens"
    override val description = "Checks if BROKEN_MACHINE happens  "

    override val map = "sysMap/small1.json"
    override val farms = "sysFarm/fSmall1.json"
    override val scenario = "sysScenario/sSmall1.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 5
    override val startYearTick = 7

    override suspend fun run() {
        assertEventually("[IMPORTANT] Incident: Incident 1 of type BROKEN_MACHINE happened and affected tiles 4.")
        assertEventually(
            "[DEBUG] Farm: Farm 0 has the following active sowing plans it intends to pursue in this tick: 201."
        )
        assertEventually(
            "[IMPORTANT] Simulation Statistics: Total harvest estimate still in fields and plantations: 0 g."
        )
    }
}
