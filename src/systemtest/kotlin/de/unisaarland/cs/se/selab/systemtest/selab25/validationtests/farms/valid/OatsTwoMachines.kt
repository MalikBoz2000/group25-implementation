package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.farms.valid

import de.unisaarland.cs.se.selab.systemtest.selab25.SystemTestRegistration.assertEventually
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test for simple cloud movement eastwards
 */
class OatsTwoMachines : ExampleSystemTestExtension() {
    override val name = "Oats with 2 Machines"
    override val description = "Mostly full oats harvested"

    override val map = "testConfig/small_map_oats.json"
    override val farms = "farm_json/farm_small_map_oats_all.json"
    override val scenario = "incident/scenario_small_map_oats.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 18
    override val startYearTick = 1

    override suspend fun run() {
// tick 5
        assertEventually(
            "[IMPORTANT] Farm Action: Machine 1 performs SOWING on tile 7 for 4 days.",
            "[IMPORTANT] Farm Sowing: Machine 1 has sowed OAT according to sowing plan 1.",
            "[IMPORTANT] Farm Action: Machine 1 performs SOWING on tile 14 for 4 days.",
            "[IMPORTANT] Farm Sowing: Machine 1 has sowed OAT according to sowing plan 1."
        )
        assertEventually(
            "[INFO] Harvest Estimate: Harvest estimate on tile 14 changed to 1080000 g of OAT."
        )

// tick 6
        assertEventually(
            "[IMPORTANT] Farm Action: Machine 1 performs WEEDING on tile 7 for 4 days.",
            "[IMPORTANT] Farm Action: Machine 1 performs WEEDING on tile 14 for 4 days."
        )
        assertEventually(
            "[INFO] Harvest Estimate: Harvest estimate on tile 14 changed to 874800 g of OAT." // Estimate for tile 14
        )

// tick 7
        assertEventually(
            "[INFO] Harvest Estimate: Harvest estimate on tile 14 changed to 708588 g of OAT." // Estimate for tile 14
        )
// tick 8
        assertEventually(
            "[INFO] Soil Moisture: The soil moisture is below threshold in 1 FIELD and 0 PLANTATION tiles."
        ) // The field moisture is low
        assertEventually(
            "[IMPORTANT] Farm Action: Machine 1 performs IRRIGATING on tile 14 for 4 days.", // Machine 1 irrigates
            "[IMPORTANT] Farm Machine: Machine 1 is finished and returns to the shed at 5.",
            "[IMPORTANT] Farm Action: Machine 2 performs WEEDING on tile 7 for 4 days.",
            "[IMPORTANT] Farm Machine: Machine 2 is finished and returns to the shed at 5."
        )
        assertEventually(
            "[INFO] Harvest Estimate: Harvest estimate on tile 7 changed to 1080000 g of OAT."
        )
        assertEventually(
            "[DEBUG] Harvest Estimate: Required actions on tile 14 were not performed: WEEDING.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 14 changed to 464904 g of OAT."
        )

// tick 12
        assertEventually(
            "[IMPORTANT] Farm Action: Machine 1 performs HARVESTING on tile 7 for 4 days.",
            "[IMPORTANT] Farm Harvest: Machine 1 has collected 787320 g of OAT harvest.",
            "[IMPORTANT] Farm Action: Machine 1 performs HARVESTING on tile 14 for 4 days.",
            "[IMPORTANT] Farm Harvest: Machine 1 has collected 180110 g of OAT harvest."
        )
        assertEventually(
            "[IMPORTANT] Farm Machine: Machine 1 unloads 967430 g of OAT harvest in the shed." // Total harvested amount
        )

        assertEventually(
            "[IMPORTANT] Simulation Statistics: Farm 1 collected 967430 g of harvest."
        )
        assertEventually(
            "[IMPORTANT] Simulation Statistics: Total amount of OAT harvested: 967430 g."
        )
        assertEventually(
            "[IMPORTANT] Simulation Statistics: Total harvest estimate still in fields and plantations: 0 g."
        )
    }
}
