package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents

import de.unisaarland.cs.se.selab.systemtest.selab25.SystemTestRegistration.assertEventually
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension
/**
 * System test for checking if CE makes drought invalid in the same tick if it is executed first
 */
class MowingNeedReset : ExampleSystemTestExtension() {
    override val name = "DroughtTest"
    override val description = "check if this passes with out a log message of harvest"

    override val map = "harvest/mowing_map.json"
    override val farms = "harvest/farm_grape.json"
    override val scenario = "harvest/grape_sce.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 4
    override val startYearTick = 7

    override suspend fun run() {
        assertEventually(
            "[INFO] Simulation Info: Tick 5 started at tick 11 within the year.",
            "[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.",
            "[IMPORTANT] Farm: Farm 0 starts its actions.",
            "[DEBUG] Farm: Farm 0 has the following active sowing plans it intends to pursue in this tick: .",
            "[IMPORTANT] Farm: Farm 0 finished its actions.",
            "[IMPORTANT] Incident: Incident 1 of type ANIMAL_ATTACK happened and affected tiles 1,2.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 1 changed to 167407 g of APPLE.",
            "[INFO] Simulation Info: Tick 6 started at tick 12 within the year."

        )
    }
}
