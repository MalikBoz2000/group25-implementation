package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class NoBackyardTest : ExampleSystemTestExtension() {
    override val name = "InvalidFarm0"
    override val description = "wrong machine location"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "sysFarm/invalid_farms0.json"
    override val scenario = "example/scenario.json"
    override val map = "example/map.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 0
    override val startYearTick = 1

    override suspend fun run() {
        assertNextLine("[INFO] Initialization Info: map.json successfully parsed and validated.")
        assertNextLine("[IMPORTANT] Initialization Info: invalid_farms0.json is invalid.")
    }
}
