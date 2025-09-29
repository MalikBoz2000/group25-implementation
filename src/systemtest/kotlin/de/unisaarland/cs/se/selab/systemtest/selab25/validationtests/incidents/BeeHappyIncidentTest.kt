package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * This test is designed to find the "KnowYourLimits" mutant for the BEE_HAPPY incident.
 * It creates a situation with two plantations: one within the 2-tile range of a meadow,
 * and one just outside the range.
 *
 * - A correct implementation will only apply the harvest bonus to the plantation within the limit.
 * - The mutant will likely apply the bonus to both, failing the assertion for the distant tile.
 */
class BeeHappyIncidentTest : ExampleSystemTestExtension() {
    override val name = "BeeHappyIncidentTest"
    override val description = "Tests the 2-tile range limit of the BEE_HAPPY incident."

    // Note: Ensure your config files are named this way.
    override val farms = "testConfig/farm_bee.json"
    override val scenario = "testConfig/scenario_bee.json"
    override val map = "testConfig/map_bee.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 4
    override val startYearTick = 5 // Start in March

    override suspend fun run() {
        assertInitialization()
        assertLogsUntilIncident()
        assertBeeIncident()
        assertEndAndStatistics()
    }

    private suspend fun assertInitialization() {
        assertNextLine("[INFO] Initialization Info: map_bee.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: farm_bee.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: scenario_bee.json successfully parsed and validated.")
        assertNextLine("[INFO] Simulation Info: Simulation started at tick 5 within the year.")
    }

    private suspend fun assertLogsUntilIncident() {
        // --- Tick 0 (yearTick 5 - March) ---
        skipLines(5)
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 30 changed to 1239300 g of APPLE.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 40 changed to 1239300 g of APPLE.")

        // --- Tick 1 (yearTick 6 - March) ---
        assertNextLine("[INFO] Simulation Info: Tick 1 started at tick 6 within the year.")
        skipLines(4)
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 30 changed to 903449 g of APPLE.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 40 changed to 903449 g of APPLE.")

        // --- Tick 2 (yearTick 7 - April) ---
        assertNextLine("[INFO] Simulation Info: Tick 2 started at tick 7 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[IMPORTANT] Farm: Farm 2 starts its actions.")
        assertNextLine(
            "[DEBUG] Farm: Farm 2 has the following active sowing plans it intends to pursue in this tick: ."
        )
        assertNextLine("[IMPORTANT] Farm: Farm 2 finished its actions.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 30 changed to 658613 g of APPLE.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 40 changed to 658613 g of APPLE.")
    }

    private suspend fun assertBeeIncident() {
        // --- Tick 3 (yearTick 8 - April): The Incident ---
        assertNextLine("[INFO] Simulation Info: Tick 3 started at tick 8 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[IMPORTANT] Farm: Farm 2 starts its actions.")
        assertNextLine(
            "[DEBUG] Farm: Farm 2 has the following active sowing plans it intends to pursue in this tick: ."
        )
        assertNextLine("[IMPORTANT] Farm: Farm 2 finished its actions.")
        assertNextLine("[IMPORTANT] Incident: Incident 1 of type BEE_HAPPY happened and affected tiles 30.")

        // **THE CRITICAL ASSERTIONS**:
        // Tile 30's harvest is updated with the bee bonus.
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 30 changed to 528139 g of APPLE.")
        // Tile 40 is too far away and is only affected by sunlight.
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 40 changed to 480127 g of APPLE.")
    }

    private suspend fun assertEndAndStatistics() {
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
            "[IMPORTANT] Simulation Statistics: " +
                "Total harvest estimate still in fields and plantations: 1008266 g."
        )
    }
}
