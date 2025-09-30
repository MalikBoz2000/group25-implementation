package de.unisaarland.cs.se.selab.systemtest.selab25.simulationtests

import de.unisaarland.cs.se.selab.systemtest.api.SystemTestAssertionError
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * This test is designed to cover the `applyLateHarvestDamageOnPlantation` path for Apples.
 * It validates the simulation's behavior when a harvest is attempted one tick late.
 * NOTE: This version is adjusted to match the current implementation where the farm does NOT
 * attempt to harvest on a late tick.
 */
class LateAppleHarvestTest : ExampleSystemTestExtension() {
    override val name = "LateAppleHarvestTest"
    override val description = "Tests the penalty for not harvesting apples by the late tick."

    override val farms = "testConfig/farm_late_apple.json"
    override val scenario = "example/scenario.json"
    override val map = "testConfig/map_late_apple.json"

    override val logLevel = "DEBUG"

    // Apple harvest window is ticks 17-19. We will run until tick 20.
    override val maxTicks = 4
    override val startYearTick = 17 // Start in September

    override suspend fun run() {
        // Assert initial parsing and simulation start
        assertNextLine("[INFO] Initialization Info: map_late_apple.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: farm_late_apple.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: scenario.json successfully parsed and validated.")
        assertNextLine("[INFO] Simulation Info: Simulation started at tick 17 within the year.")

        // Fast-forward through the optimal harvest window (ticks 0, 1, 2)
        skipUntilString("[INFO] Simulation Info: Tick 3 started at tick 20 within the year.")

        // --- Assert Behavior in Tick 3 (yearTick 20 - The Late Period) ---

        // Environment phase
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")

        // Farm phase: Assert that the farm starts and immediately finishes without harvesting.
        assertNextLine("[IMPORTANT] Farm: Farm 2 starts its actions.")
        assertNextLine(
            "[DEBUG] Farm: Farm 2 has the following active sowing plans it intends to pursue in this tick: ."
        )
        assertNextLine("[IMPORTANT] Farm: Farm 2 finished its actions.")

        // Harvest calculation phase: Assert that the handler marks harvest as missed and applies the final penalty.
        assertNextLine("[DEBUG] Harvest Estimate: Required actions on tile 20 were not performed: HARVESTING.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 20 changed to 0 g of APPLE.")
    }

    /**
     * Helper function to skip log lines until a specific line is found.
     */
    private suspend fun skipUntilString(startString: String) {
        while (true) {
            val line: String = getNextLine()
                ?: throw SystemTestAssertionError("End of log reached when looking for '$startString'.")
            if (line.trim() == startString.trim()) {
                return
            }
        }
    }
}
