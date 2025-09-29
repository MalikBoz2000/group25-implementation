package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test for simple cloud movement eastwards
 */
class TwoClouds1WouldbeVillage : ExampleSystemTestExtension() {
    override val name = "Two Clouds1 would be Village"
    override val description = "Checks if 2 CC pass if have the same village from prior CE in a radius."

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
