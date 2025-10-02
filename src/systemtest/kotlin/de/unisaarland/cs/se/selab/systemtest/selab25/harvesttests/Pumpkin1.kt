package de.unisaarland.cs.se.selab.systemtest.selab25.harvesttests

import de.unisaarland.cs.se.selab.systemtest.selab25.SystemTestRegistration.skipUntilString
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class Pumpkin1 : ExampleSystemTestExtension() {
    override val name = "Sowing Oat 0"
    override val description = "Just let Oat grow, with all actions missed"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "harvest/oat_farm0.json"
    override val scenario = "example/scenario.json"
    override val map = "harvest/useful_map0.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 11
    override val startYearTick = 8

    override suspend fun run() {
        val start = "[INFO] Harvest Estimate: Harvest estimate on tile 2"
        skipUntilString(start)
        assertCurrentLine("[INFO] Harvest Estimate: Harvest estimate on tile 2 changed to 622080 g of OAT.")

        skipUntilString(start)
        assertCurrentLine("[INFO] Harvest Estimate: Harvest estimate on tile 2 changed to 408145 g of OAT.")

        skipUntilString(start)
        assertCurrentLine("[INFO] Harvest Estimate: Harvest estimate on tile 2 changed to 267783 g of OAT.")

        skipUntilString(start)
        assertCurrentLine("[INFO] Harvest Estimate: Harvest estimate on tile 2 changed to 175690 g of OAT.")

        skipUntilString(start)
        assertCurrentLine("[INFO] Harvest Estimate: Harvest estimate on tile 2 changed to 128077 g of OAT.")

        skipUntilString(start)
        assertCurrentLine("[INFO] Harvest Estimate: Harvest estimate on tile 2 changed to 93367 g of OAT.")

        skipUntilString(start)
        assertCurrentLine("[INFO] Harvest Estimate: Harvest estimate on tile 2 changed to 68064 g of OAT.")

        skipUntilString(start)
        assertCurrentLine("[INFO] Harvest Estimate: Harvest estimate on tile 2 changed to 55131 g of OAT.")

        skipUntilString(start)
        assertCurrentLine("[INFO] Harvest Estimate: Harvest estimate on tile 2 changed to 35724 g of OAT.")

        skipUntilString(start)
        assertCurrentLine("[INFO] Harvest Estimate: Harvest estimate on tile 2 changed to 25720 g of OAT.")

        skipUntilString(start)
        assertCurrentLine("[INFO] Harvest Estimate: Harvest estimate on tile 2 changed to 0 g of OAT.")
        skipLines()
    }
}
