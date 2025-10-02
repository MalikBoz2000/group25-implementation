package de.unisaarland.cs.se.selab.systemtest.selab25.harvesttests

import de.unisaarland.cs.se.selab.systemtest.selab25.SystemTestRegistration.skipUntilString
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.LogLevel
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.LogType

/**
 * Example system test
 */
class Potato1 : ExampleSystemTestExtension() {
    override val name = "Sowing Potato 1"
    override val description = "Just let Potato grow, with all actions done"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "harvest/potato_farm1.json"
    override val scenario = "example/scenario.json"
    override val map = "harvest/useful_map0.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 8
    override val startYearTick = 10

    override suspend fun run() {
        val start = "[INFO] Harvest Estimate: Harvest estimate on tile 2"
        skipUntilString(start)
        assertCurrentLine("[INFO] Harvest Estimate: Harvest estimate on tile 2 changed to 900000 g of POTATO.")
//
        skipUntilString(start)
        assertCurrentLine("[INFO] Harvest Estimate: Harvest estimate on tile 2 changed to 810000 g of POTATO.")
//
        skipUntilString(start)
        assertCurrentLine("[INFO] Harvest Estimate: Harvest estimate on tile 2 changed to 729000 g of POTATO.")
//
        skipUntilString(start)
        assertCurrentLine("[INFO] Harvest Estimate: Harvest estimate on tile 2 changed to 656100 g of POTATO.")
//
        skipUntilString(start)
        assertCurrentLine("[INFO] Harvest Estimate: Harvest estimate on tile 2 changed to 590490 g of POTATO.")

        skipUntilLogType(LogLevel.IMPORTANT, LogType.SIMULATION_STATISTICS)
        assertCurrentLine("[IMPORTANT] Simulation Statistics: Farm 0 collected 590490 g of harvest.")

        skipLines()
    }
}
