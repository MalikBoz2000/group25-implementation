package de.unisaarland.cs.se.selab.systemtest.selab25.simulationtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * This is a full Simulation Test that checks the whole Scenario 3 provided in the specifications.
 * It includes, Cloud Movement and Incidents Happening for only 1 Tick
 */
class FullSimulationPotato : ExampleSystemTestExtension() {
    override val name = "Testing Simulation Scenario for Potato Sowing"
    override val description = "Testing that bee happy does not affect the harvest as it is potato."

    override val farms = "testConfig/farm_full_POTATO.json"
    override val scenario = "testConfig/scenario_seq_3.json"
    override val map = "testConfig/map_full_POTATO.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 2
    override val startYearTick = 9 // Start in October, the wheat sowing season

    override suspend fun run() {
        assertInitialization()
        assertSimulationStart()
        assertCloud3Movements()
        assertCloudUnionAndMovements()
        assertCloud10RainAndMovements()
        assertCloudDissipation()
        assertFarm2Tick0()
        assertHarvestEstimatesTick0()
        assertSimulationTick1()
        assertFarm2Tick1()
        assertIncidentsTick1()
        assertHarvestEstimatesTick1()
        assertSimulationEnd()
        assertSimulationStatistics()
    }

    private suspend fun assertInitialization() {
        assertNextLine("[INFO] Initialization Info: map_full_POTATO.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: farm_full_POTATO.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: scenario_seq_3.json successfully parsed and validated.")
    }

    private suspend fun assertSimulationStart() {
        assertNextLine("[INFO] Simulation Info: Simulation started at tick 9 within the year.")
        assertNextLine("[INFO] Simulation Info: Tick 0 started at tick 9 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
    }

    private suspend fun assertCloud3Movements() {
        assertNextLine("[INFO] Cloud Movement: Cloud 3 with 4000 L water moved from tile 23 to tile 22.")
        assertNextLine("[INFO] Cloud Movement: Cloud 3 with 4000 L water moved from tile 22 to tile 21.")
        assertNextLine("[INFO] Cloud Movement: Cloud 3 with 4000 L water moved from tile 21 to tile 20.")
        assertNextLine("[INFO] Cloud Movement: Cloud 3 with 4000 L water moved from tile 20 to tile 18.")
    }

    private suspend fun assertCloudUnionAndMovements() {
        assertNextLine(
            "[IMPORTANT] Cloud Union: Clouds 5 and 3 united to cloud 10 with 6000 L water and duration -1 on tile 18."
        )
        assertNextLine("[INFO] Cloud Movement: Cloud 9 with 4500 L water moved from tile 12 to tile 10.")
        assertNextLine("[DEBUG] Cloud Movement: On tile 12, the amount of sunlight is 165.")
        assertNextLine("[INFO] Cloud Movement: Cloud 9 with 4500 L water moved from tile 10 to tile 9.")
        assertNextLine("[DEBUG] Cloud Movement: On tile 10, the amount of sunlight is 165.")
        assertNextLine("[INFO] Cloud Movement: Cloud 9 with 4500 L water moved from tile 9 to tile 8.")
        assertNextLine("[INFO] Cloud Movement: Cloud 9 with 4500 L water moved from tile 8 to tile 6.")
    }

    private suspend fun assertCloud10RainAndMovements() {
        assertNextLine("[IMPORTANT] Cloud Rain: Cloud 10 on tile 18 rained down 100 L water.")
        assertNextLine("[INFO] Cloud Movement: Cloud 10 with 5900 L water moved from tile 18 to tile 17.")
        assertNextLine("[DEBUG] Cloud Movement: On tile 18, the amount of sunlight is 165.")
        assertNextLine("[IMPORTANT] Cloud Rain: Cloud 10 on tile 17 rained down 100 L water.")
        assertNextLine("[INFO] Cloud Movement: Cloud 10 with 5800 L water moved from tile 17 to tile 150.")
        assertNextLine("[DEBUG] Cloud Movement: On tile 17, the amount of sunlight is 165.")
        assertNextLine("[IMPORTANT] Cloud Rain: Cloud 10 on tile 150 rained down 100 L water.")
        assertNextLine("[INFO] Cloud Movement: Cloud 10 with 5700 L water moved from tile 150 to tile 80.")
        assertNextLine("[DEBUG] Cloud Movement: On tile 150, the amount of sunlight is 165.")
        assertNextLine("[IMPORTANT] Cloud Rain: Cloud 10 on tile 80 rained down 5700 L water.")
    }

    private suspend fun assertCloudDissipation() {
        assertNextLine("[INFO] Cloud Dissipation: Cloud 10 dissipates on tile 80.")
    }

    private suspend fun assertFarm2Tick0() {
        assertNextLine("[IMPORTANT] Farm: Farm 2 starts its actions.")
        assertNextLine(
            "[DEBUG] Farm: Farm 2 has the following active sowing plans it intends to pursue in this tick: ."
        )
        assertNextLine("[IMPORTANT] Farm: Farm 2 finished its actions.")
    }

    private suspend fun assertHarvestEstimatesTick0() {
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 17 changed to 1080000 g of CHERRY.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 18 changed to 1080000 g of CHERRY.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 150 changed to 1080000 g of CHERRY.")
    }

    private suspend fun assertSimulationTick1() {
        assertNextLine("[INFO] Simulation Info: Tick 1 started at tick 10 within the year.")
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
    }

    private suspend fun assertFarm2Tick1() {
        assertNextLine("[IMPORTANT] Farm: Farm 2 starts its actions.")
        assertNextLine(
            "[DEBUG] Farm: Farm 2 has the following active sowing plans it intends to pursue in this tick: 1."
        )
        assertNextLine("[IMPORTANT] Farm Action: Machine 5 performs SOWING on tile 10 for 7 days.")
        assertNextLine("[IMPORTANT] Farm Sowing: Machine 5 has sowed POTATO according to sowing plan 1.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 5 is finished and returns to the shed at 30.")
        assertNextLine("[IMPORTANT] Farm: Farm 2 finished its actions.")
    }

    private suspend fun assertIncidentsTick1() {
        assertNextLine("[IMPORTANT] Incident: Incident 2 of type ANIMAL_ATTACK happened and affected tiles 11,18.")
        assertNextLine("[IMPORTANT] Incident: Incident 3 of type BEE_HAPPY happened and affected tiles .")
    }

    private suspend fun assertHarvestEstimatesTick1() {
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 10 changed to 900000 g of POTATO.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 17 changed to 972000 g of CHERRY.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 18 changed to 874800 g of CHERRY.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 150 changed to 972000 g of CHERRY.")
    }

    private suspend fun assertSimulationEnd() {
        assertNextLine("[IMPORTANT] Simulation Info: Simulation ended at tick 2.")
        assertNextLine("[IMPORTANT] Simulation Info: Simulation statistics are calculated.")
    }

    private suspend fun assertSimulationStatistics() {
        assertNextLine("[IMPORTANT] Simulation Statistics: Farm 2 collected 0 g of harvest.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of POTATO harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of WHEAT harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of OAT harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of PUMPKIN harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of APPLE harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of GRAPE harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of ALMOND harvested: 0 g.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Total amount of CHERRY harvested: 0 g.")
        assertNextLine(
            "[IMPORTANT] Simulation Statistics: Total harvest estimate still in fields and plantations: 3718800 g."
        )
    }
}
