package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.farms.invalid

import de.unisaarland.cs.se.selab.systemtest.selab25.SystemTestRegistration.assertEventually
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension
/**
 * Farm Tries to sow on another Farm's Tiles
 */
class TakeOverTest : ExampleSystemTestExtension() {
    override val name = "Hostile Takeover"
    override val description = "Should detect Hostile Takeover"

    override val map = "sysMap/takeOver.json"
    override val farms = "sysFarm/fTakeOver.json"
    override val scenario = "sysScenario/sTakeOver.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 1
    override val startYearTick = 1

    override suspend fun run() {
        // Initialization
        assertEventually(
            "[IMPORTANT] Initialization Info: fTakeOver.json is invalid."
        )
    }
}
