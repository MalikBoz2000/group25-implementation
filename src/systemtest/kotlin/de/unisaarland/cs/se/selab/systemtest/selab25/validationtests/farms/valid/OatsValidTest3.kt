package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.farms.valid

import de.unisaarland.cs.se.selab.systemtest.selab25.SystemTestRegistration.assertEventually
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test for simple cloud movement eastwards
 */
class OatsValidTest3 : ExampleSystemTestExtension() {
    override val name = "Oats Valid Test 3"
    override val description = "Oats can't be harvested so reset"

    override val map = "testConfig/small_map_oats.json"
    override val farms = "farm_json/farm_small_map_oats_v2.json"
    override val scenario = "incident/scenario_small_map_oats.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 18
    override val startYearTick = 1

    override suspend fun run() {
        // Initialization
        assertEventually(
            "[INFO] Initialization Info: small_map_oats.json successfully parsed and validated."
        )
        assertEventually(
            "[INFO] Initialization Info: farm_small_map_oats_v2.json successfully parsed and validated."
        )
        assertEventually(
            "[INFO] Initialization Info: scenario_small_map_oats.json successfully parsed and validated."
        )
        // Simulation
        // tick 6
        assertEventually(
            "[DEBUG] Farm: Farm 1 has the following active sowing plans it intends to pursue in this tick: 1."
        )
        assertEventually(
            "[IMPORTANT] Farm Action: Machine 1 performs SOWING on tile 7 for 4 days.",
            "[IMPORTANT] Farm Sowing: Machine 1 has sowed OAT according to sowing plan 1.",
            "[IMPORTANT] Farm Action: Machine 1 performs SOWING on tile 14 for 4 days."
        )
        assertEventually(
            "[INFO] Harvest Estimate: Harvest estimate on tile 14 changed to 1080000 g of OAT."
        )

        // rest
        assertEventually(
            "[IMPORTANT] Farm Action: Machine 1 performs WEEDING on tile 7 for 4 days.",
            "[IMPORTANT] Farm Action: Machine 1 performs WEEDING on tile 14 for 4 days."
        )
        assertEventually(
            "[INFO] Harvest Estimate: Harvest estimate on tile 14 changed to 874800 g of OAT."
        )
        // tick 8
        assertEventually(
            "[INFO] Harvest Estimate: Harvest estimate on tile 14 changed to 708588 g of OAT."
        )
        // tick 9
        assertEventually(
            "[INFO] Soil Moisture: The soil moisture is below threshold in 1 FIELD and 0 PLANTATION tiles."
        )
        assertEventually(
            "[IMPORTANT] Farm Action: Machine 1 performs IRRIGATING on tile 14 for 4 days."
        )
        assertEventually(
            "[DEBUG] Harvest Estimate: Required actions on tile 7 were not performed: WEEDING.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 7 changed to 972000 g of OAT.",
            "[DEBUG] Harvest Estimate: Required actions on tile 14 were not performed: WEEDING.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 14 changed to 464904 g of OAT."
        )
        // Tick 16
        assertEventually(
            "[DEBUG] Harvest Estimate: Required actions on tile 7 were not performed: HARVESTING.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 7 changed to 459164 g of OAT.",
        )
        assertEventually(
            "[INFO] Harvest Estimate: Harvest estimate on tile 14 changed to 50239 g of OAT."
        )
        // tick 18
        assertEventually(
            "[INFO] Harvest Estimate: Harvest estimate on tile 7 changed to 0 g of OAT."
        )
        // statistics
        assertEventually(
            "[IMPORTANT] Simulation Statistics: Total amount of OAT harvested: 0 g."
        )
        assertEventually(
            "[IMPORTANT] Simulation Statistics: Total harvest estimate still in fields and plantations: 0 g."
        )
    }
}
