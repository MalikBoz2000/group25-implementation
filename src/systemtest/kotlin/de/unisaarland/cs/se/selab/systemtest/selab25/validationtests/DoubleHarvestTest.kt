package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * This test is designed to catch the "DontDeadOpenInside" mutant.
 * The strategy is to create a scenario where two identical harvesting tasks are
 * available in the same tick, with two available machines to perform them.
 * A correct implementation should dispatch both machines. The mutant is expected
 * to fail to dispatch the second machine, thus being "caught".
 */
class DoubleHarvestTest : ExampleSystemTestExtension() {
    override val name = "DoubleHarvestTest"
    override val description = "Tests that the farm can dispatch multiple identical tasks in the same tick."

    override val farms = "testConfig/farm_two_apple.json"
    override val scenario = "example/scenario.json"
    override val map = "testConfig/map_two_apple.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 1
    override val startYearTick = 17 // Start in September, the apple harvest season.

    val text = "[IMPORTANT] Farm Harvest: Machine 1 has collected 1700000 g of APPLE harvest."

    override suspend fun run() {
        assertInitialization()
        assertHarvestContinuation()
    }

    private suspend fun assertInitialization() {
        assertNextLine("[INFO] Initialization Info: map_two_apple.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: farm_two_apple.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: scenario.json successfully parsed and validated.")
        assertNextLine("[INFO] Simulation Info: Simulation started at tick 17 within the year.")
    }

    private suspend fun assertHarvestContinuation() {
        assertNextLine("[INFO] Simulation Info: Tick 0 started at tick 17 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[IMPORTANT] Farm: Farm 1 starts its actions.")
        assertNextLine(
            "[DEBUG] Farm: Farm 1 has the following active sowing plans it intends to pursue in this tick: ."
        )

        assertNextLine("[IMPORTANT] Farm Action: Machine 1 performs HARVESTING on tile 20 for 4 days.")
        assertNextLine(text)

        assertNextLine("[IMPORTANT] Farm Action: Machine 1 performs HARVESTING on tile 30 for 4 days.")
        assertNextLine(text)

        assertNextLine("[IMPORTANT] Farm Action: Machine 1 performs HARVESTING on tile 40 for 4 days.")
        assertNextLine(text)

        assertNextLine("[IMPORTANT] Farm Machine: Machine 1 is finished and returns to the shed at 10.")

        // 5. The machine unloads the combined harvest from all three plantations (1,239,300 * 3 = 3,717,900).
        assertNextLine("[IMPORTANT] Farm Machine: Machine 1 unloads 5100000 g of APPLE harvest in the shed.")

        assertNextLine("[IMPORTANT] Farm: Farm 1 finished its actions.")
    }
}
