package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class ValidCloudMove : ExampleSystemTestExtension() {
    override val name = "ValidCloudMove"
    override val description = "Tests if the new merged cloud does its rain and movement after"

    override val farms = "testConfig/farm_seq_3.json"
    override val scenario = "testConfig/scenario_seq_3.json"
    override val map = "testConfig/map_seq_3.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 1
    override val startYearTick = 8

    override suspend fun run() {
        assertInitialization()
        assertSimulationStart()
        assertCloud3Movements()
        assertCloudUnionAndMovements()
        assertCloud10RainAndMovements()
        assertCloudDissipation()

        skipLines()
    }

    private suspend fun assertInitialization() {
        assertNextLine("[INFO] Initialization Info: map_seq_3.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: farm_seq_3.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: scenario_seq_3.json successfully parsed and validated.")
    }

    private suspend fun assertSimulationStart() {
        assertNextLine("[INFO] Simulation Info: Simulation started at tick 8 within the year.")
        assertNextLine("[INFO] Simulation Info: Tick 0 started at tick 8 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
    }

    private suspend fun assertCloud3Movements() {
        assertNextLine("[INFO] Cloud Movement: Cloud 3 with 4000 L water moved from tile 23 to tile 22.")
        assertNextLine("[INFO] Cloud Movement: Cloud 3 with 4000 L water moved from tile 22 to tile 21.")
        assertNextLine("[INFO] Cloud Movement: Cloud 3 with 4000 L water moved from tile 21 to tile 20.")
        assertNextLine("[INFO] Cloud Movement: Cloud 3 with 4000 L water moved from tile 20 to tile 18.")
    }

    private suspend fun assertCloudUnionAndMovements() {
        assertNextLine(
            "[IMPORTANT] Cloud Union: Clouds 5 and 3 united to cloud 10 with 6000 L water and duration -1 on tile 18."
        )
        assertNextLine("[INFO] Cloud Movement: Cloud 9 with 4500 L water moved from tile 12 to tile 10.")
        assertNextLine("[DEBUG] Cloud Movement: On tile 12, the amount of sunlight is 137.")
        assertNextLine("[INFO] Cloud Movement: Cloud 9 with 4500 L water moved from tile 10 to tile 9.")
        assertNextLine("[DEBUG] Cloud Movement: On tile 10, the amount of sunlight is 137.")
        assertNextLine("[INFO] Cloud Movement: Cloud 9 with 4500 L water moved from tile 9 to tile 8.")
        assertNextLine("[INFO] Cloud Movement: Cloud 9 with 4500 L water moved from tile 8 to tile 6.")
    }

    private suspend fun assertCloud10RainAndMovements() {
        assertNextLine("[IMPORTANT] Cloud Rain: Cloud 10 on tile 18 rained down 100 L water.")
        assertNextLine("[INFO] Cloud Movement: Cloud 10 with 5900 L water moved from tile 18 to tile 17.")
        assertNextLine("[DEBUG] Cloud Movement: On tile 18, the amount of sunlight is 137.")
        assertNextLine("[IMPORTANT] Cloud Rain: Cloud 10 on tile 17 rained down 100 L water.")
        assertNextLine("[INFO] Cloud Movement: Cloud 10 with 5800 L water moved from tile 17 to tile 150.")
        assertNextLine("[DEBUG] Cloud Movement: On tile 17, the amount of sunlight is 137.")
        assertNextLine("[IMPORTANT] Cloud Rain: Cloud 10 on tile 150 rained down 100 L water.")
        assertNextLine("[INFO] Cloud Movement: Cloud 10 with 5700 L water moved from tile 150 to tile 16.")
        assertNextLine("[DEBUG] Cloud Movement: On tile 150, the amount of sunlight is 137.")
    }

    private suspend fun assertCloudDissipation() {
        assertNextLine("[INFO] Cloud Dissipation: Cloud 10 got stuck on tile 16.")
        assertNextLine("[INFO] Cloud Dissipation: Cloud 10 dissipates on tile 16.")
    }
}
