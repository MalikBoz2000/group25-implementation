package de.unisaarland.cs.se.selab.systemtest.selab25.simulationtests

import de.unisaarland.cs.se.selab.systemtest.selab25.SystemTestRegistration.assertEventually
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * This test is designed to find the "Multitalent" mutant.
 * It creates a situation where the farm must choose between a slow, multi-purpose machine
 * and a fast, specialist machine for a high-priority sowing task.
 *
 * - A correct implementation will choose the faster specialist machine.
 * - The mutant might incorrectly choose the slower machine due to flawed capability checks.
 */
class SowingSpecialistTest : ExampleSystemTestExtension() {
    override val name = "SowingSpecialistTest"
    override val description = "Tests that the farm chooses the optimal specialist machine for sowing."

    override val farms = "testConfig/farm_specialist.json"
    override val scenario = "example/scenario.json" // A blank scenario is fine
    override val map = "testConfig/map_potato_trap.json" // Reusing this map is fine

    override val logLevel = "DEBUG"
    override val maxTicks = 1
    override val startYearTick = 19 // Start in October, the wheat sowing season

    override suspend fun run() {
        assertInitialization()
        assertCorrectMachineDispatch()
    }

    private suspend fun assertInitialization() {
        assertEventually("[INFO] Simulation Info: Simulation started at tick 19 within the year.")
    }

    private suspend fun assertCorrectMachineDispatch() {
        assertNextLine("[INFO] Simulation Info: Tick 0 started at tick 19 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[IMPORTANT] Farm: Farm 2 starts its actions.")
        // The farm should see both plans, but prioritize plan 1 (Wheat) because it has the lower ID.
        assertNextLine(
            "[DEBUG] Farm: Farm 2 has the" +
                " following active sowing plans it intends to pursue in this tick: 1,2."
        )

        // **THE CRITICAL ASSERTION**: For the Wheat plan, the farm must choose the faster Machine 2.
        // The mutant will fail here if it chooses the slower Machine 1.
        assertNextLine("[IMPORTANT] Farm Action: Machine 2 performs SOWING on tile 40 for 4 days.")
    }
}
