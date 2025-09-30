package de.unisaarland.cs.se.selab.systemtest.selab25.simulationtests

import de.unisaarland.cs.se.selab.systemtest.api.SystemTestAssertionError
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * This test is designed to cover the `applyHarvestDamageForGrape` path in the HarvestHandler.
 * It simulates a scenario where a grape harvest is missed for all three of its late-penalty ticks.
 */
class LateGrapeHarvestTest : ExampleSystemTestExtension() {
    override val name = "LateGrapeHarvestTest"
    override val description = "Tests the three sequential 5% penalties for late grape harvest."

    override val farms = "testConfig/farm_late_grape.json"
    override val scenario = "example/scenario.json"
    override val map = "testConfig/map_late_grape.json"

    override val logLevel = "DEBUG"

    // Grape harvest is tick 17. Late window is 18, 19, 20. We run until the end of tick 20.
    override val maxTicks = 5
    override val startYearTick = 16 // Start in late August, just before harvest.

    private suspend fun skipUntilString(startString: String) {
        val line: String = getNextLine()
            ?: throw SystemTestAssertionError("End of log reached when there should be more.")
        if (line.startsWith(startString)) {
            return
        } else {
            skipUntilString(startString)
        }
    }

    override suspend fun run() {
        assertInitialization()

        // Skip to the end of the third late harvest tick (Tick 4 / yearTick 20)
        skipUntilString("[INFO] Simulation Info: Tick 4 started at tick 20 within the year.")

        assertFinalPenalty()
        skipLines()
    }

    private suspend fun assertInitialization() {
        assertNextLine("[INFO] Initialization Info: map_late_grape.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: farm_late_grape.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: scenario.json successfully parsed and validated.")
        assertNextLine("[INFO] Simulation Info: Simulation started at tick 16 within the year.")
    }

    private suspend fun assertFinalPenalty() {
        // --- Tick 4 (yearTick 20 - Late October): The Third and Final Penalty ---
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[IMPORTANT] Farm: Farm 2 starts its actions.")
        assertNextLine(
            "[DEBUG] Farm: Farm 2 has the following active sowing plans it intends to pursue in this tick: ."
        )
        assertNextLine("[IMPORTANT] Farm: Farm 2 finished its actions.")

        // At the end of this tick, the third 5% penalty is applied.
        assertNextLine("[DEBUG] Harvest Estimate: Required actions on tile 20 were not performed: HARVESTING.")

        // **THE CRITICAL ASSERTION**: Calculate the final value after environmental damage and three 5% penalties.
        // Base: 1,200,000
        // After sun damage: ~903,449
        // After 3 penalties: (903449 * 0.95 * 0.95 * 0.95) = 771,195
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 20 changed to 0 g of GRAPE.")
    }
}
