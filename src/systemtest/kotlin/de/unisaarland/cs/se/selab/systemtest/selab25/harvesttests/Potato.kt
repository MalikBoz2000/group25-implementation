package de.unisaarland.cs.se.selab.systemtest.selab25.harvesttests

import de.unisaarland.cs.se.selab.systemtest.selab25.SystemTestRegistration.assertEventually
import de.unisaarland.cs.se.selab.systemtest.selab25.SystemTestRegistration.skipUntilString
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
        assertNextLine("[INFO] Simulation Info: Tick 0 started at tick 5 within the year.")
        assertNextLine(
            "[INFO] Soil " +
                "Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles."
        )

        skipUntilString(
            "[DEBUG] Farm: Farm 4 has the" +
                " following active sowing plans it intends to pursue in this tick: ."
        )
        skipUntilString("[IMPORTANT] Farm: Farm 6 finished its actions.")
        assertNextLine("[INFO] Simulation Info: Tick 1 started at tick 6 within the year.")
    }

    private suspend fun phaseTicks0to3() {
        assertNextLine(
            "[INFO] Soil Moisture: The " +
                "soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles."
        )
        skipUntilString("[INFO] Simulation Info: Tick 2 started at tick 7 within the year.")
        assertNextLine(
            "[INFO] Soil Moisture: The soil moisture is below threshold " +
                "in 0 FIELD and 0 PLANTATION tiles."
        )
        skipUntilString("[INFO] Simulation Info: Tick 3 started at tick 8 within the year.")
        assertNextLine(
            "[INFO] Soil Moisture: The soil moisture is " +
                "below threshold in 0 FIELD and 0 PLANTATION tiles."
        )
    }

    private suspend fun phaseTicks4to6() {
        skipUntilString("[INFO] Simulation Info: Tick 4 started at tick 9 within the year.")
        assertNextLine(
            "[INFO] Soil Moisture: The soil moisture is below" +
                " threshold in 0 FIELD and 0 PLANTATION tiles."
        )
        skipUntilString("[INFO] Simulation Info: Tick 5 started at tick 10 within the year.")
        assertNextLine(
            "[INFO] Soil Moisture: The soil moisture is" +
                " below threshold in 0 FIELD and 0 PLANTATION tiles."
        )
        skipUntilString("[INFO] Simulation Info: Tick 6 started at tick 11 within the year.")
        assertNextLine(
            "[INFO] Soil Moisture: The soil moisture " +
                "is below threshold in 0 FIELD and 0 PLANTATION tiles."
        )
    }

    private suspend fun phaseTicks7to9() {
        skipUntilString("[INFO] Simulation Info: Tick 7 started at tick 12 within the year.")
        assertNextLine(
            "[INFO] Soil Moisture: The soil moisture is" +
                " below threshold in 0 FIELD and 0 PLANTATION tiles."
        )
        skipUntilString(
            "[DEBUG] Farm: Farm 4 has the following active" +
                " sowing plans it intends to pursue in this tick: 1."
        )
        skipUntilString("[INFO] Simulation Info: Tick 8 started at tick 13 within the year.")
        assertNextLine(
            "[INFO] Soil Moisture: The soil moisture is below threshold " +
                "in 0 FIELD and 0 PLANTATION tiles."
        )
        skipUntilString(
            "[DEBUG] Farm: Farm 4 has the following active sowing plans it intends to pursue in this tick: 1."
        )
        skipUntilString("[INFO] Simulation Info: Tick 9 started at tick 14 within the year.")
        assertNextLine(
            "[INFO] Soil Moisture: The soil moisture is below" +
                " threshold in 0 FIELD and 0 PLANTATION tiles."
        )
    }

    private suspend fun phaseTicks10to12() {
        skipUntilString("[INFO] Simulation Info: Tick 10 started at tick 15 within the year.")
        assertNextLine(
            "[INFO] Soil Moisture: The soil moisture is below " +
                "threshold in 0 FIELD and 0 PLANTATION tiles."
        )
        skipUntilString(
            "[DEBUG] Farm: Farm 4 has the following active sowing plans it intends to pursue in this tick: 1."
        )
        skipUntilString("[INFO] Simulation Info: Tick 11 started at tick 16 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        skipUntilString(
            "[DEBUG] Farm: Farm 5 has the following active sowing plans it intends to pursue in this tick: 2."
        )
        skipUntilString("[INFO] Simulation Info: Tick 12 started at tick 17 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        skipUntilString(
            "[DEBUG] Farm: Farm 6 has the following active sowing plans it intends to pursue in this tick: 3."
        )
    }

    private suspend fun phaseSimulationEnd() {
        skipUntilString("[IMPORTANT] Simulation Info: Simulation ended at tick 13.")
        assertEventually(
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
