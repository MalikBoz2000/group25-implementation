package de.unisaarland.cs.se.selab.systemtest.selab25.environmenttests

import de.unisaarland.cs.se.selab.systemtest.api.SystemTestAssertionError
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class CloudMovementVersion4 : ExampleSystemTestExtension() {
    override val name = "CloudMovementVersion4"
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
        assertNextLine("[INFO] Initialization Info: map_medium.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: farm_one.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: scenario_medium_withClouds.json successfully parsed and validated.")

        // Tick 0 header
        assertNextLine("[INFO] Simulation Info: Simulation started at tick 8 within the year.")
        assertNextLine("[INFO] Simulation Info: Tick 0 started at tick 8 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")

        // Cloud phase (tick 0)
        assertNextLine("[INFO] Cloud Movement: Cloud 0 with 3500 L water moved from tile 8 to tile 4.")
        assertNextLine("[DEBUG] Cloud Movement: On tile 8, the amount of sunlight is 137.")
        assertNextLine("[INFO] Cloud Movement: Cloud 0 with 3500 L water moved from tile 4 to tile 3.")
        assertNextLine("[DEBUG] Cloud Movement: On tile 4, the amount of sunlight is 137.")
        assertNextLine("[INFO] Cloud Movement: Cloud 0 with 3500 L water moved from tile 3 to tile 2.")
        assertNextLine("[DEBUG] Cloud Movement: On tile 3, the amount of sunlight is 137.")
        assertNextLine("[IMPORTANT] Cloud Rain: Cloud 1 on tile 21 rained down 70 L water.")
        assertNextLine("[DEBUG] Cloud Position: Cloud 1 is on tile 21, where the amount of sunlight is 90.")
        assertNextLine("[DEBUG] Cloud Position: Cloud 0 is on tile 2, where the amount of sunlight is 90.")

        // Skip farm
        skipUntilString("[INFO] Simulation Info: Tick 1 started at tick 9 within the year.")

        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")

        assertNextLine("[DEBUG] Cloud Position: Cloud 1 is on tile 21, where the amount of sunlight is 118.")
        assertNextLine("[DEBUG] Cloud Position: Cloud 0 is on tile 2, where the amount of sunlight is 118.")

        skipLines()
    }
}
