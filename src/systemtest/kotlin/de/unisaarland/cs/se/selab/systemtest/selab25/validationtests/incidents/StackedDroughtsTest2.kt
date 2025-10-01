package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents

import de.unisaarland.cs.se.selab.systemtest.selab25.SystemTestRegistration.assertEventually
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test for simple cloud movement eastwards
 */
class StackedDroughtsTest2 : ExampleSystemTestExtension() {
    override val name = "StackedDroughts 2"
    override val description = "Drought stacked in same ticks"

    override val map = "testConfig/small_map_drought2.json"
    override val farms = "farm_json/farm_small_map_drought2.json"
    override val scenario = "incident/scenario_small_map_droughtsStack2.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 18
    override val startYearTick = 1

    override suspend fun run() {
// Initialization
        assertEventually(
            "[INFO] Initialization Info: farm_small_map_drought2.json successfully parsed and validated."
        )
        assertEventually(
            "[INFO] Initialization Info: scenario_small_map_droughtsStack2.json successfully parsed and validated."
        )

// Actions and Estimates (Ticks 5-7)
// Tick 5: SOWING
        assertEventually(
            "[IMPORTANT] Farm Action: Machine 1 performs SOWING on tile 7 for 4 days.",
            "[IMPORTANT] Farm Sowing: Machine 1 has sowed OAT according to sowing plan 1.",
            "[IMPORTANT] Farm Action: Machine 1 performs SOWING on tile 14 for 4 days."
        )
        assertEventually(
            "[INFO] Harvest Estimate: Harvest estimate on tile 14 changed to 1080000 g of OAT."
        )
        assertEventually(
            "[INFO] Harvest Estimate: Harvest estimate on tile 14 changed to 708588 g of OAT."
        )

// Tick 8:
        assertEventually(
            "[IMPORTANT] Farm Action: Machine 1 performs WEEDING on tile 7 for 4 days.",
            "[IMPORTANT] Farm Action: Machine 1 performs WEEDING on tile 14 for 4 days."
        )
        assertEventually(
            "[INFO] Harvest Estimate: Harvest estimate on tile 7 changed to 1080000 g of OAT.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 14 changed to 516560 g of OAT."
        )
        assertEventually(
            "[INFO] Simulation Info: Tick 10 started at tick 11 within the year.",
            "[INFO] Soil Moisture: The soil moisture is below threshold in 1 FIELD and 0 PLANTATION tiles."
        )

        assertEventually(
            "[DEBUG] Harvest Estimate: Required actions on tile 14 were not performed: IRRIGATING.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 14 changed to 274468 g of OAT.",
            "[INFO] Simulation Info: Tick 11 started at tick 12 within the year.",
            "[INFO] Soil Moisture: The soil moisture is below threshold in 1 FIELD and 0 PLANTATION tiles."
        )
// Incident 1

        assertEventually(
            "[IMPORTANT] Incident: Incident 1 of type DROUGHT happened and affected tiles 2,7,14.",
            "[IMPORTANT] Incident: Incident 2 of type DROUGHT happened and affected tiles 2,7,14.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 7 changed to 0 g of OAT.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 14 changed to 0 g of OAT.",
            "[INFO] Simulation Info: Tick 12 started at tick 13 within the year."
        )
// End Statistics
        assertEventually(
            "[IMPORTANT] Simulation Statistics: Farm 1 collected 0 g of harvest."
        )
        assertEventually(
            "[IMPORTANT] Simulation Statistics: Total amount of OAT harvested: 0 g."
        )
        assertEventually(
            "[IMPORTANT] Simulation Statistics: Total harvest estimate still in fields and plantations: 0 g."
        )
    }
}
