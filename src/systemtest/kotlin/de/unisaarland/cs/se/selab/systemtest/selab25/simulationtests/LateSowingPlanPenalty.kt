package de.unisaarland.cs.se.selab.systemtest.selab25.simulationtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Tests the penalty for sowing a crop in its late window.
 * - Scenario starts in the first tick of June (yearTick 11).
 * - The preferred sowing window for potatoes is April/May.
 * - Sowing in June is one tick late and should incur a 20% penalty.
 */
class LateSowingPlanPenalty : ExampleSystemTestExtension() {
    override val name = "LateSowingPlanPenalty"
    override val description = "Tests the harvest penalty for late sowing"

    override val farms = "testConfig/farm_late_potato.json"
    override val scenario = "example/scenario.json"
    override val map = "testConfig/map_two.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 1

    // Start in the first tick of June (tick 11), one tick after the preferred May window.
    override val startYearTick = 11

    override suspend fun run() {
        // --- Test Execution ---
        assertInitialization()
        assertTick0()
        assertEndAndStatistics()
    }

    private suspend fun assertInitialization() {
        assertNextLine("[INFO] Initialization Info: map_two.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: farm_late_potato.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: scenario.json successfully parsed and validated.")
        assertNextLine("[INFO] Simulation Info: Simulation started at tick 11 within the year.")
    }

    private suspend fun assertTick0() {
        assertNextLine("[INFO] Simulation Info: Tick 0 started at tick 11 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[IMPORTANT] Farm: Farm 2 starts its actions.")
        assertNextLine(
            "[DEBUG] Farm: Farm 2 has the following active sowing plans it intends to pursue in this tick: 7."
        )

        // Action: Sowing potatoes on tile 43.
        assertNextLine("[IMPORTANT] Farm Action: Machine 2 performs SOWING on tile 43 for 6 days.")
        assertNextLine("[IMPORTANT] Farm Sowing: Machine 2 has sowed POTATO according to sowing plan 7.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 2 is finished and returns to the shed at 12.")
        assertNextLine("[IMPORTANT] Farm: Farm 2 finished its actions.")

        // Verification: Check if the harvest estimate is correctly reduced.
        // Base estimate for potatoes is 1,000,000g.
        // A 20% penalty for one late tick results in 800,000g.
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 43 changed to 720000 g of POTATO.")
    }

    private suspend fun assertEndAndStatistics() {
        assertNextLine("[IMPORTANT] Simulation Info: Simulation ended at tick 1.")
        assertNextLine("[IMPORTANT] Simulation Info: Simulation statistics are calculated.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Farm 2 collected 0 g of harvest.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of POTATO harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of WHEAT harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of OAT harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of PUMPKIN harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of APPLE harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of GRAPE harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of ALMOND harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of CHERRY harvested: 0 g.")
        assertNextLine(
            "[IMPORTANT] Simulation Statistics: Total harvest estimate still in fields and plantations: 720000 g."
        )
    }
}
