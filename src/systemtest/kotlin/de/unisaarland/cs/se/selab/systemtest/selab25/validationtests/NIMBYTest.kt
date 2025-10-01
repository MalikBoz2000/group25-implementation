package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests

import de.unisaarland.cs.se.selab.systemtest.selab25.SystemTestRegistration.assertEventually
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test for simple cloud movement eastwards
 */
class NIMBYTest : ExampleSystemTestExtension() {
    override val name = "NIMBY test"
    override val description = "all incidents happens closeby? "

    override val map = "testConfig/small_map_scenario.json"
    override val farms = "farm_json/farm_small_map_scenario.json"
    override val scenario = "scenariosJSONS/nimby.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 10
    override val startYearTick = 1

    override suspend fun run() {
        assertNextLine(
            "[INFO] Initialization Info: small_map_scenario.json successfully parsed and validated."
        )
        assertNextLine(
            "[INFO] Initialization Info: farm_small_map_scenario.json successfully parsed and validated."
        )
        assertNextLine(
            "[INFO] Initialization Info: nimby.json successfully parsed and validated."
        )
// === Tick 3 (starts at tick 4): Harvest Loss from Neglected Actions ===
        assertEventually(
            "[DEBUG] Harvest Estimate: Required actions on tile 1 were not performed: CUTTING.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 1 changed to 451724 g of APPLE.",
            "[DEBUG] Harvest Estimate: Required actions on tile 8 were not performed: CUTTING.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 8 changed to 600000 g of CHERRY.",
            "[DEBUG] Harvest Estimate: Required actions on tile 15 were not performed: CUTTING.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 15 changed to 600000 g of CHERRY.",
            "[DEBUG] Harvest Estimate: Required actions on tile 17 were not performed: CUTTING.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 17 changed to 600000 g of CHERRY."
        )
// === Tick 5 (starts at tick 6): Major Incidents ===
        assertEventually(
            "[IMPORTANT] Incident: Incident 1 of type CLOUD_CREATION happened and affected tiles 14,15,17,18.",
            "[IMPORTANT] Incident: Incident 2 of type DROUGHT happened and affected tiles 7,14,18.",
            "[IMPORTANT] Incident: Incident 4 of type BROKEN_MACHINE happened and affected tiles 10.",
            "[IMPORTANT] Incident: Incident 5 of type BEE_HAPPY happened and affected tiles .",
            "[IMPORTANT] Incident: Incident 6 of type ANIMAL_ATTACK happened and affected tiles 7,8,12,15."
        )
        assertEventually(
            // Harvest estimates updated due to incidents and normal decay
            "[INFO] Harvest Estimate: Harvest estimate on tile 1 changed to 240062 g of APPLE.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 8 changed to 540000 g of CHERRY.",
            // Loss from ANIMAL_ATTACK
            "[INFO] Harvest Estimate: Harvest estimate on tile 15 changed to 540000 g of CHERRY.",
            // Loss from ANIMAL_ATTACK
            "[INFO] Harvest Estimate: Harvest estimate on tile 18 changed to 0 g of GRAPE." // Loss from DROUGHT
        )

// === Tick 6 (starts at tick 7): Cloud Union and City Expansion ===
        assertEventually(
            "[INFO] Simulation Info: Tick 6 started at tick 7 within the year."
        )
        assertEventually(
            "[INFO] Cloud Movement: Cloud 3 with 100 L water moved from tile 18 to tile 14.",
        )
        assertEventually(
            "[IMPORTANT] Cloud Union: Clouds 0 and 3 united to cloud 4 with 200 L water and duration 4 on tile 14."
        )
        assertEventually(
            "[IMPORTANT] Incident: Incident 3 of type CITY_EXPANSION happened and affected tiles 3.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 1 changed to 175004 g of APPLE." // Decay
        )

// === Tick 9 (starts at tick 10): Cloud Dissipation and Simulation End ===
        assertEventually(
            "[INFO] Simulation Info: Tick 9 started at tick 10 within the year.",
        )
        assertEventually(
            "[INFO] Cloud Dissipation: Cloud 4 dissipates on tile 14."
        )
        assertEventually(
            "[IMPORTANT] Simulation Info: Simulation ended at tick 10."
        )

// === Final Simulation Statistics ===
        assertEventually(
            "[IMPORTANT] Simulation Statistics: Total harvest estimate still in fields and plantations: 1632315 g."
        )
    }
}
