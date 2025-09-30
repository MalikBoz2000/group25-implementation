package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents

import de.unisaarland.cs.se.selab.systemtest.selab25.SystemTestRegistration.assertEventually
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension
/**
 * System test for checking if CE makes drought invalid in the same tick if it is executed first
 */
class PlantationResetCheck : ExampleSystemTestExtension() {
    override val name = "Plantation Reset Check"
    override val description = "check if this passes with out a log message of harvest"

    override val map = "incident/plantation_reset_map.json"
    override val farms = "incident/plantation_reset_farm.json"
    override val scenario = "example/scenario.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 1
    override val startYearTick = 21

    override suspend fun run() {
        assertEventually(
            "[INFO] Harvest Estimate: Harvest estimate on tile 1 changed to 1530000 g of APPLE.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 8 changed to 1200000 g of CHERRY."
        )
    }
}
