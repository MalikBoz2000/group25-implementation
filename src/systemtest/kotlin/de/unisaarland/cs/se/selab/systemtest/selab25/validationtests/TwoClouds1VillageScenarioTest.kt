package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test for simple cloud movement eastwards
 */
class TwoClouds1VillageScenarioTest : ExampleSystemTestExtension() {
    override val name = "Two Clouds1 Village Scenario Test"
    override val description = "Checks if test pass when 2 clouds have only same village in a radius. "

    override val map = "testConfig/small_map_scenario.json"
    override val farms = "farm_json/farm_small_map_scenario.json"
    override val scenario = "scenariosJSONS/TwoClouds1Village.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 0
    override val startYearTick = 1

    override suspend fun run() {
        assertNextLine(
            "[INFO] Initialization Info: small_map_scenario.json successfully parsed and validated."
        )
        assertNextLine(
            "[INFO] Initialization Info: farm_small_map_scenario.json successfully parsed and validated."
        )
        assertNextLine(
            "[INFO] Initialization Info: TwoClouds1Village.json successfully parsed and validated."
        )
        skipLines()
    }
}
