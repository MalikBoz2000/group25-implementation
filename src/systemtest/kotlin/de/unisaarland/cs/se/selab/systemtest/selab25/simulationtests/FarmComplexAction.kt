package de.unisaarland.cs.se.selab.systemtest.selab25.simulationtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Tests a complex scenario with multiple machines and sowing plans.
 * It validates:
 * - Sowing plan prioritization (by ID).
 * - Machine selection (lowest duration, then ID).
 * - Action continuation failure due to distance.
 * - Correct machine dispatch cycles.
 */
class FarmComplexAction : ExampleSystemTestExtension() {
    override val name = "FarmComplexAction"
    override val description = "Tests complex farm action selection and execution"

    override val farms = "testConfig/farm_complex.json"
    override val scenario = "example/scenario.json"
    override val map = "testConfig/map_two.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 1

    // Start in October (tick 19), the sowing window for Wheat.
    // This is late for Potatoes, which tests the penalty logic.
    override val startYearTick = 19

    override suspend fun run() {
        assertInitialization()
        assertTick0()
        assertEndAndStatistics()
    }

    private suspend fun assertInitialization() {
        assertNextLine("[INFO] Initialization Info: map_two.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: farm_complex.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: scenario.json successfully parsed and validated.")
        assertNextLine("[INFO] Simulation Info: Simulation started at tick 19 within the year.")
    }

    private suspend fun assertTick0() {
        assertNextLine("[INFO] Simulation Info: Tick 0 started at tick 19 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[IMPORTANT] Farm: Farm 2 starts its actions.")
        assertNextLine(
            "[DEBUG] Farm: Farm 2 has the following active sowing plans it intends to pursue in this tick: 5,6."
        )

        // --- Action 1: Sowing Plan 5 (Wheat on tile 40) ---
        // Machine 3 is chosen (duration 7) over Machine 1 (duration 8).
        assertNextLine("[IMPORTANT] Farm Action: Machine 3 performs SOWING on tile 40 for 7 days.")
        assertNextLine("[IMPORTANT] Farm Sowing: Machine 3 has sowed WHEAT according to sowing plan 5.")
        // Machine returns because tile 48 is too far to continue (> 2 tiles away).
        assertNextLine("[IMPORTANT] Farm Machine: Machine 3 is finished and returns to the shed at 12.")

        // --- Action 2: Sowing Plan 5 (Wheat on tile 48) ---
        // A new dispatch cycle begins. Machine 3 is chosen again as it's available and the best option.
        assertNextLine("[IMPORTANT] Farm Action: Machine 1 performs SOWING on tile 48 for 8 days.")
        assertNextLine("[IMPORTANT] Farm Sowing: Machine 1 has sowed WHEAT according to sowing plan 5.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 1 is finished and returns to the shed at 12.")

        assertNextLine("[IMPORTANT] Farm: Farm 2 finished its actions.")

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
            "[IMPORTANT] Simulation Statistics: Total harvest estimate still in fields and plantations: 3000000 g."
        )
    }
}
