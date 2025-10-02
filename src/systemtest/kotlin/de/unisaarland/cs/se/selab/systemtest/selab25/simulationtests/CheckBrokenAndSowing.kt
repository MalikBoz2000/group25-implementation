package de.unisaarland.cs.se.selab.systemtest.selab25.simulationtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * This is a full Simulation Test that checks the whole Scenario 3 provided in the specifications.
 * It includes, Cloud Movement and Incidents Happening for only 1 Tick
 */
class CheckBrokenAndSowing : ExampleSystemTestExtension() {
    override val name = "Testing Simulation to check broken machine"
    override val description = "Testing that bee happy does affect the harvest as it is potato."

    override val farms = "testConfig/farm_broken_sow.json"
    override val scenario = "testConfig/scenario_broken_sow.json"
    override val map = "testConfig/map_full_PUMPKIN.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 7
    override val startYearTick = 10 //
    override suspend fun run() {
        assertInitialization()
        assertSimulationStart()
        assertTick0()
        assertTick1()
        assertTick2()
        assertTick3()
        assertTick4()
        assertTick5()
        assertTick6()
        assertSimulationEnd()
    }

    private suspend fun assertInitialization() {
        assertNextLine("[INFO] Initialization Info: map_full_PUMPKIN.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: farm_broken_sow.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: scenario_broken_sow.json successfully parsed and validated.")
    }

    private suspend fun assertSimulationStart() {
        assertNextLine("[INFO] Simulation Info: Simulation started at tick 10 within the year.")
    }

    private suspend fun assertTick0() {
        assertNextLine("[INFO] Simulation Info: Tick 0 started at tick 10 within the year.")
        skipLines(2)
        assertNextLine(
            "[DEBUG] Farm: Farm 2 has the following active sowing plans it intends to pursue in this tick: 0."
        )
        assertNextLine("[IMPORTANT] Farm Action: Machine 5 performs SOWING on tile 10 for 7 days.")
        assertNextLine("[IMPORTANT] Farm Sowing: Machine 5 has sowed POTATO according to sowing plan 0.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 5 is finished and returns to the shed at 30.")
        skipLines(1)
        assertNextLine("[IMPORTANT] Incident: Incident 1 of type BROKEN_MACHINE happened and affected tiles 30.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 10 changed to 900000 g of POTATO.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 17 changed to 1080000 g of CHERRY.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 18 changed to 1080000 g of CHERRY.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 150 changed to 1080000 g of CHERRY.")
    }

    private suspend fun assertTick1() {
        assertNextLine("[INFO] Simulation Info: Tick 1 started at tick 11 within the year.")
        skipLines(3)
        skipLines(1)
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 10 changed to 810000 g of POTATO.")
        assertNextLine("[DEBUG] Harvest Estimate: Required actions on tile 17 were not performed: MOWING.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 17 changed to 874800 g of CHERRY.")
        assertNextLine("[DEBUG] Harvest Estimate: Required actions on tile 18 were not performed: MOWING.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 18 changed to 874800 g of CHERRY.")
        assertNextLine("[DEBUG] Harvest Estimate: Required actions on tile 150 were not performed: MOWING.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 150 changed to 874800 g of CHERRY.")
    }

    private suspend fun assertTick2() {
        assertNextLine("[INFO] Simulation Info: Tick 2 started at tick 12 within the year.")
        skipLines(2)
        assertNextLine(
            "[DEBUG] Farm: Farm 2 has the following active sowing plans it intends to pursue in this tick: ."
        )
        skipLines(1)
        assertNextLine("[DEBUG] Harvest Estimate: Required actions on tile 10 were not performed: WEEDING.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 10 changed to 656100 g of POTATO.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 17 changed to 787320 g of CHERRY.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 18 changed to 787320 g of CHERRY.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 150 changed to 787320 g of CHERRY.")
    }

    private suspend fun assertTick3() {
        assertNextLine("[INFO] Simulation Info: Tick 3 started at tick 13 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[IMPORTANT] Farm: Farm 2 starts its actions.")
        assertNextLine(
            "[DEBUG] Farm: Farm 2 has the following active sowing plans it intends to pursue in this tick: 1."
        )
        assertNextLine("[IMPORTANT] Farm Action: Machine 5 performs SOWING on tile 11 for 7 days.")
        assertNextLine("[IMPORTANT] Farm Sowing: Machine 5 has sowed PUMPKIN according to sowing plan 1.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 5 is finished and returns to the shed at 30.")
        assertNextLine("[IMPORTANT] Farm Action: Machine 4 performs HARVESTING on tile 17 for 4 days.")
        skipLines(1)
        assertNextLine("[IMPORTANT] Farm Action: Machine 4 performs HARVESTING on tile 18 for 4 days.")
        assertNextLine("[IMPORTANT] Farm Harvest: Machine 4 has collected 787320 g of CHERRY harvest.")
        assertNextLine("[IMPORTANT] Farm Action: Machine 4 performs HARVESTING on tile 150 for 4 days.")
        assertNextLine("[IMPORTANT] Farm Harvest: Machine 4 has collected 787320 g of CHERRY harvest.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 4 is finished and returns to the shed at 30.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 4 unloads 2361960 g of CHERRY harvest in the shed.")
        skipLines(1)
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 10 changed to 590490 g of POTATO.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 11 changed to 360000 g of PUMPKIN.")
    }

    private suspend fun assertTick4() {
        assertNextLine("[INFO] Simulation Info: Tick 4 started at tick 14 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        skipLines(3)
        assertNextLine("[DEBUG] Harvest Estimate: Required actions on tile 10 were not performed: WEEDING.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 10 changed to 478296 g of POTATO.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 11 changed to 324000 g of PUMPKIN.")
    }

    private suspend fun assertTick5() {
        assertNextLine("[INFO] Simulation Info: Tick 5 started at tick 15 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 2 FIELD and 0 PLANTATION tiles.")
        skipLines(3)
        assertNextLine("[DEBUG] Harvest Estimate: Required actions on tile 11 were not performed: WEEDING.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 11 changed to 262440 g of PUMPKIN.")
    }

    private suspend fun assertTick6() {
        assertNextLine("[INFO] Simulation Info: Tick 6 started at tick 16 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 2 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[IMPORTANT] Farm: Farm 2 starts its actions.")
        assertNextLine(
            "[DEBUG] Farm: Farm 2 has the following active sowing plans it intends to pursue in this tick: ."
        )
        assertNextLine("[IMPORTANT] Farm: Farm 2 finished its actions.")
        assertNextLine("[DEBUG] Harvest Estimate: Required actions on tile 10 were not performed: WEEDING,IRRIGATING.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 10 changed to 430421 g of POTATO.")
        assertNextLine("[DEBUG] Harvest Estimate: Required actions on tile 11 were not performed: IRRIGATING.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 11 changed to 236146 g of PUMPKIN.")
    }

    private suspend fun assertSimulationEnd() {
        assertNextLine("[IMPORTANT] Simulation Info: Simulation ended at tick 7.")
        assertNextLine("[IMPORTANT] Simulation Info: Simulation statistics are calculated.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Farm 2 collected 2361960 g of harvest.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of POTATO harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of WHEAT harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of OAT harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of PUMPKIN harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of APPLE harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of GRAPE harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of ALMOND harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of CHERRY harvested: 2361960 g.")
        assertNextLine(
            "[IMPORTANT] Simulation Statistics: Total harvest estimate still in fields and plantations: 666567 g."
        )
    }
}
