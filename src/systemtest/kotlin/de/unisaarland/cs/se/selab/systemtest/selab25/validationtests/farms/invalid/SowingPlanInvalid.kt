package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.farms.invalid

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class SowingPlanInvalid : ExampleSystemTestExtension() {
    override val name = "Sowing plan has both tiles and location radius"
    override val description = "tests sowing plan stage in farm parser"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "farm_json/farm_invalid_sowing.json"
    override val scenario = "example/scenario.json"
    override val map = "testConfig/map_two.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 0
    override val startYearTick = 1

    override suspend fun run() {
        skipLines(1)
        assertNextLine(
            "[IMPORTANT] Initialization Info: farm_invalid_sowing.json is invalid."
        )
    }
}
