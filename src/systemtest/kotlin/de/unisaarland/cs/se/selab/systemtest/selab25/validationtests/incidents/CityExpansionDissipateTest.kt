package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents

import de.unisaarland.cs.se.selab.systemtest.selab25.SystemTestRegistration.assertEventually
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Check Cloud Creation
 */
class CityExpansionDissipateTest : ExampleSystemTestExtension() {

    override val name = "CityExpansion Dissipate"
    override val description = "CityExpansion on a Field that has a cloud "

    // Paths are relative from the src/systemtest/resources directory.
    override val farms = "sysFarm/fTwoCities.json"
    override val scenario = "sysScenario/TwoCitiesOneCloud.json"
    override val map = "sysMap/withnoAirflow.json"
    override val logLevel = "DEBUG"
    override val maxTicks = 3
    override val startYearTick = 1

    override suspend fun run() {
        assertEventually(

            "[INFO] Initialization Info: withnoAirflow.json successfully parsed and validated.",
            "[INFO] Initialization Info: fTwoCities.json successfully parsed and validated.",
            "[INFO] Initialization Info: TwoCitiesOneCloud.json successfully parsed and validated.",
            "[INFO] Simulation Info: Simulation started at tick 1 within the year.",
            "[INFO] Simulation Info: Tick 0 started at tick 1 within the year.",

        )
        assertEventually(
            "[INFO] Simulation Info: Tick 1 started at tick 2 within the year.",
            "[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.",
            "[IMPORTANT] Farm: Farm 1 starts its actions.",
            "[DEBUG] Farm: Farm 1 has the following active sowing plans it intends to pursue in this tick: .",
            "[IMPORTANT] Farm: Farm 1 finished its actions.",
            "[IMPORTANT] Incident: Incident 3 of type CITY_EXPANSION happened and affected tiles 36.",
            "[INFO] Cloud Dissipation: Cloud 0 got stuck on tile 36.",
            "[INFO] Simulation Info: Tick 2 started at tick 3 within the year.",
            "[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.",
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
