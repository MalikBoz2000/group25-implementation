package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents

import de.unisaarland.cs.se.selab.systemtest.selab25.SystemTestRegistration.assertEventually
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test for simple cloud movement eastwards
 */
class StackedDroughtsLONGexecTest : ExampleSystemTestExtension() {
    override val name = "StackedDroughtsLONGexec"
    override val description = "Drought stacked in different ticks"

    override val map = "testConfig/small_map_oats.json"
    override val farms = "farm_json/farm_small_map_oats_all.json"
    override val scenario = "incident/scenario_small_map_droughtsStack.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 18
    override val startYearTick = 1

    override suspend fun run() {
        assertEventually(
            "[IMPORTANT] Farm Action: Machine 1 performs SOWING on tile 7 for 4 days.",
            "[IMPORTANT] Farm Sowing: Machine 1 has sowed OAT according to sowing plan 1.",
            "[IMPORTANT] Farm Action: Machine 1 performs SOWING on tile 14 for 4 days."
        )
        assertEventually(
            "[INFO] Harvest Estimate: Harvest estimate on tile 14 changed to 1080000 g of OAT."
        )
        assertEventually(
            "[IMPORTANT] Farm Action: Machine 1 performs WEEDING on tile 7 for 4 days.",
            "[IMPORTANT] Farm Action: Machine 1 performs WEEDING on tile 14 for 4 days."
        )
        assertEventually(
            "[INFO] Harvest Estimate: Harvest estimate on tile 14 changed to 708588 g of OAT."
        )

// Tick 8: IRRIGATING (M1) and WEEDING (M2)
        assertEventually(
            "[INFO] Soil Moisture: The soil moisture is below threshold in 1 FIELD and 0 PLANTATION tiles."
        )
        assertEventually(
            "[IMPORTANT] Farm Action: Machine 1 performs IRRIGATING on tile 14 for 4 days.",
            "[IMPORTANT] Farm Machine: Machine 1 is finished and returns to the shed at 5.",
            "[IMPORTANT] Farm Action: Machine 2 performs WEEDING on tile 7 for 4 days."
        )
        assertEventually(
            "[INFO] Harvest Estimate: Harvest estimate on tile 7 changed to 1080000 g of OAT."
        )
        assertEventually(
            "[DEBUG] Harvest Estimate: Required actions on tile 14 were not performed: WEEDING.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 14 changed to 464904 g of OAT."
        )
// Incidents (Ticks 10-11)
// Incident 1

        assertEventually(
            "[IMPORTANT] Incident: Incident 1 of type DROUGHT happened and affected tiles 2,7,14."
        )
        assertEventually(
            "[INFO] Harvest Estimate: Harvest estimate on tile 7 changed to 0 g of OAT.", // Destruction by Drought
            "[INFO] Harvest Estimate: Harvest estimate on tile 14 changed to 0 g of OAT." // Destruction by Drought
        )
// Tick 11: Incident 2
        assertEventually(
            "[IMPORTANT] Incident: Incident 2 of type DROUGHT happened and affected tiles 2,7,14.",
            "[INFO] Simulation Info: Tick 12 started at tick 13 within the year.",
            "[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles."
        )

// End Statistics
        assertEventually(
            "[IMPORTANT] Simulation Info: Simulation ended at tick 18.",
            "[IMPORTANT] Simulation Info: Simulation statistics are calculated.",
            "[IMPORTANT] Simulation Statistics: Farm 1 collected 0 g of harvest.",
            "[IMPORTANT] Simulation Statistics: Total amount of POTATO harvested: 0 g.",
            "[IMPORTANT] Simulation Statistics: Total amount of WHEAT harvested: 0 g.",
            "[IMPORTANT] Simulation Statistics: Total amount of OAT harvested: 0 g.",
            "[IMPORTANT] Simulation Statistics: Total amount of PUMPKIN harvested: 0 g.",
            "[IMPORTANT] Simulation Statistics: Total amount of APPLE harvested: 0 g.",
            "[IMPORTANT] Simulation Statistics: Total amount of GRAPE harvested: 0 g.",
            "[IMPORTANT] Simulation Statistics: Total amount of ALMOND harvested: 0 g.",
            "[IMPORTANT] Simulation Statistics: Total amount of CHERRY harvested: 0 g.",
            "[IMPORTANT] Simulation Statistics: Total harvest estimate still in fields and plantations: 0 g.",
        )
    }
}
