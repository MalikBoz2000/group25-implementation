package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class ValidCloudMove1 : ExampleSystemTestExtension() {
    override val name = "ValidCloudMove1"
    override val description = "Tests if the new merged cloud does its rain and movement after"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "testConfig/farm_seq_3.json"
    override val scenario = "testConfig/scenario_seq_3.json"
    override val map = "testConfig/map_seq_3.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 1
    override val startYearTick = 8

    override suspend fun run() {
        assertNextLine(
            "[INFO] Initialization Info: map_seq_3.json successfully parsed and validated."
        )
        assertNextLine(
            "[INFO] Initialization Info: farm_seq_3.json successfully parsed and validated."
        )
        assertNextLine(
            "[INFO] Initialization Info: scenario_seq_3.json successfully parsed and validated."
        )
        assertNextLine(
            "[INFO] Simulation Info: Simulation started at tick 8 within the year."
        )
        assertNextLine(
            "[INFO] Simulation Info: Tick 0 started at tick 8 within the year."
        )
        assertNextLine(
            "[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles."
        )
        assertNextLine(
            "[INFO] Cloud Movement: Cloud 3 with 4000 L water moved from tile 23 to tile 22."
        )
        assertNextLine(
            "[INFO] Cloud Movement: Cloud 3 with 4000 L water moved from tile 22 to tile 21."
        )
        assertNextLine(
            "[INFO] Cloud Movement: Cloud 3 with 4000 L water moved from tile 21 to tile 20."
        )
        assertNextLine(
            "[INFO] Cloud Movement: Cloud 3 with 4000 L water moved from tile 20 to tile 18."
        )
        assertNextLine(
            "[IMPORTANT] Cloud Union: Clouds 5 and 3 united to cloud 10 with 6000 L water and duration -1 on tile 18."
        )
        skipLines()
    }
}
