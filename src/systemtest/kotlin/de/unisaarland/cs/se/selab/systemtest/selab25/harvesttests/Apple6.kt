package de.unisaarland.cs.se.selab.systemtest.selab25.harvesttests

import de.unisaarland.cs.se.selab.systemtest.api.SystemTestAssertionError
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class Apple6 : ExampleSystemTestExtension() {
    override val name = "Reset Apple Harvest 6"
    override val description = "reset estimate at November"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "example/farms.json"
    override val scenario = "example/scenario.json"
    override val map = "example/map.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 2
    override val startYearTick = 20

    override suspend fun run() {
        val estimateStart = "[INFO] Harvest Estimate"

        skipUntilString(estimateStart)
        assertCurrentLine("[INFO] Harvest Estimate: Harvest estimate on tile 1 changed to 0 g of APPLE.")

        skipUntilString(estimateStart)
        assertCurrentLine("[INFO] Harvest Estimate: Harvest estimate on tile 1 changed to 1530000 g of APPLE.")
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
