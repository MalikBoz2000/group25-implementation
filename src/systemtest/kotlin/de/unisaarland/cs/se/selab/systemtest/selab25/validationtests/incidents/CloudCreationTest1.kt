package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents

import de.unisaarland.cs.se.selab.systemtest.selab25.SystemTestRegistration.assertEventually
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension
/**
 * System test for checking if CE makes drought invalid in the same tick if it is executed first
 */
class CloudCreationTest1 : ExampleSystemTestExtension() {
    override val name = "cloud creation with cloud on tile"
    override val description = "checks if cloud is created "

    override val map = "incident/inc_smallmap.json"
    override val farms = "incident/farm_smallmap.json"
    override val scenario = "incident/scenario2_smallmap.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 5
    override val startYearTick = 1

    override suspend fun run() {
        assertEventually("[IMPORTANT] Incident: Incident 0 of type CLOUD_CREATION happened and affected tiles 2.")
        assertEventually(
            "[IMPORTANT] Cloud Union: Clouds 0 and 1 united to cloud 2 " +
                "with 8500 L water and duration 0 on tile 2."
        )
        assertEventually(
            "[DEBUG] Cloud Position: Cloud 2 is on tile 2, where the amount of sunlight is 62."
        )
    }
}
