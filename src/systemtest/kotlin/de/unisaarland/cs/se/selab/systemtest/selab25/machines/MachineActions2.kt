package de.unisaarland.cs.se.selab.systemtest.selab25.machines

import de.unisaarland.cs.se.selab.systemtest.api.SystemTestAssertionError
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class MachineActions2 : ExampleSystemTestExtension() {
    override val name = "Normal actions of machine, harvest calculation"
    override val description = "Simulate 4 ticks of machines behaviour"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "tasks/farm1_med.json"
    override val scenario = "tasks/empty_sce.json"
    override val map = "tasks/map1_med.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 14
    override val startYearTick = 9
    val str1 = "[IMPORTANT] Farm: Farm 0 starts its actions."
    val str2 = "[IMPORTANT] Farm: Farm 0 finished its actions."
    val str3 = "[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles."

    private suspend fun skipUntilString(startString: String): String {
        val line: String = getNextLine()
            ?: throw SystemTestAssertionError("End of log reached when there should be more.")
        return if (line.startsWith(startString)) {
            line
        } else {
            skipUntilString(startString)
        }
    }

    override suspend fun run() {
        // Skip the three initialization-success lines
        skipUntilString("[INFO] Simulation Info: Tick 2 started at tick 11 within the year.")

        assertNextLine(str3)
        assertNextLine(str1)
        assertNextLine(
            "[DEBUG] Farm: Farm 0 has the following active sowing plans it intends " +
                "to pursue in this tick: ."
        )
        assertNextLine(str2)
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 2 changed to 810000 g of POTATO.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 4 changed to 810000 g of POTATO.")
        assertNextLine("[DEBUG] Harvest Estimate: Required actions on tile 5 were not performed: MOWING.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 5 changed to 787320 g of CHERRY.")
        assertNextLine("[DEBUG] Harvest Estimate: Required actions on tile 8 were not performed: MOWING.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 8 changed to 787320 g of CHERRY.")
        assertNextLine("[DEBUG] Harvest Estimate: Required actions on tile 11 were not performed: MOWING.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 11 changed to 432114 g of APPLE.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 18 changed to 583200 g of ALMOND.")
        assertNextLine("[DEBUG] Harvest Estimate: Required actions on tile 29 were not performed: MOWING.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 29 changed to 432114 g of APPLE.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 27 changed to 874800 g of CHERRY.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 23 changed to 480127 g of APPLE.")
        assertNextLine("[INFO] Simulation Info: Tick 3 started at tick 12 within the year.")
        assertNextLine(str3)
        assertNextLine(str1)
        assertNextLine(
            "[DEBUG] Farm: Farm 0 has the following active sowing plans it intends" +
                " to pursue in this tick: ."
        )
        assertNextLine(str2)
        assertNextLine("[DEBUG] Harvest Estimate: Required actions on tile 2 were not performed: WEEDING.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 2 changed to 656100 g of POTATO.")
        assertNextLine("[DEBUG] Harvest Estimate: Required actions on tile 4 were not performed: WEEDING.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 4 changed to 656100 g of POTATO.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 5 changed to 708588 g of CHERRY.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 8 changed to 708588 g of CHERRY.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 11 changed to 283508 g of APPLE.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 18 changed to 524880 g of ALMOND.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 29 changed to 283508 g of APPLE.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 27 changed to 787320 g of CHERRY.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 23 changed to 315009 g of APPLE.")
        assertNextLine("[INFO] Simulation Info: Tick 4 started at tick 13 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        assertNextLine("[IMPORTANT] Farm: Farm 0 starts its actions.")
        assertNextLine(
            "[DEBUG] Farm: Farm 0 has the following active sowing plans " +
                "it intends to pursue in this tick: ."
        )
        assertNextLine("[IMPORTANT] Farm: Farm 0 finished its actions.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 2 changed to 590490 g of POTATO.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 4 changed to 590490 g of POTATO.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 5 changed to 637729 g of CHERRY.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 8 changed to 637729 g of CHERRY.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 11 changed to 186008 g of APPLE.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 18 changed to 472392 g of ALMOND.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 29 changed to 186008 g of APPLE.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 27 changed to 708588 g of CHERRY.")

        skipLines()
    }
}
