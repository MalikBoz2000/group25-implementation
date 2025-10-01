package de.unisaarland.cs.se.selab.systemtest.selab25.simulationtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * This test is designed to find the "BigBadWolf" mutant.
 * It validates the simulation's response to an ANIMAL_ATTACK incident and also
 * verifies correct handling of impossible actions (due to no path) and late harvest penalties.
 */
class BigBadWolfTest : ExampleSystemTestExtension() {
    override val name = "BigBadWolfTest"
    override val description = "Tests ANIMAL_ATTACK and validates complex interactions."

    override val farms = "testConfig/farm_bad_wolf.json"
    override val scenario = "testConfig/scenario_bad_wolf.json"
    override val map = "testConfig/map_bad_wolf.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 2
    override val startYearTick = 19 // Start in October

    override suspend fun run() {
        assertInitialization()
        assertTick0()
        assertTick1()
        assertEndAndStatistics()
    }

    private suspend fun assertInitialization() {
        assertNextLine("[INFO] Initialization Info: map_bad_wolf.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: farm_bad_wolf.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: scenario_bad_wolf.json successfully parsed and validated.")
        assertNextLine("[INFO] Simulation Info: Simulation started at tick 19 within the year.")
    }

    private suspend fun assertTick0() {
        // --- Tick 0: Sowing occurs, then penalties are applied ---
        assertNextLine("[INFO] Simulation Info: Tick 0 started at tick 19 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[IMPORTANT] Farm: Farm 1 starts its actions.")
        assertNextLine(
            "[DEBUG] Farm: Farm 1" +
                " has the following active sowing plans it intends to pursue in this tick: 1."
        )
        assertNextLine("[IMPORTANT] Farm Action: Machine 1 performs SOWING on tile 30 for 5 days.")
        assertNextLine("[IMPORTANT] Farm Sowing: Machine 1 has sowed WHEAT according to sowing plan 1.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 1 is finished and returns to the shed at 10.")
        assertNextLine("[IMPORTANT] Farm: Farm 1 finished its actions.")

        // Penalties for missed harvest are applied at the end of the tick.
        assertNextLine("[DEBUG] Harvest Estimate: Required actions on tile 40 were not performed: HARVESTING.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 40 changed to 1028850 g of GRAPE.")
        assertNextLine("[DEBUG] Harvest Estimate: Required actions on tile 50 were not performed: HARVESTING.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 50 changed to 688500 g of APPLE.")
    }

    private suspend fun assertTick1() {
        // --- Tick 1 (yearTick 20 - Late October): The Attack ---
        assertNextLine("[INFO] Simulation Info: Tick 1 started at tick 20 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[IMPORTANT] Farm: Farm 1 starts its actions.")
        assertNextLine(
            "[DEBUG] Farm: Farm 1" +
                " has the following active sowing plans it intends to pursue in this tick: ."
        )
        assertNextLine("[IMPORTANT] Farm: Farm 1 finished its actions.")

        // The ANIMAL_ATTACK occurs.
        assertNextLine("[IMPORTANT] Incident: Incident 1 of type ANIMAL_ATTACK happened and affected tiles 12,30,40.")

        // Harvest on newly sown wheat is halved.
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 30 changed to 750000 g of WHEAT.")

        // Grape and Apple harvests are now set to 0 due to being even later for harvest.
        assertNextLine("[DEBUG] Harvest Estimate: Required actions on tile 40 were not performed: HARVESTING.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 40 changed to 0 g of GRAPE.")
        assertNextLine("[DEBUG] Harvest Estimate: Required actions on tile 50 were not performed: HARVESTING.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 50 changed to 0 g of APPLE.")
    }

    private suspend fun assertEndAndStatistics() {
        assertNextLine("[IMPORTANT] Simulation Info: Simulation ended at tick 2.")
        assertNextLine("[IMPORTANT] Simulation Info: Simulation statistics are calculated.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Farm 1 collected 0 g of harvest.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of POTATO harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of WHEAT harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of OAT harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of PUMPKIN harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of APPLE harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of GRAPE harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of ALMOND harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of CHERRY harvested: 0 g.")
        assertNextLine(
            "[IMPORTANT] Simulation Statistics:" +
                " Total harvest estimate still in fields and plantations: 750000 g."
        )
    }
}
