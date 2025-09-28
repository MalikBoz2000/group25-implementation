package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents

import de.unisaarland.cs.se.selab.systemtest.selab25.SystemTestRegistration.assertEventually
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension
/**
 * System test for checking if CE makes drought invalid in the same tick if it is executed first
 */
class BeeHappyTest : ExampleSystemTestExtension() {
    override val name = "BROKEN_MACHINE happens"
    override val description = "Checks if BROKEN_MACHINE happens  "

    override val map = "incident/bee_smallmapmeadow.json"
    override val farms = "incident/farm_smallmap.json"
    override val scenario = "incident/scenario3_beehappy.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 5
    override val startYearTick = 8

    override suspend fun run() {
        assertEventually("[IMPORTANT] Incident: Incident 1 of type BEE_HAPPY happened and affected tiles 1,8.")
        assertEventually("[INFO] Harvest Estimate: Harvest estimate on tile 1 changed to 894414 g of APPLE.")
        assertEventually(
            "[INFO] Harvest Estimate: Harvest estimate on tile 8 changed to 1188000 g of CHERRY."
        )
    }
}
