package de.unisaarland.cs.se.selab.systemtest.selab25.harvesttests

import de.unisaarland.cs.se.selab.systemtest.selab25.SystemTestRegistration.assertEventually
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class Potato : ExampleSystemTestExtension() {
    override val name = "Potato"
    override val description = "Potato."

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "sysFarm/potato_Farm.json"
    override val scenario = "example/scenario.json"
    override val map = "sysMap/map3Fileds.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 13
    override val startYearTick = 5

    override suspend fun run() {
        phaseInitialization()
        phaseTicks0to3()
        phaseTicks4to6()
        phaseTicks7to9()
        phaseTicks10to12()
        phaseSimulationEnd()
    }

    private suspend fun phaseInitialization() {
        assertNextLine("[INFO] Initialization Info: map3Fileds.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: potato_Farm.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: scenario.json successfully parsed and validated.")
        assertNextLine("[INFO] Simulation Info: Simulation started at tick 5 within the year.")
        assertNextLine("[INFO] Simulation Info: Tick 0 started at tick 5 within the year.",)
        skipLines(2)
        assertNextLine(
            "[DEBUG] Farm: Farm 4 has the following active sowing " +
                "plans it intends to pursue in this tick: ."
        )
        skipLines(1)
    }

    private suspend fun phaseTicks0to3() {
        skipLines(4)
        assertNextLine(
            "[DEBUG] Farm: Farm 6" +
                " has the following active sowing plans it intends to pursue in this tick: ."
        )
        assertNextLine(
            "[IMPORTANT] Farm: Farm 6" +
                " finished its actions."
        )
        assertNextLine("[INFO] Simulation Info: Tick 1 started at tick 6 within the year.")
        assertNextLine(
            "[INFO] Soil Moisture:" +
                " The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles."
        )
        skipLines(13)
    }

    private suspend fun phaseTicks4to6() {
        skipLines(1)
        assertNextLine(
            "[DEBUG] Farm: Farm 4 has the following " +
                "active sowing plans it intends to pursue in this tick: ."
        )
        skipLines(2)
        assertNextLine(
            "[DEBUG] Farm: Farm 5 has the following " +
                "active sowing plans it intends to pursue in this tick: ."
        )
        skipLines(1)

        assertEventually(

            "[IMPORTANT] Farm: Farm 6 starts its actions.",
            "[DEBUG] Farm: Farm 6 has the following active sowing plans it intends to pursue in this tick: .",
            "[IMPORTANT] Farm: Farm 6 finished its actions.",
            "[INFO] Simulation Info: Tick 4 started at tick 9 within the year."
        )
    }

    private suspend fun phaseTicks7to9() {
        assertEventually(
            "[INFO] Simulation Info: Tick 7 started at tick 12 within the year.",
            "[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.",
            "[IMPORTANT] Farm: Farm 4 starts its actions.",
            "[DEBUG] Farm: Farm 4 has the following active sowing plans it intends to pursue in this tick: 1.",
            "[IMPORTANT] Farm: Farm 4 finished its actions.",
            "[IMPORTANT] Farm: Farm 5 starts its actions.",
            "[DEBUG] Farm: Farm 5 has the following active sowing plans it intends to pursue in this tick: .",
            "[IMPORTANT] Farm: Farm 5 finished its actions."
        )
    }

    private suspend fun phaseTicks10to12() {
        assertEventually(
            "[INFO] Simulation Info: Tick 10 started at tick 15 within the year.",
            "[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.",
            "[IMPORTANT] Farm: Farm 4 starts its actions.",
            "[DEBUG] Farm: Farm 4 has the following active sowing plans it intends to pursue in this tick: 1.",
            "[IMPORTANT] Farm: Farm 4 finished its actions.",
            "[IMPORTANT] Farm: Farm 5 starts its actions.",
            "[DEBUG] Farm: Farm 5 has the following active sowing plans it intends to pursue in this tick: 2.",
            "[IMPORTANT] Farm: Farm 5 finished its actions.",
            "[IMPORTANT] Farm: Farm 6 starts its actions.",
            "[DEBUG] Farm: Farm 6 has the following active sowing plans it intends to pursue in this tick: 3.",
            "[IMPORTANT] Farm: Farm 6 finished its actions."
        )
    }

    private suspend fun phaseSimulationEnd() {
        assertEventually(
            "[IMPORTANT] Simulation Info: Simulation ended at tick 13.",
            "[IMPORTANT] Simulation Info: Simulation statistics are calculated.",
            "[IMPORTANT] Simulation Statistics: Farm 4 collected 0 g of harvest.",
            "[IMPORTANT] Simulation Statistics: Farm 5 collected 0 g of harvest.",
            "[IMPORTANT] Simulation Statistics: Farm 6 collected 0 g of harvest.",
            "[IMPORTANT] Simulation Statistics: Total amount of POTATO harvested: 0 g.",
            "[IMPORTANT] Simulation Statistics: Total amount of WHEAT harvested: 0 g.",
            "[IMPORTANT] Simulation Statistics: Total amount of OAT harvested: 0 g.",
            "[IMPORTANT] Simulation Statistics: Total amount of PUMPKIN harvested: 0 g.",
            "[IMPORTANT] Simulation Statistics: Total amount of APPLE harvested: 0 g.",
            "[IMPORTANT] Simulation Statistics: Total amount of GRAPE harvested: 0 g.",
            "[IMPORTANT] Simulation Statistics: Total amount of ALMOND harvested: 0 g.",
            "[IMPORTANT] Simulation Statistics: Total amount of CHERRY harvested: 0 g.",
            "[IMPORTANT] Simulation Statistics: Total harvest estimate still in fields and plantations: 0 g."
        )
    }
}
