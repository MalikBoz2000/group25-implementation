package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * This test is designed to catch the `TwentyEightDaysLater` mutant.
 * The strategy is to schedule a DROUGHT incident for a specific tick (1)
 * and assert that its effects are logged immediately in that same tick.
 * A mutant that delays the incident will cause this test to fail.
 */
class DroughtSameTick : ExampleSystemTestExtension() {
    override val name = "DroughtSameTick"
    override val description = "Schedules a DROUGHT for tick 1 and checks for immediate impact."

    override val logLevel = "DEBUG"
    override val maxTicks = 2
    override val startYearTick = 1

    // Paths to the configuration files.
    override val farms = "testConfig/farm_drought.json"
    override val scenario = "testConfig/scenario_drought.json"
    override val map = "testConfig/map_drought.json"

    override suspend fun run() {
        assertInitialization()
        assertTick0()
        assertTick1()
        assertEndAndStatistics()
    }

    private suspend fun assertInitialization() {
        assertNextLine(
            "[INFO] Initialization Info: map_drought.json successfully parsed and validated."
        )
        assertNextLine(
            "[INFO] Initialization Info: farm_drought.json successfully parsed and validated."
        )
        assertNextLine(
            "[INFO] Initialization Info: scenario_drought.json successfully parsed and validated."
        )
        assertNextLine("[INFO] Simulation Info: Simulation started at tick 1 within the year.")
    }

    private suspend fun assertTick0() {
        assertNextLine("[INFO] Simulation Info: Tick 0 started at tick 1 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[IMPORTANT] Farm: Farm 20 starts its actions.")
        assertNextLine(
            "[DEBUG] Farm: Farm 20 has the following active sowing plans it intends to pursue in this tick: 1."
        )
        assertNextLine("[IMPORTANT] Farm: Farm 20 finished its actions.")
    }

    private suspend fun assertTick1() {
        assertNextLine("[INFO] Simulation Info: Tick 1 started at tick 2 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")

        // Your implementation logs Incident *after* Farm actions, so we must adjust the log order.
        assertNextLine("[IMPORTANT] Farm: Farm 20 starts its actions.")
        assertNextLine(
            "[DEBUG] Farm: Farm 20 has the following active sowing plans it intends to pursue in this tick: 1."
        )
        assertNextLine("[IMPORTANT] Farm: Farm 20 finished its actions.")

        // THE KEY ASSERTION: The incident must happen in tick 1.
        assertNextLine("[IMPORTANT] Incident: Incident 1 of type DROUGHT happened and affected tiles 20.")
    }

    private suspend fun assertEndAndStatistics() {
        assertNextLine("[IMPORTANT] Simulation Info: Simulation ended at tick 2.")
        assertNextLine("[IMPORTANT] Simulation Info: Simulation statistics are calculated.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Farm 20 collected 0 g of harvest.")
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
