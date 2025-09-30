package de.unisaarland.cs.se.selab.systemtest.selab25.simulationtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Tests the full lifecycle of winter wheat, including sowing, two weeding cycles,
 * environmental damage, and the final harvest, spanning across a year change.
 */
class WheatLifecycleTest : ExampleSystemTestExtension() {
    override val name = "WheatLifecycleTest"
    override val description = "Tests the full lifecycle of a winter wheat crop."

    override val farms = "testConfig/farm_wheat_lifecycle.json"
    override val scenario = "example/scenario.json"
    override val map = "testConfig/map_wheat_lifecycle.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 18
    override val startYearTick = 19 // Start in October

    override suspend fun run() {
        assertInitialization()
        // Assert each phase of the lifecycle explicitly.
        assertTick0Sowing()
        assertTicks1And2()
        assertTick3FirstWeeding()
        assertTick4()
        assertTick5MoistureProblem()
        assertTicks6To8MoreMoistureProblems()
        assertTick9SecondWeeding()
        assertTicks10To15CropDies()
        assertTicks16And17HarvestAttempt()
        assertEndAndStatistics()
    }

    private suspend fun assertInitialization() {
        assertNextLine("[INFO] Initialization Info: map_wheat_lifecycle.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: farm_wheat_lifecycle.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: scenario.json successfully parsed and validated.")
        assertNextLine("[INFO] Simulation Info: Simulation started at tick 19 within the year.")
    }

    private suspend fun assertTick0Sowing() {
        assertNextLine("[INFO] Simulation Info: Tick 0 started at tick 19 within the year.")
        assertNextLine(
            "[INFO] Soil Moisture: The soil moisture is below threshold" +
                " in 0 FIELD and 0 PLANTATION tiles."
        )
        assertNextLine(
            "[IMPORTANT] Farm:" +
                " Farm 2 starts its actions."
        )
        assertNextLine(
            "[DEBUG] Farm: Farm 2 has the following active sowing plans it intends to pursue in this tick: 1."
        )
        assertNextLine("[IMPORTANT] Farm Action: Machine 1 performs SOWING on tile 40 for 5 days.")
        assertNextLine("[IMPORTANT] Farm Sowing: Machine 1 has sowed WHEAT according to sowing plan 1.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 1 is finished and returns to the shed at 12.")
        assertNextLine("[IMPORTANT] Farm: Farm 2 finished its actions.")
    }

    private suspend fun assertTicks1And2() {
        // Tick 1
        skipLines(5)
        // Tick 2
        assertNextLine("[INFO] Simulation Info: Tick 2 started at tick 21 within the year.")
        skipLines(1)
        assertNextLine(
            "[IMPORTANT] Farm:" +
                " Farm 2 starts its actions."
        )
        assertNextLine(
            "[DEBUG] Farm: Farm 2 has the following active" +
                " sowing plans it intends to pursue in this tick: ."
        )
        assertNextLine("[IMPORTANT] Farm: Farm 2 finished its actions.")
    }

    private suspend fun assertTick3FirstWeeding() {
        assertNextLine("[INFO] Simulation Info: Tick 3 started at tick 22 within the year.")
        skipLines(1)
        assertNextLine(
            "[IMPORTANT] Farm:" +
                " Farm 2 starts its actions."
        )
        assertNextLine(
            "[DEBUG] Farm:" +
                " Farm 2 has the following active sowing plans it intends to pursue in this tick: ."
        )
        assertNextLine("[IMPORTANT] Farm Action: Machine 3 performs WEEDING on tile 40 for 4 days.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 3 is finished and returns to the shed at 12.")
        assertNextLine("[IMPORTANT] Farm: Farm 2 finished its actions.")
    }

    private suspend fun assertTick4() {
        assertNextLine("[INFO] Simulation Info: Tick 4 started at tick 23 within the year.")
        skipLines(2)
        assertNextLine(
            "[DEBUG] Farm:" +
                " Farm 2 has the following active sowing plans it intends to pursue in this tick: ."
        )
        assertNextLine("[IMPORTANT] Farm: Farm 2 finished its actions.")
    }

    private suspend fun assertTick5MoistureProblem() {
        assertNextLine("[INFO] Simulation Info: Tick 5 started at tick 24 within the year.")
        assertNextLine(
            "[INFO] Soil Moisture: " +
                "The soil moisture is below threshold in 1 FIELD and 0 PLANTATION tiles."
        )
        assertNextLine(
            "[IMPORTANT] Farm:" +
                " Farm 2 starts its actions."
        )
        assertNextLine(
            "[DEBUG] Farm: Farm 2 has the following active sowing" +
                " plans it intends to pursue in this tick: ."
        )
        assertNextLine("[IMPORTANT] Farm: Farm 2 finished its actions.")
    }

