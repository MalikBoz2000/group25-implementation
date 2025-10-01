package de.unisaarland.cs.se.selab.systemtest.selab25.simulationtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * This test is designed to catch the `MatlabArrays` mutant.
 * The strategy is to pre-place a cloud over a specific tile (ID 5)
 * and verify that rain occurs on that tile, not the adjacent one (ID 6).
 * This test is structured to assert each tick explicitly for clarity and robustness.
 */
class CatchMatlabMutant : ExampleSystemTestExtension() {
    override val name = "CatchMatlabMutant"
    override val description =
        "A cloud is placed over tile 5 at the start of the simulation. " +
            "We then check for rain on tile 5 in an early tick."

    override val logLevel = "DEBUG"
    override val maxTicks = 3
    override val startYearTick = 1

    // Paths to the configuration files.
    override val farms = "testConfig/farm_lab.json"
    override val scenario = "testConfig/scenario_lab.json"
    override val map = "testConfig/map_lab.json"

    // Reusable strings for common log messages
    private val farmStartsActions = "[IMPORTANT] Farm: Farm 10 starts its actions."
    private val farmFinishesActions = "[IMPORTANT] Farm: Farm 10 finished its actions."
    private val activeSowing = "[DEBUG] Farm: Farm 10" +
        " has the following active sowing plans it intends to pursue in this tick: 1."
    private val noMoistureProblems = "[INFO] Soil Moisture:" +
        " The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles."

    override suspend fun run() {
        assertInitialization()
        assertTick0()
        assertTick1()
        assertTick2()
        assertEndAndStatistics()
    }

    private suspend fun assertInitialization() {
        skipLines(4)
    }

    private suspend fun assertTick0() {
        assertNextLine("[INFO] Simulation Info: Tick 0 started at tick 1 within the year.")
        assertNextLine(noMoistureProblems)
        // THE KEY ASSERTION for the mutant is here. Rain happens on the correct tile.
        assertNextLine("[IMPORTANT] Cloud Rain: Cloud 0 on tile 5 rained down 30 L water.")
        assertNextLine("[DEBUG] Cloud Position: Cloud 0 is on tile 5, where the amount of sunlight is 48.")
        assertNextLine(farmStartsActions)
        assertNextLine(activeSowing)
        assertNextLine(farmFinishesActions)
    }

    private suspend fun assertTick1() {
        assertNextLine("[INFO] Simulation Info: Tick 1 started at tick 2 within the year.")
        assertNextLine(noMoistureProblems)
        assertNextLine("[DEBUG] Cloud Position: Cloud 0 is on tile 5, where the amount of sunlight is 48.")
        assertNextLine(farmStartsActions)
        assertNextLine(activeSowing)
        assertNextLine(farmFinishesActions)
    }

    private suspend fun assertTick2() {
        assertNextLine("[INFO] Simulation Info: Tick 2 started at tick 3 within the year.")
        assertNextLine(noMoistureProblems)
        assertNextLine("[DEBUG] Cloud Position: Cloud 0 is on tile 5, where the amount of sunlight is 62.")
        assertNextLine(farmStartsActions)
        assertNextLine(activeSowing)
        assertNextLine(farmFinishesActions)
    }

    private suspend fun assertEndAndStatistics() {
        assertNextLine("[IMPORTANT] Simulation Info: Simulation ended at tick 3.")
        assertNextLine("[IMPORTANT] Simulation Info: Simulation statistics are calculated.")
        assertNextLine("[IMPORTANT] Simulation Statistics: Farm 10 collected 0 g of harvest.")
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
