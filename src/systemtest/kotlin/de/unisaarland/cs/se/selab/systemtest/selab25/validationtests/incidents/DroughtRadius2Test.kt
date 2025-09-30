package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents

import de.unisaarland.cs.se.selab.systemtest.selab25.SystemTestRegistration.assertEventually
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension
/**
 * System test for checking if CE makes drought invalid in the same tick if it is executed first
 */
class DroughtRadius2Test : ExampleSystemTestExtension() {
    override val name = "DroughtRadius2Test"
    override val description = "Drought Radius 2"

    override val map = "sysMap/plantationswith8tiles.json"
    override val farms = "sysFarm/plantationfarm8tiles.json"
    override val scenario = "sysScenario/Droughtradius2.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 4
    override val startYearTick = 7

    override suspend fun run() {
        assertEventually(
            "[INFO] Initialization Info: plantationswith8tiles.json successfully parsed and validated."
        )
        assertEventually(
            "[IMPORTANT] Incident: Incident 1 of type DROUGHT happened and " +
                "affected tiles 0,1,2,3,4,5,6,7,8.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 0 changed to 0 g of APPLE.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 3 changed to 0 g of GRAPE.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 4 changed to 0 g of CHERRY.",
        )
    }
}
