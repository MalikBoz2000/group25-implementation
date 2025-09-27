package de.unisaarland.cs.se.selab.systemtest.selab25.simulationtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Tests the full lifecycle of pumpkins: Sowing, Weeding, and Harvesting.
 * This version asserts every log line explicitly without helper functions.
 */
class PumpkinLifeCycleTest : ExampleSystemTestExtension() {
    override val name = "PumpkinLifecycleTest"
    override val description = "Tests the full lifecycle of a pumpkin crop"

    override val farms = "testConfig/farm_pumpkin.json"
    override val scenario = "example/scenario.json"
    override val map = "testConfig/map_two.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 10
    override val startYearTick = 10

    override suspend fun run() {
        // --- Local variables to avoid string duplication ---
        val farmStarts = "[IMPORTANT] Farm: Farm 2 starts its actions."
        val farmFinished = "[IMPORTANT] Farm: Farm 2 finished its actions."
        val noSowingPlans = "[DEBUG] Farm: Farm 2 has the following " +
            "active sowing plans it intends to pursue in this tick: ."
        val soilMoistureOk = "[INFO] Soil Moisture: The soil moisture " +
            "is below threshold in 0 FIELD and 0 PLANTATION tiles."

        // --- Test Execution ---
        assertInitialization()
        assertTick0(soilMoistureOk, farmStarts, farmFinished)
        assertTick1(soilMoistureOk, farmStarts, noSowingPlans, farmFinished)
        assertTick2(soilMoistureOk, farmStarts, noSowingPlans, farmFinished)
        assertTick3(soilMoistureOk, farmStarts, noSowingPlans, farmFinished)
        assertTick4(farmStarts, noSowingPlans, farmFinished)
        assertTick5(soilMoistureOk, farmStarts, noSowingPlans, farmFinished)
        assertTick6(soilMoistureOk, farmStarts, noSowingPlans, farmFinished)
        assertTick7(soilMoistureOk, farmStarts, noSowingPlans, farmFinished)
        assertTick8(soilMoistureOk, farmStarts, noSowingPlans, farmFinished)
        assertTick9(soilMoistureOk, farmStarts, noSowingPlans, farmFinished)
        assertEndAndStatistics()
    }

    // --- Helper Functions for Each Tick ---

    private suspend fun assertInitialization() {
        assertNextLine("[INFO] Initialization Info: map_two.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: farm_pumpkin.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: scenario.json successfully parsed and validated.")
        assertNextLine("[INFO] Simulation Info: Simulation started at tick 10 within the year.")
    }

    private suspend fun assertTick0(soilMoistureOk: String, farmStarts: String, farmFinished: String) {
        assertNextLine("[INFO] Simulation Info: Tick 0 started at tick 10 within the year.")
        assertNextLine(soilMoistureOk)
        assertNextLine(farmStarts)
        assertNextLine(
            "[DEBUG] Farm: Farm 2 has the following active sowing plans it intends to pursue in this tick: 4."
        )
        assertNextLine("[IMPORTANT] Farm Action: Machine 1 performs SOWING on tile 42 for 4 days.")
        assertNextLine("[IMPORTANT] Farm Sowing: Machine 1 has sowed PUMPKIN according to sowing plan 4.")
        assertNextLine("[IMPORTANT] Farm Action: Machine 1 performs SOWING on tile 46 for 4 days.")
        assertNextLine("[IMPORTANT] Farm Sowing: Machine 1 has sowed PUMPKIN according to sowing plan 4.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 1 is finished and returns to the shed at 12.")
        assertNextLine(farmFinished)
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 42 changed to 450000 g of PUMPKIN.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 46 changed to 450000 g of PUMPKIN.")
    }

    private suspend fun assertTick1(
        soilMoistureOk: String,
        farmStarts: String,
        noSowingPlans: String,
        farmFinished: String
    ) {
        assertNextLine("[INFO] Simulation Info: Tick 1 started at tick 11 within the year.")
        assertNextLine(soilMoistureOk)
        assertNextLine(farmStarts)
        assertNextLine(noSowingPlans)
        assertNextLine(farmFinished)
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 42 changed to 405000 g of PUMPKIN.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 46 changed to 405000 g of PUMPKIN.")
    }

    private suspend fun assertTick2(
        soilMoistureOk: String,
        farmStarts: String,
        noSowingPlans: String,
        farmFinished: String
    ) {
        assertNextLine("[INFO] Simulation Info: Tick 2 started at tick 12 within the year.")
        assertNextLine(soilMoistureOk)
        assertNextLine(farmStarts)
        assertNextLine(noSowingPlans)
        assertNextLine("[IMPORTANT] Farm Action: Machine 3 performs WEEDING on tile 42 for 4 days.")
        assertNextLine("[IMPORTANT] Farm Action: Machine 3 performs WEEDING on tile 46 for 4 days.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 3 is finished and returns to the shed at 12.")
        assertNextLine(farmFinished)
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 42 changed to 364500 g of PUMPKIN.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 46 changed to 364500 g of PUMPKIN.")
    }

