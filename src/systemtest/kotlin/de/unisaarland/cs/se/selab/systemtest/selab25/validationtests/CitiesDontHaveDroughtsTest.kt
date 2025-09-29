package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension
/**
 * System test for checking if CE makes drought invalid in the same tick if it is executed first
 */
class CitiesDontHaveDroughtsTest : ExampleSystemTestExtension() {
    override val name = "City Expansion makes Drought Invalid"
    override val description = "Checks  if City Expansion makes Drought Invalid in the same tick if executed first"

    override val map = "testConfig/small_map_scenario.json"
    override val farms = "farm_json/farm_small_map_scenario.json"
    override val scenario = "scenariosJSONS/ccInvalidatesDrought.json"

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
            "[IMPORTANT] Initialization Info: ccInvalidatesDrought.json is invalid."
        )
    }
}
