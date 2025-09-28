package de.unisaarland.cs.se.selab.systemtest.selab25.environmenttests

import de.unisaarland.cs.se.selab.systemtest.api.SystemTestAssertionError
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class CloudMovementVersion1 : ExampleSystemTestExtension() {
    override val name = "CloudMovementVersion1"
    override val description = "2 clouds, no incidents, medium map"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "testConfig/farm_one.json"
    override val scenario = "testConfig/scenario_medium_withClouds.json"
    override val map = "testConfig/map_medium.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 3
    override val startYearTick = 8

    private suspend fun skipUntilString(startString: String): String {
        val line: String = getNextLine()
            ?: throw SystemTestAssertionError("End of log reached when there should be more.")
        return if (line.startsWith(startString)) {
            line
        } else {
            skipUntilString(startString)
        }
    }

    override suspend fun run() {
        // Check if the files are valid only

        assertNextLine("[INFO] Initialization Info: map_medium.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: farm_one.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: scenario_medium_withClouds.json successfully parsed and validated.")
        skipLines()
    }
}
