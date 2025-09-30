package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.farms.valid

import de.unisaarland.cs.se.selab.systemtest.selab25.SystemTestRegistration.assertEventually
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test for simple cloud movement eastwards
 */
class OatsValidTest4 : ExampleSystemTestExtension() {
    override val name = "OATS! Step Machine is stuck"
    override val description = "Oats harvested but stuck in machine"

    override val map = "testConfig/small_map_oats_stuck.json"
    override val farms = "farm_json/farm_small_map_oats.json"
    override val scenario = "incident/scenario_small_map_oats_stuck.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 18
    override val startYearTick = 1

    override suspend fun run() {
        // Initialization
        // Initialization
        assertEventually(
            "[INFO] Initialization Info: small_map_oats_stuck.json successfully parsed and validated."
        )
        assertEventually(
            "[INFO] Initialization Info: farm_small_map_oats.json successfully parsed and validated."
        )
        assertEventually(
            "[INFO] Initialization Info: scenario_small_map_oats_stuck.json successfully parsed and validated."
        )

// Simulation
// tick 5 (SOWING)
        assertEventually(
            "[DEBUG] Farm: Farm 1 has the following active sowing plans it intends to pursue in this tick: 1."
        )
        assertEventually(
            "[IMPORTANT] Farm Action: Machine 1 performs SOWING on tile 7 for 4 days.",
            "[IMPORTANT] Farm Sowing: Machine 1 has sowed OAT according to sowing plan 1.",
            "[IMPORTANT] Farm Action: Machine 1 performs SOWING on tile 14 for 4 days.",
            "[IMPORTANT] Farm Sowing: Machine 1 has sowed OAT according to sowing plan 1."
        )
        assertEventually(
            "[INFO] Harvest Estimate: Harvest estimate on tile 7 changed to 1080000 g of OAT."
        ) // Initial estimate on tile 7 after sowing

// tick 6 (WEEDING)
        assertEventually(
            "[IMPORTANT] Farm Action: Machine 1 performs WEEDING on tile 7 for 4 days.",
            "[IMPORTANT] Farm Action: Machine 1 performs WEEDING on tile 14 for 4 days."
        )
        assertEventually(
            "[INFO] Harvest Estimate: Harvest estimate on tile 7 changed to 874800 g of OAT." // Estimate for tile 7
        )

// tick 7 (WEEDING)
        assertEventually(
            "[INFO] Harvest Estimate: Harvest estimate on tile 7 changed to 708588 g of OAT." // Estimate for tile 7
        )

// tick 10 (Decay & Incident)
        assertEventually(
            "[IMPORTANT] Incident: Incident 1 of type CITY_EXPANSION happened and affected tiles 7."
        )
        assertEventually(
            "[INFO] Harvest Estimate: Harvest estimate on tile 14 changed to 874800 g of OAT." // Estimate for tile 14
        )

// tick 12 (HARVESTING & Machine Stuck)
        assertEventually(
            "[IMPORTANT] Farm Action: Machine 1 performs HARVESTING on tile 14 for 4 days.",
            "[IMPORTANT] Farm Harvest: Machine 1 has collected 787320 g of OAT harvest.",
            "[IMPORTANT] Farm Machine: Machine 1 is finished but failed to return."
        )

// End Statistics
        assertEventually(
            "[IMPORTANT] Simulation Info: Simulation ended at tick 18."
        )
        assertEventually(
            "[IMPORTANT] Simulation Statistics: Farm 1 collected 787320 g of harvest."
        )
        assertEventually(
            "[IMPORTANT] Simulation Statistics: Total amount of OAT harvested: 787320 g."
        )
        assertEventually(
            "[IMPORTANT] Simulation Statistics: Total harvest estimate still in fields and plantations: 0 g."
        )
    }
}
