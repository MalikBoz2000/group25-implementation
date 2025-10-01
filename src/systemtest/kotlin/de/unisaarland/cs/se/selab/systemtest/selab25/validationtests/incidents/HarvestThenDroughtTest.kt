package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents

import de.unisaarland.cs.se.selab.systemtest.selab25.SystemTestRegistration.assertEventually
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test for simple cloud movement eastwards
 */
class HarvestThenDroughtTest : ExampleSystemTestExtension() {
    override val name = "Harvest Then Drought"
    override val description = "Harvesting Plant and then Drought to see if the fallow period resets"

    override val map = "testConfig/small_map_oats.json"
    override val farms = "farm_json/farm_small_map_harvestThenDrought.json"
    override val scenario = "incident/scenario_small_map_harvestThenDrought.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 24
    override val startYearTick = 1

    override suspend fun run() {
// Initialization
        assertEventually(
            "[INFO] Initialization Info: small_map_oats.json successfully parsed and validated.",
            "[INFO] Initialization Info: farm_small_map_harvestThenDrought.json successfully parsed and validated.",
            "[INFO] Initialization Info: scenario_small_map_harvestThenDrought.json successfully parsed and validated."
        )

// OAT (Ticks 5-11)
        assertEventually(
            "[IMPORTANT] Farm Action: Machine 1 performs SOWING on tile 7 for 4 days.",
            "[IMPORTANT] Farm Sowing: Machine 1 has sowed OAT according to sowing plan 1.",
            "[IMPORTANT] Farm Action: Machine 1 performs SOWING on tile 14 for 4 days.",
            "[IMPORTANT] Farm Sowing: Machine 1 has sowed OAT according to sowing plan 1."
        )
        assertEventually(
            "[INFO] Harvest Estimate: Harvest estimate on tile 7 changed to 1080000 g of OAT."
        )
        assertEventually(
            "[DEBUG] Harvest Estimate: Required actions on tile 14 were not performed: WEEDING.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 14 changed to 464904 g of OAT."
        )

// OAT HARVEST (Tick 12)
        assertEventually(
            "[IMPORTANT] Farm Action: Machine 1 performs HARVESTING on tile 7 for 4 days.",
            "[IMPORTANT] Farm Harvest: Machine 1 has collected 787320 g of OAT harvest.",
            "[IMPORTANT] Farm Action: Machine 1 performs HARVESTING on tile 14 for 4 days.",
            "[IMPORTANT] Farm Harvest: Machine 1 has collected 180110 g of OAT harvest."
        )
        assertEventually(
            "[IMPORTANT] Farm Machine: Machine 1 unloads 967430 g of OAT harvest in the shed."
        )

// DROUGHT Incident (Tick 16)
        assertEventually(
            "[IMPORTANT] Incident: Incident 1 of type DROUGHT happened and affected tiles 7,14.",
            "[INFO] Simulation Info: Tick 17 started at tick 18 within the year."
        )

// WHEAT SOWING (Tick 19)
        assertEventually(
            "[INFO] Simulation Info: Tick 19 started at tick 20 within the year.",
            "[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.",
            "[DEBUG] Cloud Position: Cloud 0 is on tile 7, where the amount of sunlight is 62.",
            "[IMPORTANT] Farm: Farm 1 starts its actions.",
            "[DEBUG] Farm: Farm 1 has the following active sowing plans it intends to pursue in this tick: 2.",
            "[IMPORTANT] Farm Action: Machine 1 performs SOWING on tile 2 for 4 days.",
            "[IMPORTANT] Farm Sowing: Machine 1 has sowed WHEAT according to sowing plan 2.",
            "[IMPORTANT] Farm Action: Machine 1 performs SOWING on tile 14 for 4 days.",
            "[IMPORTANT] Farm Sowing: Machine 1 has sowed WHEAT according to sowing plan 2."
        )
        assertEventually(
            "[DEBUG] Harvest Estimate: Required actions on tile 14 were not performed: IRRIGATING.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 14 changed to 0 g of WHEAT."
        )

// End Statistics
        assertEventually(
            "[IMPORTANT] Simulation Info: Simulation ended at tick 24."
        )
        assertEventually(
            "[IMPORTANT] Simulation Statistics: Farm 1 collected 967430 g of harvest."
        )
        assertEventually(
            "[IMPORTANT] Simulation Statistics: Total harvest estimate still in fields and plantations: 1500000 g."
        )
    }
}
