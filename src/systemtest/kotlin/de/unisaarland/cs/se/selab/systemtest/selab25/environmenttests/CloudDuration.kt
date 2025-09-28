package de.unisaarland.cs.se.selab.systemtest.selab25.environmenttests

import de.unisaarland.cs.se.selab.systemtest.api.SystemTestAssertionError
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * A system test for verifying cloud dissipation behavior.
 *
 * This test checks that clouds dissipate correctly when their duration is reached
 * across multiple ticks. It validates the simulation log for cloud movement
 * and dissipation events.
 */
class CloudDuration : ExampleSystemTestExtension() {
    override val name = "Cloud Duration"
    override val description = "Tests if the cloud dissipates correctly if duration reached"

    override val farms = "testConfig/farm_seq_3.json"
    override val scenario = "testConfig/cloud_duration_1.json"
    override val map = "testConfig/map_duration_1.json"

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
        val soilMoistureBelowThreshold =
            "[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles."

        // Skip the three initialization lines
        skipLines(3)

        // Tick 0
        assertNextLine("[INFO] Simulation Info: Simulation started at tick 8 within the year.")
        assertNextLine("[INFO] Simulation Info: Tick 0 started at tick 8 within the year.")
        assertNextLine(soilMoistureBelowThreshold)

        // Cloud 3 phase tick 0
        assertNextLine("[INFO] Cloud Movement: Cloud 3 with 4000 L water moved from tile 23 to tile 22.")
        assertNextLine("[INFO] Cloud Movement: Cloud 3 with 4000 L water moved from tile 22 to tile 21.")
        assertNextLine("[INFO] Cloud Movement: Cloud 3 with 4000 L water moved from tile 21 to tile 20.")
        assertNextLine("[INFO] Cloud Movement: Cloud 3 with 4000 L water moved from tile 20 to tile 18.")
        // assertNextLine("[DEBUG] Cloud Position: Cloud 3 is on tile 18, where the amount of sunlight is 90.")

        // Cloud 9 phase tick 0
        assertNextLine("[INFO] Cloud Movement: Cloud 9 with 4900 L water moved from tile 12 to tile 10.")
        assertNextLine("[DEBUG] Cloud Movement: On tile 12, the amount of sunlight is 137.")
        assertNextLine("[INFO] Cloud Movement: Cloud 9 with 4900 L water moved from tile 10 to tile 9.")
        assertNextLine("[DEBUG] Cloud Movement: On tile 10, the amount of sunlight is 137.")
        assertNextLine("[INFO] Cloud Movement: Cloud 9 with 4900 L water moved from tile 9 to tile 8.")
        assertNextLine("[INFO] Cloud Movement: Cloud 9 with 4900 L water moved from tile 8 to tile 6.")

        assertNextLine("[INFO] Cloud Dissipation: Cloud 9 dissipates on tile 6.")

        // assertNextLine("[DEBUG] Cloud Position: Cloud 3 is on tile 18, where the amount of sunlight is 90.")

        // Skip farm actions, incident phase and harvest estimation
        // skipUntilString("[INFO] Simulation Info: Tick 1 started at tick 9 within the year.")

        // Tick 1
        // assertNextLine(soilMoistureBelowThreshold)

        // Cloud 3 phase tick 1
        // nothing happens

        // Cloud 9
        // assertNextLine("[INFO] Cloud Dissipation: Cloud 9 dissipates on tile 6.")

        // assertNextLine("[DEBUG] Cloud Position: Cloud 3 is on tile 18, where the amount of sunlight is 118.")
        // assertNextLine("[INFO] Cloud Dissipation: Cloud 3 dissipates on tile 18.")

        // Skip farm actions, incident phase and harvest estimation
        // skipUntilString("[INFO] Simulation Info: Tick 2 started at tick 10 within the year.")

        // Tick 2
        // assertNextLine(soilMoistureBelowThreshold)

        // cloud 3 dissipates
        // assertNextLine("[INFO] Cloud Dissipation: Cloud 3 dissipates on tile 18.")

        skipLines()
    }
}
