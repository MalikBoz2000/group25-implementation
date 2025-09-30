package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents

import de.unisaarland.cs.se.selab.systemtest.selab25.SystemTestRegistration.assertEventually
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test for simple cloud movement eastwards
 */
class StackedDroughtsLONGexecONPlantationTest : ExampleSystemTestExtension() {
    override val name = "StackedDroughtsLONGexecONPlantationTest"
    override val description = "Drought stacked in different ticks on plantation"

    override val map = "testConfig/small_map_PlantationDrought.json"
    override val farms = "farm_json/farm_small_map_PLantation.json"
    override val scenario = "incident/scenario_small_map_droughtsStack.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 18
    override val startYearTick = 1

    override suspend fun run() {
        assertEventually(
            "[INFO] Initialization Info: small_map_PlantationDrought.json successfully parsed and validated."
        )
        assertEventually(

            "[IMPORTANT] Incident: Incident 1 of type DROUGHT happened and affected tiles 2,7,14.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 2 changed to 0 g of APPLE.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 7 changed to 0 g of CHERRY.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 14 changed to 0 g of ALMOND.",
            "[INFO] Simulation Info: Tick 11 started at tick 12 within the year.",

        )
        assertEventually(
            "[IMPORTANT] Incident: Incident 2 of type DROUGHT happened and affected tiles 2,7,14."

        )
        assertEventually(
            "[DEBUG] Cloud Position: Cloud 0 is on tile 7, where the amount of sunlight is 118.",

        )
        assertEventually(

            "[DEBUG] Cloud Position: Cloud 0 is on tile 7, where the amount of sunlight is 118."

        )

        assertEventually(

            "[DEBUG] Cloud Position: Cloud 0 is on tile 7, where the amount of sunlight is 104."

        )
        assertEventually(
            "[INFO] Simulation Info: Tick 16 started at tick 17 within the year.",
            "[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.",
            "[DEBUG] Cloud Position: Cloud 0 is on tile 7, where the amount of sunlight is 76.",
            "[IMPORTANT] Farm: Farm 1 starts its actions.",
            "[DEBUG] Farm: Farm 1 has the following active sowing plans it intends to pursue in this tick: .",
            "[IMPORTANT] Farm: Farm 1 finished its actions.",
            "[INFO] Simulation Info: Tick 17 started at tick 18 within the year.",
            "[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.",
            "[DEBUG] Cloud Position: Cloud 0 is on tile 7, where the amount of sunlight is 76.",
            "[IMPORTANT] Farm: Farm 1 starts its actions.",
            "[DEBUG] Farm: Farm 1 has the following active sowing plans it intends to pursue in this tick: .",
            "[IMPORTANT] Farm: Farm 1 finished its actions.",
            "[IMPORTANT] Simulation Info: Simulation ended at tick 18.",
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
            "[IMPORTANT] Simulation Statistics: Total harvest estimate still in fields and plantations: 0 g.",
        )
    }
}
