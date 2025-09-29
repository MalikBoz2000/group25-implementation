package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * This test is designed to find the "MatlabArrays" mutant.
 * It creates a situation where a BEE_HAPPY incident has a radius of 1.
 *
 * - A correct implementation will only affect tiles within that 1-tile radius.
 * - The mutant, likely having a 1-based indexing error, will affect tiles outside the correct radius.
 */
class RadiusIncidentTest : ExampleSystemTestExtension() {
    override val name = "RadiusIncidentTest"
    override val description = "Tests the radius calculation of incidents for off-by-one errors."

    override val farms = "testConfig/farm_radius_incident.json"
    override val scenario = "testConfig/scenario_radius_incident.json"
    override val map = "testConfig/map_radius_incident.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 4
    override val startYearTick = 5 // Start in March

    override suspend fun run() {
        assertInitialization()
        assertLogsUntilIncident()
        assertRadiusIncident()
        assertEndAndStatistics()
    }

    private suspend fun assertInitialization() {
        assertNextLine("[INFO] Initialization Info: map_radius_incident.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: farm_radius_incident.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: scenario_radius_incident.json successfully parsed and validated.")
        assertNextLine("[INFO] Simulation Info: Simulation started at tick 5 within the year.")
    }

    private suspend fun assertLogsUntilIncident() {
        // --- Tick 0 (yearTick 5 - March) ---
        assertNextLine("[INFO] Simulation Info: Tick 0 started at tick 5 within the year.")
        skipLines(4)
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

    private suspend fun assertRadiusIncident() {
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
