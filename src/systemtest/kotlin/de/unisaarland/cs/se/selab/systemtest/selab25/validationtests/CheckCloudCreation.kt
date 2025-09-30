package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests

import de.unisaarland.cs.se.selab.systemtest.selab25.SystemTestRegistration.assertEventually
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class CheckCloudCreation : ExampleSystemTestExtension() {
    override val name = "CheckCloudCreation"
    override val description = "Tests if the new merged cloud does its rain and movement after"

    override val map = "incident/map_boogalo_1.json"
    override val farms = "incident/farms_boogalo_1.json"
    override val scenario = "incident/checkcloudcreation.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 1
    override val startYearTick = 8

    override suspend fun run() {
        assertEventually(
            "[IMPORTANT] Cloud Union: Clouds 1 and 2 united to cloud 3 with 5010 L water and duration 4 on tile 1.",
            "[IMPORTANT] Simulation Info: Simulation ended at tick 1."

        )
    }
}
