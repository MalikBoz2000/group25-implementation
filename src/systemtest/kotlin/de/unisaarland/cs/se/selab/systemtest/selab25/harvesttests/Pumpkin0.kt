package de.unisaarland.cs.se.selab.systemtest.selab25.harvesttests

import de.unisaarland.cs.se.selab.systemtest.selab25.SystemTestRegistration.skipUntilString
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class Pumpkin0 : ExampleSystemTestExtension() {
    override val name = "Sowing Pumpkin 0"
    override val description = "Just let Pumpkin grow, with all actions missed"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "harvest/pumpkin_farm0.json"
    override val scenario = "example/scenario.json"
    override val map = "harvest/useful_map0.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 7
    override val startYearTick = 14

    override suspend fun run() {
        val start = "[INFO] Harvest Estimate: Harvest estimate on tile 2"
        skipUntilString(start)
        assertCurrentLine("[INFO] Harvest Estimate: Harvest estimate on tile 2 changed to 288000 g of PUMPKIN.")

        skipUntilString(start)
        assertCurrentLine("[INFO] Harvest Estimate: Harvest estimate on tile 2 changed to 259200 g of PUMPKIN.")

        skipUntilString(start)
        assertCurrentLine("[INFO] Harvest Estimate: Harvest estimate on tile 2 changed to 209952 g of PUMPKIN.")

        skipUntilString(start)
        assertCurrentLine("[INFO] Harvest Estimate: Harvest estimate on tile 2 changed to 188956 g of PUMPKIN.")

        skipUntilString(start)
        assertCurrentLine("[INFO] Harvest Estimate: Harvest estimate on tile 2 changed to 0 g of PUMPKIN.")

        skipLines()
    }
}
