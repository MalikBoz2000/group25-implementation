package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests

import de.unisaarland.cs.se.selab.systemtest.selab25.SystemTestRegistration.assertEventually
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class CheckCloudCreation3 : ExampleSystemTestExtension() {
    override val name = "CheckCloudCreation3"
    override val description = "Testing if the new cloud merged rains in the next tick"

    override val map = "incident/map_boogalo_1.json"
    override val farms = "incident/farms_boogalo_1.json"
    override val scenario = "incident/checkcloudcreation1.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 3
    override val startYearTick = 8

    override suspend fun run() {
        assertEventually(
            "[IMPORTANT] Cloud Rain: Cloud 3 on tile 1 rained down 5010 L water.",
            "[INFO] Cloud Dissipation: Cloud 3 dissipates on tile 1."

        )
    }
}
