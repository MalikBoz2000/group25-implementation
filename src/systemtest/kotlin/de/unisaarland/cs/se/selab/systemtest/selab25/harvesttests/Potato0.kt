package de.unisaarland.cs.se.selab.systemtest.selab25.harvesttests

import de.unisaarland.cs.se.selab.systemtest.selab25.SystemTestRegistration.skipUntilString
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class Potato0 : ExampleSystemTestExtension() {
    override val name = "Sowing Potato 0"
    override val description = "Just let potato grow, with all actions missed"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "harvest/potato_farm0.json"
    override val scenario = "example/scenario.json"
    override val map = "harvest/useful_map0.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 9
    override val startYearTick = 12

    override suspend fun run() {
        val estimateStart = "[INFO] Harvest Estimate"
        val missWeeding = "[DEBUG] Harvest Estimate: Required actions on tile 2 were not performed: WEEDING."

        skipUntilString(estimateStart)
        assertCurrentLine("[INFO] Harvest Estimate: Harvest estimate on tile 1 changed to 1115370 g of APPLE.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 2 changed to 576000 g of POTATO.")

        skipUntilString(estimateStart)
        assertCurrentLine("[INFO] Harvest Estimate: Harvest estimate on tile 1 changed to 731793 g of APPLE.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 2 changed to 518400 g of POTATO.")

        skipUntilString(estimateStart)
        assertCurrentLine("[INFO] Harvest Estimate: Harvest estimate on tile 1 changed to 480127 g of APPLE.")
        assertNextLine(missWeeding)
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 2 changed to 419904 g of POTATO.")

        skipUntilString(estimateStart)
        assertCurrentLine("[INFO] Harvest Estimate: Harvest estimate on tile 1 changed to 315009 g of APPLE.")

        skipUntilString(estimateStart)
        assertCurrentLine("[INFO] Harvest Estimate: Harvest estimate on tile 1 changed to 206676 g of APPLE.")
        assertNextLine(missWeeding)
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 2 changed to 377913 g of POTATO.")

        skipUntilString(estimateStart)
        assertCurrentLine("[INFO] Harvest Estimate: Harvest estimate on tile 1 changed to 135599 g of APPLE.")

        skipUntilString(estimateStart)
        assertCurrentLine("[INFO] Harvest Estimate: Harvest estimate on tile 1 changed to 98851 g of APPLE.")
        assertNextLine(missWeeding)
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 2 changed to 340121 g of POTATO.")

        skipUntilString(estimateStart)
        assertCurrentLine("[INFO] Harvest Estimate: Harvest estimate on tile 1 changed to 40034 g of APPLE.")

        skipUntilString(estimateStart)
        assertCurrentLine("[INFO] Harvest Estimate: Harvest estimate on tile 1 changed to 0 g of APPLE.")
        assertNextLine("[DEBUG] Harvest Estimate: Required actions on tile 2 were not performed: WEEDING,HARVESTING.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 2 changed to 0 g of POTATO.")

        skipLines()
    }
}
