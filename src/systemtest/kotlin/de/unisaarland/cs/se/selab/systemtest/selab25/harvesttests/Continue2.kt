package de.unisaarland.cs.se.selab.systemtest.selab25.harvesttests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class Continue2 : ExampleSystemTestExtension() {
    override val name = "Can't return after Harvesting"
    override val description = "Can't return after Harvesting"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "harvest/continue3_farm.json"
    override val scenario = "example/scenario.json"
    override val map = "harvest/continue3_map.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 1
    override val startYearTick = 18

    override suspend fun run() {
        skipLines(10)
        assertNextLine("[IMPORTANT] Farm Machine: Machine 0 is finished but failed to return.")
        skipLines()
    }
}
