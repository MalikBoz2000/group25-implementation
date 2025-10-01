package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * documentation
 */
class TestMatlab : ExampleSystemTestExtension() {
    override val name = "TestMatlab"
    override val description =
        "we have a field with a very low moisture capacity, where there is a cloud and we rain there every tick"

    override val logLevel = "DEBUG"
    override val maxTicks = 30
    override val startYearTick = 1

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "testConfig/farm_test.json"
    override val scenario = "testConfig/scenario_test.json"
    override val map = "testConfig/map_test.json"

    // Reusable strings for common log messages
    private val farmStarts = "[IMPORTANT] Farm: Farm 2 starts its actions."
    private val farmFinishes = "[IMPORTANT] Farm: Farm 2 finished its actions."
    private val activeSowing = "[DEBUG] Farm: Farm 2" +
        " has the following active sowing plans it intends to pursue in this tick: 1."
    private val noActiveSowing = "[DEBUG] Farm: Farm 2" +
        " has the following active sowing plans it intends to pursue in this tick: ."
    private val noMoistureProblems = "[INFO] Soil Moisture:" +
        " The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles."

    override suspend fun run() {
        assertInitialization()
        // Assert ticks 0-4 where the farm is just waiting.
        for (i in 0..4) {
            assertTickStarted(i, i + 1)
            assertNextLine(noMoistureProblems)
            assertNextLine(farmStarts)
            assertNextLine(activeSowing)
            assertNextLine(farmFinishes)
        }
        assertTick5Drought()
        assertTicks6to9()
        assertTick10CloudCreation()
        assertTicks11to17()
        assertTick18Sowing()
        assertTicks19to29()
        assertEndAndStatistics()
    }

    private suspend fun assertInitialization() {
        assertNextLine(
            "[INFO] Initialization Info: map_test.json successfully parsed and validated."
        )
        assertNextLine(
            "[INFO] Initialization Info: farm_test.json successfully parsed and validated."
        )
        assertNextLine(
            "[INFO] Initialization Info: scenario_test.json successfully parsed and validated."
        )
        assertNextLine("[INFO] Simulation Info: Simulation started at tick 1 within the year.")
    }

    private suspend fun assertTickStarted(tick: Int, yearTick: Int) {
        assertNextLine("[INFO] Simulation Info: Tick $tick started at tick $yearTick within the year.")
    }

    private suspend fun assertTick5Drought() {
        assertTickStarted(5, 6)
        assertNextLine(noMoistureProblems)
        assertNextLine(farmStarts)
        assertNextLine(activeSowing)
        assertNextLine(farmFinishes)
        assertNextLine("[IMPORTANT] Incident: Incident 1 of type DROUGHT happened and affected tiles 1.")
    }

    private suspend fun assertTicks6to9() {
        for (i in 6..9) {
            assertTickStarted(i, i + 1)
            assertNextLine(noMoistureProblems)
            assertNextLine(farmStarts)
            assertNextLine(activeSowing)
            assertNextLine(farmFinishes)
        }
    }

    private suspend fun assertTick10CloudCreation() {
        assertTickStarted(10, 11)
        assertNextLine(noMoistureProblems)
        assertNextLine(farmStarts)
        assertNextLine(activeSowing)
        assertNextLine(farmFinishes)
        assertNextLine("[IMPORTANT] Incident: Incident 2 of type CLOUD_CREATION happened and affected tiles 1.")
    }

    private suspend fun assertCloudAndFarmActions(sunlight: Int, sowing: String) {
        assertNextLine(noMoistureProblems)
        assertNextLine("[DEBUG] Cloud Position: Cloud 0 is on tile 1, where the amount of sunlight is $sunlight.")
        assertNextLine(farmStarts)
        assertNextLine(sowing)
        assertNextLine(farmFinishes)
    }

    private suspend fun assertTicks11to17() {
        // Ticks 11-13
        for (i in 11..13) {
            assertTickStarted(i, i + 1)
            assertCloudAndFarmActions(118, activeSowing)
        }
        // Ticks 14-15
        for (i in 14..15) {
            assertTickStarted(i, i + 1)
            assertCloudAndFarmActions(104, activeSowing)
        }
        // Ticks 16-17
        for (i in 16..17) {
            assertTickStarted(i, i + 1)
            assertCloudAndFarmActions(76, activeSowing)
        }
    }

    private suspend fun assertTick18Sowing() {
        assertTickStarted(18, 19)
        assertNextLine(noMoistureProblems)
        assertNextLine("[DEBUG] Cloud Position: Cloud 0 is on tile 1, where the amount of sunlight is 62.")
        assertNextLine(farmStarts)
        assertNextLine(activeSowing)
        assertNextLine("[IMPORTANT] Farm Action: Machine 4 performs SOWING on tile 1 for 4 days.")
        assertNextLine("[IMPORTANT] Farm Sowing: Machine 4 has sowed WHEAT according to sowing plan 1.")
        assertNextLine("[IMPORTANT] Farm Machine: Machine 4 is finished and returns to the shed at 12.")
        assertNextLine(farmFinishes)
        assertNextLine("[DEBUG] Harvest Estimate: Required actions on tile 1 were not performed: IRRIGATING.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 1 changed to 0 g of WHEAT.")
    }

    private suspend fun assertTicks19to29() {
        assertTickStarted(19, 20)
        assertCloudAndFarmActions(62, noActiveSowing)
        assertTickStarted(20, 21)
        assertCloudAndFarmActions(48, noActiveSowing)
        assertTickStarted(21, 22)
        assertCloudAndFarmActions(48, noActiveSowing)
        assertTickStarted(22, 23)
        assertCloudAndFarmActions(34, noActiveSowing)
        assertTickStarted(23, 24)
        assertCloudAndFarmActions(34, noActiveSowing)
        assertTickStarted(24, 1)
        assertCloudAndFarmActions(48, noActiveSowing)
        assertTickStarted(25, 2)
        assertCloudAndFarmActions(48, noActiveSowing)
        assertTickStarted(26, 3)
        assertCloudAndFarmActions(62, noActiveSowing)
        assertTickStarted(27, 4)
        assertCloudAndFarmActions(62, noActiveSowing)
        assertTickStarted(28, 5)
        assertCloudAndFarmActions(76, noActiveSowing)
        assertTickStarted(29, 6)
        assertCloudAndFarmActions(76, noActiveSowing)
    }

    private suspend fun assertEndAndStatistics() {
        assertNextLine("[IMPORTANT] Simulation Info: Simulation ended at tick 30.")
        assertNextLine("[IMPORTANT] Simulation Info: Simulation statistics are calculated.")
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
            "[IMPORTANT] Simulation Statistics: " +
                "Total harvest estimate still in fields and plantations: 0 g."
        )
    }
}
