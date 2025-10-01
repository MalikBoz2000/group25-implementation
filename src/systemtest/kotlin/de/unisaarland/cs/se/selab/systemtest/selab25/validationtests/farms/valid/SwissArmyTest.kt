package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.farms.valid

import de.unisaarland.cs.se.selab.systemtest.selab25.SystemTestRegistration.assertEventually
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test for simple cloud movement eastwards
 */
class SwissArmyTest : ExampleSystemTestExtension() {
    override val name = "Swiss Army Test"
    override val description = "One Machine that does every action"

    override val map = "testConfig/small_map_swissArmy.json"
    override val farms = "farm_json/farm_small_map_swissArmy.json"
    override val scenario = "example/scenario.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 25
    override val startYearTick = 1

    override suspend fun run() {
        assertEventually(
            "[INFO] Initialization Info: small_map_swissArmy.json successfully parsed and validated.",
            "[INFO] Initialization Info: farm_small_map_swissArmy.json successfully parsed and validated.",
            "[INFO] Initialization Info: scenario.json successfully parsed and validated."
        )
        skipLines(11)
        assertNextLine("[INFO] Simulation Info: Tick 2 started at tick 3 within the year.")
        skipLines(3)
        assertNextLine("[IMPORTANT] Farm Action: Machine 1 performs CUTTING on tile 3 for 4 days.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 1 is finished and returns to the shed at 5.")
        skipLines(14)
        assertNextLine(
            "[DEBUG] Farm: Farm 1 has the following active sowing plans it intends to pursue in this tick: 1."
        )
        assertNextLine("[IMPORTANT] Farm Action: Machine 1 performs SOWING on tile 7 for 4 days.")
        assertNextLine("[IMPORTANT] Farm Sowing: Machine 1 has sowed OAT according to sowing plan 1.")
        skipLines(10)
        assertNextLine("[IMPORTANT] Farm Action: Machine 1 performs WEEDING on tile 7 for 4 days.")
        skipLines(19)
        assertNextLine("[IMPORTANT] Farm Action: Machine 1 performs IRRIGATING on tile 14 for 4 days.")
        // gave up on assertNext
        assertEventually(
            "[IMPORTANT] Farm Action: Machine 1 performs MOWING on tile 3 for 4 days."
        )
        assertEventually("[IMPORTANT] Farm Action: Machine 1 performs HARVESTING on tile 3 for 4 days.")
        assertEventually("[IMPORTANT] Farm Harvest: Machine 1 has collected 787320 g of CHERRY harvest.")
        assertEventually("[IMPORTANT] Farm Machine: Machine 1 unloads 787320 g of CHERRY harvest in the shed.")
        assertEventually(
            "[IMPORTANT] Farm Action: Machine 1 performs HARVESTING on tile 7 for 4 days.",
            "[IMPORTANT] Farm Harvest: Machine 1 has collected 131300 g of OAT harvest.",
            "[IMPORTANT] Farm Action: Machine 1 performs HARVESTING on tile 14 for 4 days.",
            "[IMPORTANT] Farm Harvest: Machine 1 has collected 131300 g of OAT harvest."
        )
    }
}
