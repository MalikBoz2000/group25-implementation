package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests

import de.unisaarland.cs.se.selab.systemtest.selab25.SystemTestRegistration.assertEventually
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class PlantationDue : ExampleSystemTestExtension() {
    override val name = "PlantationDue"
    override val description =
        "Tests if penality is applied if plantation is not harvested due to simulation beginning after harvest period."

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "sysFarm/fPlantationDue.json"
    override val scenario = "example/scenario.json"
    override val map = "sysMap/plantationDue.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 0
    override val startYearTick = 19

    override suspend fun run() {
        assertEventually(
            "[IMPORTANT] Simulation Statistics: Total harvest estimate still in fields and plantations: 1700000 g."
        )
    }
}
