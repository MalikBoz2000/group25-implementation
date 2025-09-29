package de.unisaarland.cs.se.selab.systemtest.selab25.harvesttests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class Apple2 : ExampleSystemTestExtension() {
    override val name = "Mowing Apple 2"
    override val description = "Mowing Apple not done."

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "example/farms.json"
    override val scenario = "example/scenario.json"
    override val map = "example/map.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 1
    override val startYearTick = 11

    override suspend fun run() {
        skipLines(9)

        assertNextLine("[DEBUG] Harvest Estimate: Required actions on tile 1 were not performed: MOWING.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 1 changed to 1003800 g of APPLE.")

        skipLines(2)
        assertNextLine("[IMPORTANT] Simulation Statistics: Farm 0 collected 0 g of harvest.")
        listOf("POTATO", "WHEAT", "OAT", "PUMPKIN", "APPLE", "GRAPE", "ALMOND", "CHERRY").forEach { plant ->
            assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of $plant harvested: 0 g.")
        }
        assertNextLine(
            "[IMPORTANT] Simulation Statistics: Total harvest estimate still in fields and plantations: 1003800 g."
        )
    }
}
