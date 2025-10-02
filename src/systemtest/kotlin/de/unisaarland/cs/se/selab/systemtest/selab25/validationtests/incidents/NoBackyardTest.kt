package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents

import de.unisaarland.cs.se.selab.systemtest.selab25.SystemTestRegistration.assertEventually
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class NoBackyardTest : ExampleSystemTestExtension() {
    override val name = "NoBackyardTest"
    override val description = "Scenario Parser should fail"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "sysFarm/fNoBackyard.json"
    override val scenario = "sysScenario/sNoBackyard.json"
    override val map = "sysMap/noBackyard.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 0
    override val startYearTick = 1

    override suspend fun run() {
        assertEventually("[IMPORTANT] Initialization Info: sNoBackyard.json is invalid.")
    }
}
