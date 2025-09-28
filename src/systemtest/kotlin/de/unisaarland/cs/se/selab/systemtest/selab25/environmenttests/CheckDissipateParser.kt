package de.unisaarland.cs.se.selab.systemtest.selab25.environmenttests

import de.unisaarland.cs.se.selab.systemtest.api.SystemTestAssertionError
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class CheckDissipateParser : ExampleSystemTestExtension() {
    override val name = "CheckParserScenariofordis" // check parser
    override val description = "Checks if cloud created on village dissipates"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "testConfig/farm_seq_3.json"
    override val scenario = "testConfig/one_cloud.json"
    override val map = "testConfig/map_seq_3.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 1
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
        skipLines(2)
        assertNextLine("[INFO] Initialization Info: scenario_medium_withClouds.json successfully parsed and validated.")
    }
}
