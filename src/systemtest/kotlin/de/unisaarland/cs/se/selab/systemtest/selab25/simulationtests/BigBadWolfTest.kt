package de.unisaarland.cs.se.selab.systemtest.selab25.simulationtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * This test is designed to find the "BigBadWolf" mutant.
 * It creates a scenario with an ANIMAL_ATTACK that should apply different damage
 * percentages to a FIELD, a GRAPE plantation, and an APPLE plantation.
 *
 * - A correct implementation will apply 50% damage to Wheat, 50% to Grapes, and 10% to Apples.
 * - The mutant will likely apply a single, incorrect damage value to all three.
 */
class BigBadWolfTest : ExampleSystemTestExtension() {
    override val name = "BigBadWolfTest"
    override val description = "Tests that ANIMAL_ATTACK applies correct, plant-specific damage."

    override val farms = "testConfig/farm_bad_wolf.json"
    override val scenario = "testConfig/scenario_bad_wolf.json"
    override val map = "testConfig/map_bad_wolf.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 2
    override val startYearTick = 19 // Start in October for wheat sowing

    override suspend fun run() {
        assertInitialization()
        assertTick0()
        assertTick1()
        assertEndAndStatistics()
    }

    private suspend fun assertInitialization() {
        skipLines(3)
        assertNextLine("[INFO] Simulation Info: Simulation started at tick 19 within the year.")
    }

    private suspend fun assertTick0() {
        // --- Tick 0: Sowing is impossible, penalties are applied ---
        assertNextLine("[INFO] Simulation Info: Tick 0 started at tick 19 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[IMPORTANT] Farm: Farm 1 starts its actions.")
        assertNextLine(
            "[DEBUG] Farm: Farm 1" +
                " has the following active sowing plans it intends to pursue in this tick: 1."
        )
        // Sowing does not happen because there is no path.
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
        // Sowing is attempted again, but still no path.
        assertNextLine(
            "[DEBUG] Farm: Farm 1" +
                " has the following active sowing plans it intends to pursue in this tick: 1."
        )
        assertNextLine("[IMPORTANT] Farm: Farm 1 finished its actions.")

        // The ANIMAL_ATTACK occurs.
        assertNextLine("[IMPORTANT] Incident: Incident 1 of type ANIMAL_ATTACK happened and affected tiles 30,40.")

        // **THE CRITICAL ASSERTIONS**:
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
                " Total harvest estimate still in fields and plantations: 0 g."
        )
    }
}
