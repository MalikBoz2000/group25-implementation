package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class InvalidFarm3 : ExampleSystemTestExtension() {
    override val name = "InvalidFarm3"
    override val description = "one of them not field"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "sysFarm/invalid_farms3.json"
    override val scenario = "example/scenario.json"
    override val map = "example/map.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 0
    override val startYearTick = 1

    override suspend fun run() {
        assertNextLine("[INFO] Initialization Info: map.json successfully parsed and validated.")
        assertNextLine("[IMPORTANT] Initialization Info: invalid_farms3.json is invalid.")
    }
}
