package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test for simple cloud movement eastwards
 */
class TwoClouds1WouldbeVillage : ExampleSystemTestExtension() {
    override val name = "Cloud creation Invalid"
    override val description = "Checks  "

    override val map = "testConfig/small_map_scenario.json"
    override val farms = "farm_json/farm_small_map_scenario.json"
    override val scenario = "scenariosJSONS/2Clouds1WouldbeVillage.json"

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
            "[INFO] Initialization Info: 2Clouds1WouldbeVillage.json successfully parsed and validated."
        )
        skipLines()
    }
}
