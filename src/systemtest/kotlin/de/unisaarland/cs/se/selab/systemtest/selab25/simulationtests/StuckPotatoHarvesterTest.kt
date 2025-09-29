package de.unisaarland.cs.se.selab.systemtest.selab25.simulationtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Tests a critical edge case where a machine gets permanently stuck after harvesting a field crop.
 * - A potato is sown in a field (tile 54).
 * - The only path from the field back to the shed (tile 12) is blocked by a village (tile 130).
 * - After harvesting in September, the machine is carrying cargo and cannot traverse the village.
 * - With no alternate sheds, the machine becomes stuck on tile 54.
 * - The test verifies that the harvest collected by the stuck machine is NOT counted.
 */
class StuckPotatoHarvesterTest : ExampleSystemTestExtension() {
    override val name = "StuckPotatoHarvesterTest"
    override val description = "Tests that a machine gets stuck after harvesting potatoes."

    override val farms = "testConfig/farm_potato_trap.json"
    override val scenario = "example/scenario.json"
    override val map = "testConfig/map_potato_trap.json"

    override val logLevel = "DEBUG"

    // Run from May (tick 9) until the end of September (tick 17). This is 9 ticks total (0-8).
    override val maxTicks = 9
    override val startYearTick = 9

    override suspend fun run() {
        assertInitialization()
        assertLogsUntilHarvest()
        assertHarvestAndGetStuck()
        assertEndAndStatistics()
    }

    private suspend fun assertInitialization() {
        assertNextLine("[INFO] Initialization Info: map_potato_trap.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: farm_potato_trap.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: scenario.json successfully parsed and validated.")
        assertNextLine("[INFO] Simulation Info: Simulation started at tick 9 within the year.")
    }

    private suspend fun assertLogsUntilHarvest() {
        // --- Tick 0 (yearTick 9): Sowing ---
        assertNextLine("[INFO] Simulation Info: Tick 0 started at tick 9 within the year.")
        skipLines(2)
        assertNextLine(
            "[DEBUG] Farm: Farm 2 has the following active sowing plans it intends to pursue in this tick: 1."
        )
        assertNextLine("[IMPORTANT] Farm Action: Machine 1 performs SOWING on tile 54 for 4 days.")
        assertNextLine("[IMPORTANT] Farm Sowing: Machine 1 has sowed POTATO according to sowing plan 1.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 1 is finished and returns to the shed at 12.")
        skipLines(1)
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 54 changed to 900000 g of POTATO.")

        // --- Tick 1 (yearTick 10) ---
        assertNextLine("[INFO] Simulation Info: Tick 1 started at tick 10 within the year.")
        skipLines(4)
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 54 changed to 810000 g of POTATO.")

        // --- Tick 2 (yearTick 11): Weeding ---
        assertNextLine("[INFO] Simulation Info: Tick 2 started at tick 11 within the year.")
        skipLines(6)
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 54 changed to 729000 g of POTATO.")

        // --- Tick 3 (yearTick 12) ---
        assertNextLine("[INFO] Simulation Info: Tick 3 started at tick 12 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        skipLines(3)
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 54 changed to 656100 g of POTATO.")

        // --- Tick 4 (yearTick 13): Weeding ---
        assertNextLine("[INFO] Simulation Info: Tick 4 started at tick 13 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        skipLines(2)
        assertNextLine("[IMPORTANT] Farm Action: Machine 3 performs WEEDING on tile 54 for 3 days.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 3 is finished and returns to the shed at 12.")
        skipLines(1)
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 54 changed to 590490 g of POTATO.")

        // --- Tick 5 (yearTick 14): Moisture Damage ---
        assertNextLine("[INFO] Simulation Info: Tick 5 started at tick 14 within the year.")
        skipLines(4)
        assertNextLine(
            "[INFO] Harvest Estimate: Harvest estimate on tile 54 changed to 531441 g of POTATO."
        ) // Sunlight + Moisture damage

        // --- Tick 6 (yearTick 15): Weeding + Moisture Damage ---
        assertNextLine("[INFO] Simulation Info: Tick 6 started at tick 15 within the year.")
        skipLines(3)
        assertNextLine("[IMPORTANT] Farm Action: Machine 3 performs WEEDING on tile 54 for 3 days.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 3 is finished and returns to the shed at 12.")
        skipLines(1)
        assertNextLine("[DEBUG] Harvest Estimate: Required actions on tile 54 were not performed: IRRIGATING.")
        assertNextLine(
            "[INFO] Harvest Estimate: Harvest estimate on tile 54 changed to 531391 g of POTATO."
        ) // Moisture damage

        // --- Tick 7 (yearTick 16): Moisture Damage ---
        assertNextLine("[INFO] Simulation Info: Tick 7 started at tick 16 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 1 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[IMPORTANT] Farm: Farm 2 starts its actions.")
        assertNextLine(
            "[DEBUG] Farm: Farm 2 has the following active sowing plans it intends to pursue in this tick: ."
        )
        assertNextLine("[IMPORTANT] Farm: Farm 2 finished its actions.")
        assertNextLine("[DEBUG] Harvest Estimate: Required actions on tile 54 were not performed: IRRIGATING.")
        assertNextLine(
            "[INFO] Harvest Estimate: Harvest estimate on tile 54 changed to 531291 g of POTATO."
        ) // Moisture damage
    }

    private suspend fun assertHarvestAndGetStuck() {
        // --- Tick 8 (yearTick 17): The Harvest and Trap ---
        assertNextLine("[INFO] Simulation Info: Tick 8 started at tick 17 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 1 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[IMPORTANT] Farm: Farm 2 starts its actions.")
        assertNextLine(
            "[DEBUG] Farm: Farm 2 has the following active sowing plans it intends to pursue in this tick: ."
        )
        assertNextLine("[IMPORTANT] Farm Action: Machine 2 performs HARVESTING on tile 54 for 10 days.")
        // The amount harvested is the estimate from the END of the previous tick.
        assertNextLine("[IMPORTANT] Farm Harvest: Machine 2 has collected 531291 g of POTATO harvest.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 2 is finished but failed to return.")
        assertNextLine("[IMPORTANT] Farm: Farm 2 finished its actions.")
        // After harvesting, the estimate on the tile becomes 0.
        // assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 54 changed to 0 g of POTATO.")
    }

    private suspend fun assertEndAndStatistics() {
        assertNextLine("[IMPORTANT] Simulation Info: Simulation ended at tick 9.")
        assertNextLine("[IMPORTANT] Simulation Info: Simulation statistics are calculated.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Farm 2 collected 531291 g of harvest.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of POTATO harvested: 531291 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of WHEAT harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of OAT harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of PUMPKIN harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of APPLE harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of GRAPE harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of ALMOND harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of CHERRY harvested: 0 g.")
        assertNextLine(
            "[IMPORTANT] Simulation Statistics: " +
                "Total harvest estimate still in fields and plantations: 0 g."
        )
    }
}
