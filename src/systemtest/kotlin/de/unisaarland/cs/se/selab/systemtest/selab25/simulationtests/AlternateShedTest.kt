package de.unisaarland.cs.se.selab.systemtest.selab25.simulationtests

import de.unisaarland.cs.se.selab.systemtest.api.SystemTestAssertionError
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * This test is designed to find mutants like "HomeIsWhereYourShedIs".
 * It creates a scenario where a machine's primary return path to its home shed is blocked,
 * but an alternate shed is available.
 *
 * - A correct implementation will find the alternate path and return to the second shed.
 * - A mutant that is only aware of its "home" shed will fail to find a path and get stuck.
 */
class AlternateShedTest : ExampleSystemTestExtension() {
    override val name = "AlternateShedTest"
    override val description = "Tests that a machine can find an alternate shed."

    override val farms = "testConfig/farm_alternate_shed.json"
    override val scenario = "example/scenario.json"
    override val map = "testConfig/map_alternate_shed.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 9 // Run from May (tick 9) to end of September (tick 17).
    override val startYearTick = 9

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
        assertInitialization()
        assertSowing()

        // Skip to the harvest tick in September.
        skipUntilString("[INFO] Simulation Info: Tick 8 started at tick 17 within the year.")

        assertHarvestAndReturnToAlternateShed()
    }

    private suspend fun assertInitialization() {
        assertNextLine("[INFO] Initialization Info: map_alternate_shed.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: farm_alternate_shed.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: scenario.json successfully parsed and validated.")
        assertNextLine("[INFO] Simulation Info: Simulation started at tick 9 within the year.")
    }

    private suspend fun assertSowing() {
        assertNextLine("[INFO] Simulation Info: Tick 0 started at tick 9 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[IMPORTANT] Farm: Farm 2 starts its actions.")
        assertNextLine(
            "[DEBUG] Farm: Farm 2 has the following active sowing plans it intends to pursue in this tick: 1."
        )
        assertNextLine("[IMPORTANT] Farm Action: Machine 1 performs SOWING on tile 54 for 4 days.")
        assertNextLine("[IMPORTANT] Farm Sowing: Machine 1 has sowed POTATO according to sowing plan 1.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 1 is finished and returns to the shed at 12.")
        assertNextLine("[IMPORTANT] Farm: Farm 2 finished its actions.")
    }

    private suspend fun assertHarvestAndReturnToAlternateShed() {
        // --- Tick 8 (yearTick 17): The Harvest and The Choice ---
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 1 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[IMPORTANT] Farm: Farm 2 starts its actions.")
        assertNextLine(
            "[DEBUG] Farm: Farm 2 has the following active sowing plans it intends to pursue in this tick: ."
        )
        // THE FIX: Correctly assert that MACHINE 1 performs the harvest.
        assertNextLine("[IMPORTANT] Farm Action: Machine 1 performs HARVESTING on tile 54 for 4 days.")
        skipLines(1) // Skip the harvest amount line, as it can vary and is not the focus of this test.

        // **THE CRITICAL ASSERTION**: The path to shed 12 is blocked. A correct implementation
        // finds the alternate path to shed 207. A mutant will fail here and log "failed to return".
        assertNextLine("[IMPORTANT] Farm Machine: Machine 1 is finished and returns to the shed at 207.")
    }
}
