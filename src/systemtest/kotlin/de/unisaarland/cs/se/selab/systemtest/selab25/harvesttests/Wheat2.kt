package de.unisaarland.cs.se.selab.systemtest.selab25.harvesttests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class Wheat2 : ExampleSystemTestExtension() {
    override val name = "Sowing Wheat 2"
    override val description = "Wheat Sowing too late"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "harvest/wheat1_farms.json"
    override val scenario = "example/scenario.json"
    override val map = "harvest/wheat1_map.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 1
    override val startYearTick = 22

    override suspend fun run() {
        skipLines(7)
        assertNextLine(
            "[DEBUG] Farm: Farm 0 has the following active sowing plans it intends to pursue in this tick: 0."
        )
        assertNextLine("[IMPORTANT] Farm Action: Machine 0 performs SOWING on tile 2 for 4 days.")
        assertNextLine("[IMPORTANT] Farm Sowing: Machine 0 has sowed WHEAT according to sowing plan 0.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 0 is finished and returns to the shed at 0.")
        skipLines(1)
//        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 1 changed to 1530000 g of APPLE.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 2 changed to 960000 g of WHEAT.")
        skipLines(2)
        assertNextLine("[IMPORTANT] Simulation Statistics: Farm 0 collected 0 g of harvest.")
        listOf("POTATO", "WHEAT", "OAT", "PUMPKIN", "APPLE", "GRAPE", "ALMOND", "CHERRY").forEach { plant ->
            assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of $plant harvested: 0 g.")
        }
        assertNextLine(
            "[IMPORTANT] Simulation Statistics: Total harvest estimate still in fields and plantations: 960000 g."
        )
    }
}
