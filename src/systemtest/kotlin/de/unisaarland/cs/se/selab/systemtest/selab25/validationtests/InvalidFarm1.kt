package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class InvalidFarm1 : ExampleSystemTestExtension() {
    override val name = "InvalidFarm1"
    override val description = "no machine to sow"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "sysFarm/invalid_farms1.json"
    override val scenario = "example/scenario.json"
    override val map = "example/map.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 0
    override val startYearTick = 1

    override suspend fun run() {
        assertNextLine("[INFO] Initialization Info: map.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: invalid_farms1.json successfully parsed and validated.")
    }
}
