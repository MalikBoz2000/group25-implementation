package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents

import de.unisaarland.cs.se.selab.systemtest.selab25.SystemTestRegistration.assertEventually
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension
/**
 * System test for checking if CE makes drought invalid in the same tick if it is executed first
 */
class CloudCreationTest : ExampleSystemTestExtension() {
    override val name = "cloud creation no cloud on tile"
    override val description = "checks if cloud is created "

    override val map = "incident/inc_smallmap.json"
    override val farms = "incident/farm_smallmap.json"
    override val scenario = "incident/scenario1_smallmap.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 5
    override val startYearTick = 1

    override suspend fun run() {
        assertEventually("[IMPORTANT] Incident: Incident 0 of type CLOUD_CREATION happened and affected tiles 1.")
        assertEventually("[INFO] Cloud Movement: Cloud 1 with 4700 L water moved from tile 1 to tile 2.")
        assertEventually(
            "[DEBUG] Cloud Movement: On tile 1, the amount of sunlight is 109."
        )
    }
}
