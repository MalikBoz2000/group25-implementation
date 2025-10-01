package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents

import de.unisaarland.cs.se.selab.systemtest.selab25.SystemTestRegistration.assertEventually
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Check Cloud Creation
 */
class CloudCreationTests : ExampleSystemTestExtension() {

    override val name = "CloudCreationTests"
    override val description = "Cloud Creation radius"

    // Paths are relative from the src/systemtest/resources directory.
    override val farms = "sysFarm/fTwoCities.json"
    override val scenario = "testConfig/cloud_creatioScnario.json"
    override val map = "sysMap/twoCities.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 3
    override val startYearTick = 1

    override suspend fun run() {
        assertEventually(

            "[IMPORTANT] Incident: Incident 0 of type CLOUD_CREATION " +
                "happened and affected tiles 12,21,22,24,25,26,28,29,32,33,34,35,36,37.",
            "[IMPORTANT] Cloud Union: Clouds 0 and 9 united to cloud 10 with 7500 L water and duration 2 on tile 32.",
            "[INFO] Simulation Info: Tick 2 started at tick 3 within the year.",
            "[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.",
            "[INFO] Cloud Movement: Cloud 6 with 4000 L water moved from tile 26 to tile 36.",
            "[IMPORTANT] Cloud Union: Clouds 14 and 6 united to cloud 16 with 8000 L water and duration 5 on tile 36.",
            "[IMPORTANT] Cloud Rain: Cloud 10 on tile 32 rained down 210 L water.",
            "[INFO] Cloud Movement: Cloud 15 with 4000 L water moved from tile 37 to tile 26.",
            "[DEBUG] Cloud Movement: On tile 37, the amount of sunlight is 109.",
            "[INFO] Cloud Movement: Cloud 15 with 4000 L water moved from tile 26 to tile 36.",
            "[IMPORTANT] Cloud Union: Clouds 16 and 15 united to cloud 17 with " +
                "12000 L water and duration 5 on tile 36.",
            "[IMPORTANT] Cloud Rain: Cloud 17 on tile 36 rained down 12000 L water.",
            "[INFO] Cloud Dissipation: Cloud 17 dissipates on tile 36.",
            "[DEBUG] Cloud Position: Cloud 10 is on tile 32, where the amount of sunlight is 62.",
            "[DEBUG] Cloud Position: Cloud 11 is on tile 33, where the amount of sunlight is 62.",
            "[DEBUG] Cloud Position: Cloud 13 is on tile 35, where the amount of sunlight is 62.",
            "[IMPORTANT] Farm: Farm 1 starts its actions.",
            "[DEBUG] Farm: Farm 1 has the following active sowing plans it intends to pursue in this tick: .",
            "[IMPORTANT] Farm: Farm 1 finished its actions.",
            "[IMPORTANT] Simulation Info: Simulation ended at tick 3.",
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
            "[IMPORTANT] Simulation Statistics: Total harvest estimate still in fields and plantations: 2000000 g.",
        )
    }
}
