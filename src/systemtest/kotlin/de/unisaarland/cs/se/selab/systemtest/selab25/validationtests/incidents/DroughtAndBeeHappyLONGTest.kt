package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents

import de.unisaarland.cs.se.selab.systemtest.selab25.SystemTestRegistration.assertEventually
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension
/**
 * System test for checking if CE makes drought invalid in the same tick if it is executed first
 */
class DroughtAndBeeHappyLONGTest : ExampleSystemTestExtension() {
    override val name = "Drought and Bee Happy longer exec"
    override val description = "Checks if BEE HAPPY happens in a disabled plantation"

    override val map = "incident/bee_smallmapmeadow.json"
    override val farms = "incident/farm_smallmap.json"
    override val scenario = "incident/scenario4_beehappy.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 18
    override val startYearTick = 19

    override suspend fun run() {


        assertEventually(

            "[INFO] Harvest Estimate: Harvest estimate on tile 1 changed to 1530000 g of APPLE.",
            "[INFO] Simulation Info: Tick 3 started at tick 22 within the year.",
            "[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.",

        )
        assertEventually(
            "[IMPORTANT] Incident: Incident 0 of type DROUGHT happened and affected tiles 1.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 1 changed to 0 g of APPLE."
        )

        assertEventually(
            "[INFO] Simulation Info: Tick 9 started at tick 4 within the year.",
            "[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 1 PLANTATION tiles.",
            "[IMPORTANT] Farm: Farm 0 starts its actions.",
            "[DEBUG] Farm: Farm 0 has the following active sowing plans it intends to pursue in this tick: .",
            "[IMPORTANT] Farm: Farm 0 finished its actions.",
            "[DEBUG] Harvest Estimate: Required actions on tile 8 were not performed: CUTTING.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 8 changed to 600000 g of CHERRY."
        )
        assertEventually(
            "[INFO] Simulation Info: Tick 14 started at tick 9 within the year.",
            "[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 1 PLANTATION tiles.",
            "[IMPORTANT] Farm: Farm 0 starts its actions.",
            "[DEBUG] Farm: Farm 0 has the following active sowing plans it intends to pursue in this tick: .",
            "[IMPORTANT] Farm: Farm 0 finished its actions.",
            "[IMPORTANT] Incident: Incident 1 of type BEE_HAPPY happened and affected tiles 8.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 8 changed to 594000 g of CHERRY.",
        )
    }
}
