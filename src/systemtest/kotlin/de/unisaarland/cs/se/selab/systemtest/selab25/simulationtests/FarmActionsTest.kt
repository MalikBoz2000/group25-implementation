package de.unisaarland.cs.se.selab.systemtest.selab25.simulationtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class FarmActionsTest : ExampleSystemTestExtension() {
    override val name = "FarmActionsTest"
    override val description = "Tests if actions are performed correctly"

    override val farms = "testConfig/farm_two.json"
    override val scenario = "example/scenario.json"
    override val map = "testConfig/map_two.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 1
    override val startYearTick = 19

    override suspend fun run() {
        assertInitialization()

        assertNextLine("[INFO] Simulation Info: Simulation started at tick 19 within the year.")
        assertNextLine("[INFO] Simulation Info: Tick 0 started at tick 19 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[IMPORTANT] Farm: Farm 2 starts its actions.")

        assertFarmActions()

        skipLines()
    }

    private suspend fun assertInitialization() {
        assertNextLine("[INFO] Initialization Info: map_two.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: farm_two.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: scenario.json successfully parsed and validated.")
    }
    private suspend fun assertFarmActions() {
        val m1sowed = "[IMPORTANT] Farm Sowing: Machine 1 has sowed WHEAT according to sowing plan 3."
        assertNextLine(
            "[DEBUG] Farm: Farm 2 has the following active sowing plans it intends to pursue in this tick: 3."
        )
        assertNextLine("[IMPORTANT] Farm Action: Machine 1 performs SOWING on tile 40 for 4 days.")
        assertNextLine(m1sowed)
        assertNextLine("[IMPORTANT] Farm Action: Machine 1 performs SOWING on tile 44 for 4 days.")
        assertNextLine(m1sowed)
        assertNextLine("[IMPORTANT] Farm Action: Machine 1 performs SOWING on tile 48 for 4 days.")
        assertNextLine(m1sowed)
        assertNextLine("[IMPORTANT] Farm Machine: Machine 1 is finished and returns to the shed at 12.")
    }
}
