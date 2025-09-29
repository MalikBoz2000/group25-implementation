package de.unisaarland.cs.se.selab.systemtest.selab25.simulationtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * This test is designed to find the "AllThatMeatAndNoPotatoes" mutant.
 * It creates a situation where the farm has a high-priority task (sow Wheat) but no machine
 * that is compatible with both the action (SOWING) and the plant (WHEAT).
 *
 * - A correct implementation will recognize that the task is impossible and perform no actions.
 * - The mutant might fail this check, leading to incorrect behavior or a crash.
 */
class ActionPlantMismatchTest : ExampleSystemTestExtension() {
    override val name = "ActionPlantMismatchTest"
    override val description = "Tests that the farm does nothing when it lacks a compatible machine for a task."

    override val farms = "testConfig/farm_mismatch.json"
    override val scenario = "example/scenario.json" // A blank scenario is fine
    override val map = "testConfig/map_potato_trap.json" // Reusing this map is fine

    override val logLevel = "DEBUG"
    override val maxTicks = 1
    override val startYearTick = 19 // Start in October, the wheat sowing season

    override suspend fun run() {
        assertInitialization()
        assertNoActionIsPerformed()
    }

    private suspend fun assertInitialization() {
        skipLines(3)
        assertNextLine("[INFO] Simulation Info: Simulation started at tick 19 within the year.")
    }

    private suspend fun assertNoActionIsPerformed() {
        assertNextLine("[INFO] Simulation Info: Tick 0 started at tick 19 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[IMPORTANT] Farm: Farm 2 starts its actions.")
        assertNextLine(
            "[DEBUG] Farm: Farm 2 has the" +
                " following active sowing plans it intends to pursue in this tick: 1."
        )

        // **THE CRITICAL ASSERTION**: The farm has no machine that can sow Wheat.
        // It should immediately finish its actions without dispatching any machines.
        // A mutant might try to dispatch a machine here, which would cause the test to fail.
        assertNextLine("[IMPORTANT] Farm: Farm 2 finished its actions.")
    }
}
