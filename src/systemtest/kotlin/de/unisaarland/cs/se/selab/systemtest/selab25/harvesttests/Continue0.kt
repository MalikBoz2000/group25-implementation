package de.unisaarland.cs.se.selab.systemtest.selab25.harvesttests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class Continue0 : ExampleSystemTestExtension() {
    override val name = "Continue Late Sowing 0"
    override val description = "Sowing Wheat on 2 tiles"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "harvest/continue0_farm.json"
    override val scenario = "example/scenario.json"
    override val map = "harvest/continue0_map.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 1
    override val startYearTick = 21

    override suspend fun run() {
        skipLines(6)
        assertNextLine("[IMPORTANT] Farm: Farm 0 starts its actions.")
        assertNextLine(
            "[DEBUG] Farm: Farm 0 has the following active sowing plans it intends to pursue " +
                "in this tick: 0."
        )
        assertNextLine("[IMPORTANT] Farm Action: Machine 0 performs SOWING on tile 1 for 4 days.")
        assertNextLine("[IMPORTANT] Farm Sowing: Machine 0 has sowed WHEAT according to sowing plan 0.")
        assertNextLine("[IMPORTANT] Farm Action: Machine 0 performs SOWING on tile 2 for 4 days.")
        assertNextLine("[IMPORTANT] Farm Sowing: Machine 0 has sowed WHEAT according to sowing plan 0.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 0 is finished and returns to the shed at 0.")
        assertNextLine("[IMPORTANT] Farm: Farm 0 finished its actions.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 1 changed to 1200000 g of WHEAT.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 2 changed to 1200000 g of WHEAT.")
        skipLines()
    }
}