    private suspend fun assertTick3(
        soilMoistureOk: String,
        farmStarts: String,
        noSowingPlans: String,
        farmFinished: String
    ) {
        assertNextLine("[INFO] Simulation Info: Tick 3 started at tick 13 within the year.")
        assertNextLine(soilMoistureOk)
        assertNextLine(farmStarts)
        assertNextLine(noSowingPlans)
        assertNextLine(farmFinished)
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 42 changed to 328050 g of PUMPKIN.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 46 changed to 328050 g of PUMPKIN.")
    }

    private suspend fun assertTick4(farmStarts: String, noSowingPlans: String, farmFinished: String) {
        assertNextLine("[INFO] Simulation Info: Tick 4 started at tick 14 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 2 FIELD and 0 PLANTATION tiles.")
        assertNextLine(farmStarts)
        assertNextLine(noSowingPlans)
        assertNextLine("[IMPORTANT] Farm Action: Machine 1 performs IRRIGATING on tile 42 for 4 days.")
        assertNextLine("[IMPORTANT] Farm Action: Machine 1 performs IRRIGATING on tile 46 for 4 days.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 1 is finished and returns to the shed at 12.")
        assertNextLine(farmFinished)
        assertNextLine("[DEBUG] Harvest Estimate: Required actions on tile 42 were not performed: WEEDING.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 42 changed to 265720 g of PUMPKIN.")
        assertNextLine("[DEBUG] Harvest Estimate: Required actions on tile 46 were not performed: WEEDING.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 46 changed to 265720 g of PUMPKIN.")
    }

    private suspend fun assertTick5(
        soilMoistureOk: String,
        farmStarts: String,
        noSowingPlans: String,
        farmFinished: String
    ) {
        assertNextLine("[INFO] Simulation Info: Tick 5 started at tick 15 within the year.")
        assertNextLine(soilMoistureOk)
        assertNextLine(farmStarts)
        assertNextLine(noSowingPlans)
        assertNextLine(farmFinished)
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 42 changed to 239148 g of PUMPKIN.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 46 changed to 239148 g of PUMPKIN.")
    }

    private suspend fun assertTick6(
        soilMoistureOk: String,
        farmStarts: String,
        noSowingPlans: String,
        farmFinished: String
    ) {
        assertNextLine("[INFO] Simulation Info: Tick 6 started at tick 16 within the year.")
        assertNextLine(soilMoistureOk)
        assertNextLine(farmStarts)
        assertNextLine(noSowingPlans)
        assertNextLine("[IMPORTANT] Farm Action: Machine 3 performs WEEDING on tile 42 for 4 days.")
        assertNextLine("[IMPORTANT] Farm Action: Machine 3 performs WEEDING on tile 46 for 4 days.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 3 is finished and returns to the shed at 12.")
        assertNextLine(farmFinished)
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 42 changed to 215233 g of PUMPKIN.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 46 changed to 215233 g of PUMPKIN.")
    }

    private suspend fun assertTick7(
        soilMoistureOk: String,
        farmStarts: String,
        noSowingPlans: String,
        farmFinished: String
    ) {
        assertNextLine("[INFO] Simulation Info: Tick 7 started at tick 17 within the year.")
        assertNextLine(soilMoistureOk)
        assertNextLine(farmStarts)
        assertNextLine(noSowingPlans)
        assertNextLine("[IMPORTANT] Farm Action: Machine 2 performs HARVESTING on tile 42 for 10 days.")
        assertNextLine("[IMPORTANT] Farm Harvest: Machine 2 has collected 215233 g of PUMPKIN harvest.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 2 unloads 215233 g of PUMPKIN harvest in the shed.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 2 is finished and returns to the shed at 12.")
        assertNextLine(farmFinished)
    }

    private suspend fun assertTick8(
        soilMoistureOk: String,
        farmStarts: String,
        noSowingPlans: String,
        farmFinished: String
    ) {
        assertNextLine("[INFO] Simulation Info: Tick 8 started at tick 18 within the year.")
        assertNextLine(soilMoistureOk)
        assertNextLine(farmStarts)
        assertNextLine(noSowingPlans)
        assertNextLine("[IMPORTANT] Farm Action: Machine 2 performs HARVESTING on tile 46 for 10 days.")
        assertNextLine("[IMPORTANT] Farm Harvest: Machine 2 has collected 215233 g of PUMPKIN harvest.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 2 unloads 215233 g of PUMPKIN harvest in the shed.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 2 is finished and returns to the shed at 12.")
        assertNextLine(farmFinished)
    }

    private suspend fun assertTick9(
        soilMoistureOk: String,
        farmStarts: String,
        noSowingPlans: String,
        farmFinished: String
    ) {
        assertNextLine("[INFO] Simulation Info: Tick 9 started at tick 19 within the year.")
        assertNextLine(soilMoistureOk)
        assertNextLine(farmStarts)
        assertNextLine(noSowingPlans)
        assertNextLine(farmFinished)
    }

    private suspend fun assertEndAndStatistics() {
        assertNextLine("[IMPORTANT] Simulation Info: Simulation ended at tick 10.")
        assertNextLine("[IMPORTANT] Simulation Info: Simulation statistics are calculated.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Farm 2 collected 430466 g of harvest.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of POTATO harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of WHEAT harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of OAT harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of PUMPKIN harvested: 430466 g.")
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
