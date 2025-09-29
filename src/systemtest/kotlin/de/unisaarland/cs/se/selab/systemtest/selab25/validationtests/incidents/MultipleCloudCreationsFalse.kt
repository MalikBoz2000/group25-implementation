package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents

import de.unisaarland.cs.se.selab.systemtest.selab25.SystemTestRegistration.assertEventually
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension
/**
 * System test for checking if CE makes drought invalid in the same tick if it is executed first
 */
class MultipleCloudCreationsFalse : ExampleSystemTestExtension() {
    override val name = "cloud creation with cloud on tile Wrong Order"
    override val description = "checks if cloud is created wrong order"

    override val map = "incident/inc_smallmap.json"
    override val farms = "incident/farm_smallmap.json"
    override val scenario = "incident/multipleClouds_smallMap.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 5
    override val startYearTick = 1

    override suspend fun run() {
        assertEventually("[IMPORTANT] Incident: Incident 0 of type CLOUD_CREATION happened and affected tiles 1,2.")
        assertEventually(
            "[IMPORTANT] Clouds 1 and 3 united to cloud 5 with 8500 L water and duration 1 on tile 2."
        )
        assertEventually(
            "[IMPORTANT] Clouds 0 and 4 united to cloud 6 with 8500 L water and duration 2 on tile 8."
        )
    }
}