    private suspend fun assertTicks6To8MoreMoistureProblems() {
        // Tick 6
        assertNextLine("[INFO] Simulation Info: Tick 6 started at tick 1 within the year.")
        assertNextLine(
            "[INFO] Soil Moisture:" +
                " The soil moisture is below threshold in 1 FIELD and 0 PLANTATION tiles."
        )
        assertNextLine(
            "[IMPORTANT] Farm:" +
                " Farm 2 starts its actions."
        )
        assertNextLine(
            "[DEBUG] Farm: Farm 2 has the following active" +
                " sowing plans it intends to pursue in this tick: ."
        )
        assertNextLine("[IMPORTANT] Farm: Farm 2 finished its actions.")
        assertNextLine(
            "[DEBUG] Harvest Estimate:" +
                " Required actions on tile 40 were not performed: IRRIGATING."
        )
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 40 changed to 1499950 g of WHEAT.")
        // Tick 7
        assertNextLine("[INFO] Simulation Info: Tick 7 started at tick 2 within the year.")
        assertNextLine(
            "[INFO] Soil Moisture: " +
                "The soil moisture is below threshold in 1 FIELD and 0 PLANTATION tiles."
        )
        assertNextLine(
            "[IMPORTANT] Farm:" +
                " Farm 2 starts its actions."
        )
        assertNextLine(
            "[DEBUG] Farm: Farm 2 has the following" +
                " active sowing plans it intends to pursue in this tick: ."
        )
        assertNextLine("[IMPORTANT] Farm: Farm 2 finished its actions.")
        assertNextLine(
            "[DEBUG] Harvest Estimate:" +
                " Required actions on tile 40 were not performed: IRRIGATING."
        )
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 40 changed to 1499850 g of WHEAT.")
        // Tick 8
        assertNextLine("[INFO] Simulation Info: Tick 8 started at tick 3 within the year.")
        assertNextLine(
            "[INFO] Soil Moisture:" +
                " The soil moisture is below threshold in 1 FIELD and 0 PLANTATION tiles."
        )
        assertNextLine(
            "[IMPORTANT] Farm:" +
                " Farm 2 starts its actions."
        )
        assertNextLine(
            "[DEBUG] Farm: Farm 2 has the following" +
                " active sowing plans it intends to pursue in this tick: ."
        )
        assertNextLine("[IMPORTANT] Farm: Farm 2 finished its actions.")
        assertNextLine(
            "[DEBUG] Harvest Estimate:" +
                " Required actions on tile 40 were not performed: IRRIGATING."
        )
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 40 changed to 1499700 g of WHEAT.")
    }

    private suspend fun assertTick9SecondWeeding() {
        assertNextLine("[INFO] Simulation Info: Tick 9 started at tick 4 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 1 FIELD and 0 PLANTATION tiles.")
        assertNextLine(
            "[IMPORTANT] Farm:" +
                " Farm 2 starts its actions."
        )
        assertNextLine(
            "[DEBUG] Farm: Farm 2 has the following " +
                "active sowing plans it intends to pursue in this tick: ."
        )
        assertNextLine("[IMPORTANT] Farm Action: Machine 3 performs WEEDING on tile 40 for 4 days.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 3 is finished and returns to the shed at 12.")
        assertNextLine("[IMPORTANT] Farm: Farm 2 finished its actions.")
        assertNextLine("[DEBUG] Harvest Estimate: Required actions on tile 40 were not performed: IRRIGATING.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 40 changed to 1499500 g of WHEAT.")
    }

    private suspend fun assertTicks10To15CropDies() {
        // Tick 10: The crop dies from lack of moisture.
        assertNextLine("[INFO] Simulation Info: Tick 10 started at tick 5 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 1 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[IMPORTANT] Farm: Farm 2 starts its actions.")
        assertNextLine(
            "[DEBUG] Farm: Farm 2 has the following active sowing plans it intends to pursue in this tick: ."
        )
        assertNextLine("[IMPORTANT] Farm: Farm 2 finished its actions.")
        assertNextLine("[DEBUG] Harvest Estimate: Required actions on tile 40 were not performed: IRRIGATING.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 40 changed to 0 g of WHEAT.")

        // Ticks 11-15: Nothing happens as the crop is dead.
        for (i in 11..15) {
            val yearTick = (startYearTick + i - 1) % 24 + 1
            assertNextLine("[INFO] Simulation Info: Tick $i started at tick $yearTick within the year.")
            // After the plant dies, the field is fallow, so moisture loss is less, and it's not below threshold.
            assertNextLine(
                "[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles."
            )
            assertNextLine("[IMPORTANT] Farm: Farm 2 starts its actions.")
            assertNextLine(
                "[DEBUG] Farm: Farm 2 has the following active sowing plans it intends to pursue in this tick: ."
            )
            assertNextLine("[IMPORTANT] Farm: Farm 2 finished its actions.")
        }
    }

    private suspend fun assertTicks16And17HarvestAttempt() {
        // Tick 16 & 17: Harvest season, but nothing to harvest.
        for (i in 16..17) {
            val yearTick = (startYearTick + i - 1) % 24 + 1
            assertNextLine("[INFO] Simulation Info: Tick $i started at tick $yearTick within the year.")
            assertNextLine(
                "[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles."
            )
            assertNextLine("[IMPORTANT] Farm: Farm 2 starts its actions.")
            assertNextLine(
                "[DEBUG] Farm: Farm 2 has the following active sowing plans it intends to pursue in this tick: ."
            )
            assertNextLine("[IMPORTANT] Farm: Farm 2 finished its actions.")
        }
    }

    private suspend fun assertEndAndStatistics() {
        assertNextLine("[IMPORTANT] Simulation Info: Simulation ended at tick 18.")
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
            "[IMPORTANT] Simulation Statistics: " +
                "Total harvest estimate still in fields and plantations: 0 g."
        )
    }
}
