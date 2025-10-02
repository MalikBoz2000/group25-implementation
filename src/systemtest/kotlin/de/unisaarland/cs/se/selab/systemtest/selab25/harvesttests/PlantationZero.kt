package de.unisaarland.cs.se.selab.systemtest.selab25.harvesttests

import de.unisaarland.cs.se.selab.systemtest.selab25.SystemTestRegistration.assertEventually
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class PlantationZero : ExampleSystemTestExtension() {
    override val name = "plantation tick 21 zero by moisture log"
    override val description = "plantation tick 21 zero by moisture logged after missing irrigating"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "incident/farm_smallmap.json"
    override val scenario = "example/scenario.json"
    override val map = "incident/plant_smallmap.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 3
    override val startYearTick = 21

    override suspend fun run() {
        assertEventually(
            "[INFO] Simulation Info: Tick 0 started at tick 21 within the year.",
            "[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 1 PLANTATION tiles.",
            "[IMPORTANT] Farm: Farm 0 starts its actions.",
            "[DEBUG] Farm: Farm 0 has the following active sowing plans it intends to pursue in this tick: .",
            "[IMPORTANT] Farm: Farm 0 finished its actions.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 1 changed to 1530000 g of APPLE.",
            "[DEBUG] Harvest Estimate: Required actions on tile 8 were not performed: IRRIGATING.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 8 changed to 0 g of ALMOND.",
            "[INFO] Simulation Info: Tick 1 started at tick 22 within the year."

        )
    }
}
