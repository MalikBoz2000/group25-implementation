package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents

import de.unisaarland.cs.se.selab.systemtest.selab25.SystemTestRegistration.assertEventually
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.StackedDroughtsThenSowTest.Go.FARM_ACTIVE_SOWING_PLAN_1
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.StackedDroughtsThenSowTest.Go.FARM_ACTIVE_SOWING_PLAN_2
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.StackedDroughtsThenSowTest.Go.FARM_FINISHED_ACTIONS
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.StackedDroughtsThenSowTest.Go.FARM_START_ACTIONS

/**
 * System test for simple cloud movement eastwards
 */
class StackedDroughtsThenSowTest : ExampleSystemTestExtension() {
    override val name = "StackedDroughtsThenSowTest"
    override val description = "Drought stacked in different ticks then sow"

    override val map = "testConfig/small_map_oatsandPumpkin.json"
    override val farms = "farm_json/farm_small_map_oatsandpotato.json"
    override val scenario = "incident/scenario_small_map_drought.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 13
    override val startYearTick = 1

    /**  */
    object Go {
        const val FARM_FINISHED_ACTIONS = "[IMPORTANT] Farm: Farm 1 finished its actions."
        const val FARM_START_ACTIONS = "[IMPORTANT] Farm: Farm 1 starts its actions."
        const val MACHINE_FINISHED = "[IMPORTANT] Farm Machine: Machine 1 is " +
            "finished and returns to the shed at 5."
        const val FARM_ACTIVE_SOWING_PLAN_1 =
            "[DEBUG] Farm: Farm 1 has the following active sowing plans it intends to pursue in this tick: 1."
        const val FARM_ACTIVE_SOWING_PLAN_2 = "[DEBUG] Farm: Farm 1 has the following active " +
            "sowing plans it intends to pursue in this tick: 2."
    }

    override suspend fun run() {
// Initialization

        assertEventually(
            FARM_ACTIVE_SOWING_PLAN_1,
            "[IMPORTANT] Farm Action: Machine 1 performs SOWING on tile 7 for 4 days.",
            "[IMPORTANT] Farm Sowing: Machine 1 has sowed OAT according to sowing plan 1.",
            "[IMPORTANT] Farm Action: Machine 1 performs SOWING on tile 14 for 4 days.",
            "[IMPORTANT] Farm Sowing: Machine 1 has sowed OAT according to sowing plan 1.",

        )
        assertEventually(
            "[INFO] Harvest Estimate: Harvest estimate on tile 7 changed to 1080000 g of OAT.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 14 changed to 1080000 g of OAT.",
        )
        assertEventually(
            "[IMPORTANT] Farm Action: Machine 1 performs WEEDING on tile 7 for 4 days.",
            "[IMPORTANT] Farm Action: Machine 1 performs WEEDING on tile 14 for 4 days.",
            "[IMPORTANT] Farm Machine: Machine 1 is finished and returns to the shed at 5.",
            FARM_FINISHED_ACTIONS,
            "[IMPORTANT] Incident: Incident 1 of type DROUGHT happened and affected tiles 2,7,14.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 7 changed to 0 g of OAT.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 14 changed to 0 g of OAT.",
        )
        assertEventually(
            FARM_ACTIVE_SOWING_PLAN_2,
            FARM_FINISHED_ACTIONS,
            "[INFO] Simulation Info: Tick 11 started at tick 12 within the year.",
            "[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.",
            FARM_START_ACTIONS,
            FARM_ACTIVE_SOWING_PLAN_2,
            "[IMPORTANT] Farm Action: Machine 1 performs SOWING on tile 7 for 4 days.",
            "[IMPORTANT] Farm Sowing: Machine 1 has sowed PUMPKIN according to sowing plan 2.",
            "[IMPORTANT] Farm Action: Machine 1 performs SOWING on tile 14 for 4 days.",
            "[IMPORTANT] Farm Sowing: Machine 1 has sowed PUMPKIN according to sowing plan 2.",
            "[IMPORTANT] Farm Machine: Machine 1 is finished and returns to the shed at 5.",
            FARM_FINISHED_ACTIONS,
            "[DEBUG] Harvest Estimate: Required actions on tile 7 were not performed: IRRIGATING.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 7 changed to 0 g of PUMPKIN.",
            "[DEBUG] Harvest Estimate: Required actions on tile 14 were not performed: IRRIGATING.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 14 changed to 0 g of PUMPKIN.",

            "[INFO] Simulation Info: Tick 12 started at tick 13 within the year.",
            "[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.",
            FARM_START_ACTIONS,
            "[DEBUG] Farm: Farm 1 has the following active sowing plans it intends to pursue in this tick: .",
            FARM_FINISHED_ACTIONS,
            "[IMPORTANT] Simulation Info: Simulation ended at tick 13.",
            "[IMPORTANT] Simulation Info: Simulation statistics are calculated.",
            "[IMPORTANT] Simulation Statistics: Farm 1 collected 0 g of harvest.",
            "[IMPORTANT] Simulation Statistics: Total amount of POTATO harvested: 0 g.",
            "[IMPORTANT] Simulation Statistics: Total amount of WHEAT harvested: 0 g.",
            "[IMPORTANT] Simulation Statistics: Total amount of OAT harvested: 0 g.",
            "[IMPORTANT] Simulation Statistics: Total amount of PUMPKIN harvested: 0 g.",
            "[IMPORTANT] Simulation Statistics: Total amount of APPLE harvested: 0 g.",
            "[IMPORTANT] Simulation Statistics: Total amount of GRAPE harvested: 0 g.",
            "[IMPORTANT] Simulation Statistics: Total amount of ALMOND harvested: 0 g.",
            "[IMPORTANT] Simulation Statistics: Total amount of CHERRY harvested: 0 g.",
            "[IMPORTANT] Simulation Statistics: Total harvest estimate still in fields and plantations: 0 g."
        )
    }
}
