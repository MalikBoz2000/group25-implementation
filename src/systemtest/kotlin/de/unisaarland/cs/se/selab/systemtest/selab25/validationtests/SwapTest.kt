package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class SwapTest : ExampleSystemTestExtension() {
    override val name = "SwapTest"
    override val description =
        " tests that machine location and farm are correct"

    override val farms = "testConfig/farm_swap.json"
    override val scenario = "example/scenario.json"
    override val map = "testConfig/map_swap.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 0
    override val startYearTick = 1

    override suspend fun run() {
        assertNextLine(
            "[INFO] Initialization Info: map_swap.json successfully parsed and validated."
        )
        assertNextLine(
            "[IMPORTANT] Initialization Info: farm_swap.json is invalid."
        )
    }
}
