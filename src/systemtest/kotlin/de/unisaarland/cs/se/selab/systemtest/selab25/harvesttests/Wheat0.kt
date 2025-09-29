package de.unisaarland.cs.se.selab.systemtest.selab25.harvesttests

import de.unisaarland.cs.se.selab.systemtest.api.SystemTestAssertionError
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class Wheat0 : ExampleSystemTestExtension() {
    override val name = "Sowing Wheat 0"
    override val description = "Just let wheat grow"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "harvest/wheat1_farms.json"
    override val scenario = "example/scenario.json"
    override val map = "harvest/wheat1_map.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 20
    override val startYearTick = 20

    override suspend fun run() {
        // tick 0: Sowing at late October
        // tick 1-2: November, no change
        // tick 3: early December, missed WEEDING
        skipUntilString("[INFO] Harvest Estimate")
        assertCurrentLine("[INFO] Harvest Estimate: Harvest estimate on tile 2 changed to 1350000 g of WHEAT.")
        // tick 4-8: late December - late February
        skipLines()
    }

    private suspend fun skipUntilString(startString: String): String {
        val line: String = getNextLine()
            ?: throw SystemTestAssertionError("End of log reached when there should be more.")
        return if (line.startsWith(startString)) {
            line
        } else {
            skipUntilString(startString)
        }
    }
}
