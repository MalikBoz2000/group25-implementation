package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class InvalidFarm4 : ExampleSystemTestExtension() {
    override val name = "InvalidFarm4"
    override val description = "plan contains field of other farm"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "sysFarm/invalid_farms4.json"
    override val scenario = "example/scenario.json"
    override val map = "sysFarm/invalid_map4.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 0
    override val startYearTick = 1

    override suspend fun run() {
        assertNextLine("[INFO] Initialization Info: invalid_map4.json successfully parsed and validated.")
        assertNextLine("[IMPORTANT] Initialization Info: invalid_farms4.json is invalid.")
    }
}
