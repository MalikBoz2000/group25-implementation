package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents

import de.unisaarland.cs.se.selab.systemtest.selab25.SystemTestRegistration.assertEventually
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class NoInitialVillageNearby4 : ExampleSystemTestExtension() {
    override val name = "No initial village nearby 4"
    override val description =
        "Checks if the map parser even parses in a C. E. where initially had no village neighbors"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "sysFarm/fNoInitialVillageNearby.json"
    override val scenario = "sysScenario/sNoInitialVillageNearby.json"
    override val map = "sysMap/noInitialVillageNearby.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 5
    override val startYearTick = 1

    override suspend fun run() {
        assertEventually("[INFO] Initialization Info: noInitialVillageNearby.json successfully parsed and validated.")
    }
}
