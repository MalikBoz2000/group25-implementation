package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents

import de.unisaarland.cs.se.selab.systemtest.selab25.SystemTestRegistration.assertEventually
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension
/**
 * System test for checking if CE makes drought invalid in the same tick if it is executed first
 */
class BeeHappyinMeadow : ExampleSystemTestExtension() {
    override val name = "Bee Happy started at meadow "
    override val description = "Checks if BEE HAPPY happens"

    override val map = "sysMap/meadowInmiddle.json"
    override val farms = "sysFarm/farmforMeadow.json"
    override val scenario = "incident/scenario5_beehappy.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 18
    override val startYearTick = 19

    override suspend fun run() {
        assertEventually(

            "[IMPORTANT] Incident: Incident 1 of type BEE_HAPPY happened and affected tiles 1,4.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 1 changed to 60406 g of APPLE.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 3 changed to 360000 g of ALMOND.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 4 changed to 594000 g of CHERRY.",
            "[INFO] Simulation Info: Tick 15 started at tick 10 within the year.",

        )
        assertEventually(
            "[INFO] Harvest Estimate: Harvest estimate on tile 1 changed to 39631 g of APPLE.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 3 changed to 324000 g of ALMOND.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 4 changed to 534600 g of CHERRY.",
            "[INFO] Simulation Info: Tick 16 started at tick 11 within the year.",
            "[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.",
            "[IMPORTANT] Farm: Farm 0 starts its actions.",
            "[DEBUG] Farm: Farm 0 has the following active sowing plans it intends to pursue in this tick: .",
            "[IMPORTANT] Farm: Farm 0 finished its actions.",
            "[DEBUG] Harvest Estimate: Required actions on tile 1 were not performed: MOWING.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 1 changed to 23400 g of APPLE.",
            "[DEBUG] Harvest Estimate: Required actions on tile 3 were not performed: MOWING.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 3 changed to 262440 g of ALMOND.",
            "[DEBUG] Harvest Estimate: Required actions on tile 4 were not performed: MOWING.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 4 changed to 433026 g of CHERRY.",
            "[INFO] Simulation Info: Tick 17 started at tick 12 within the year.",
            "[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.",
            "[IMPORTANT] Farm: Farm 0 starts its actions.",
            "[DEBUG] Farm: Farm 0 has the following active sowing plans it intends to pursue in this tick: .",
            "[IMPORTANT] Farm: Farm 0 finished its actions.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 1 changed to 15352 g of APPLE.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 3 changed to 236196 g of ALMOND.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 4 changed to 389723 g of CHERRY.",
            "[IMPORTANT] Simulation Info: Simulation ended at tick 18.",
            "[IMPORTANT] Simulation Info: Simulation statistics are calculated.",
            "[IMPORTANT] Simulation Statistics: Farm 0 collected 0 g of harvest.",
            "[IMPORTANT] Simulation Statistics: Total amount of POTATO harvested: 0 g.",
            "[IMPORTANT] Simulation Statistics: Total amount of WHEAT harvested: 0 g.",
            "[IMPORTANT] Simulation Statistics: Total amount of OAT harvested: 0 g.",
            "[IMPORTANT] Simulation Statistics: Total amount of PUMPKIN harvested: 0 g.",
            "[IMPORTANT] Simulation Statistics: Total amount of APPLE harvested: 0 g.",
            "[IMPORTANT] Simulation Statistics: Total amount of GRAPE harvested: 0 g.",
            "[IMPORTANT] Simulation Statistics: Total amount of ALMOND harvested: 0 g.",
            "[IMPORTANT] Simulation Statistics: Total amount of CHERRY harvested: 0 g.",
            "[IMPORTANT] Simulation Statistics: Total harvest estimate still in fields and plantations: 1721271 g.",
        )
    }
}
