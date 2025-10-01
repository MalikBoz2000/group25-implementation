package de.unisaarland.cs.se.selab.systemtest.selab25.simulationtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * This is a full Simulation Test that checks the whole Scenario 3 provided in the specifications.
 * It includes, Cloud Movement and Incidents Happening for only 1 Tick
 */
class FullSimulationPumpkin : ExampleSystemTestExtension() {
    override val name = "Testing Simulation for PUMPKIN"
    override val description = "Testing that bee happy does affect the harvest as it is potato."

    override val farms = "testConfig/farm_full_PUMPKIN.json"
    override val scenario = "testConfig/scenario_PUMPKIN.json"
    override val map = "testConfig/map_full_PUMPKIN.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 4
    override val startYearTick = 9 //
    override suspend fun run() {
        assertInitialization()
        assertTick0()
        assertTick1()
        assertTick2()
        assertTick3()
        assertSimulationEnd()
    }

    private suspend fun assertInitialization() {
        assertNextLine("[INFO] Initialization Info: map_full_PUMPKIN.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: farm_full_PUMPKIN.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: scenario_PUMPKIN.json successfully parsed and validated.")
    }

    private suspend fun assertTick0() {
        skipLines(4)
        assertNextLine(
            "[DEBUG] Farm: Farm 2 has the following active sowing plans it intends to pursue in this tick: 1."
        )
        skipLines(1)
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 17 changed to 1080000 g of CHERRY.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 18 changed to 1080000 g of CHERRY.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 150 changed to 1080000 g of CHERRY.")
    }

    private suspend fun assertTick1() {
        assertNextLine("[INFO] Simulation Info: Tick 1 started at tick 10 within the year.")
        skipLines(2)
        assertNextLine(
            "[DEBUG] Farm: Farm 2 has the following active sowing plans it intends to pursue in this tick: 1."
        )
        assertNextLine("[IMPORTANT] Farm Action: Machine 5 performs SOWING on tile 11 for 7 days.")
        assertNextLine("[IMPORTANT] Farm Sowing: Machine 5 has sowed PUMPKIN according to sowing plan 1.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 5 is finished and returns to the shed at 30.")
        skipLines(1)
        assertNextLine("[IMPORTANT] Incident: Incident 2 of type ANIMAL_ATTACK happened and affected tiles 11,13,18.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 11 changed to 225000 g of PUMPKIN.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 17 changed to 972000 g of CHERRY.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 18 changed to 874800 g of CHERRY.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 150 changed to 972000 g of CHERRY.")
    }

    private suspend fun assertTick2() {
        assertNextLine("[INFO] Simulation Info: Tick 2 started at tick 11 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[IMPORTANT] Farm: Farm 2 starts its actions.")
        assertNextLine(
            "[DEBUG] Farm: Farm 2 has the following active sowing plans it intends to pursue in this tick: ."
        )
        assertNextLine("[IMPORTANT] Farm: Farm 2 finished its actions.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 11 changed to 202500 g of PUMPKIN.")
        assertNextLine("[DEBUG] Harvest Estimate: Required actions on tile 17 were not performed: MOWING.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 17 changed to 787320 g of CHERRY.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 18 changed to 787320 g of CHERRY.")
        assertNextLine("[DEBUG] Harvest Estimate: Required actions on tile 150 were not performed: MOWING.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 150 changed to 787320 g of CHERRY.")
    }

    private suspend fun assertTick3() {
        assertNextLine("[INFO] Simulation Info: Tick 3 started at tick 12 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[IMPORTANT] Farm: Farm 2 starts its actions.")
        assertNextLine(
            "[DEBUG] Farm: Farm 2 has the following active sowing plans it intends to pursue in this tick: ."
        )
        assertNextLine("[IMPORTANT] Farm: Farm 2 finished its actions.")
        assertNextLine("[IMPORTANT] Incident: Incident 3 of type BEE_HAPPY happened and affected tiles .")
        assertNextLine("[DEBUG] Harvest Estimate: Required actions on tile 11 were not performed: WEEDING.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 11 changed to 164025 g of PUMPKIN.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 17 changed to 708588 g of CHERRY.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 18 changed to 708588 g of CHERRY.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 150 changed to 708588 g of CHERRY.")
    }

    private suspend fun assertSimulationEnd() {
        assertNextLine("[IMPORTANT] Simulation Info: Simulation ended at tick 4.")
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
            "[IMPORTANT] Simulation Statistics: Total harvest estimate still in fields and plantations: 2289789 g."
        )
    }
}
