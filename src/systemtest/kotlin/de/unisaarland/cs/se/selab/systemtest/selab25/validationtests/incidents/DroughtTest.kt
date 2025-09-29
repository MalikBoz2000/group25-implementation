package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents

import de.unisaarland.cs.se.selab.systemtest.selab25.SystemTestRegistration.assertEventually
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension
/**
 * System test for checking if CE makes drought invalid in the same tick if it is executed first
 */
class DroughtTest : ExampleSystemTestExtension() {
    override val name = "DroughtTest"
    override val description = "check if this passes with out a log message of harvest"

    override val map = "sysMap/FarmDrought.json"
    override val farms = "sysFarm/fSmall1.json"
    override val scenario = "sysScenario/Drought.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 4
    override val startYearTick = 7

    override suspend fun run() {
        assertEventually(
            "[IMPORTANT] Incident: Incident 1 of type DROUGHT happened and affected tiles 0.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 0 changed to 0 g of POTATO.",
            "[IMPORTANT] Simulation Info: Simulation ended at tick 4."
        )
    }
}
