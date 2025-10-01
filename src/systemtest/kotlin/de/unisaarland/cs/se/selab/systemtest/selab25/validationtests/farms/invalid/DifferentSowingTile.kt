package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.farms.invalid

import de.unisaarland.cs.se.selab.systemtest.selab25.SystemTestRegistration.assertEventually
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension
/**
 * Farm Tries to sow on another Farm's Tiles
 */
class DifferentSowingTile : ExampleSystemTestExtension() {
    override val name = "Different Sowing Tile"
    override val description = "Tries to sow on another Farm's Tiles"

    override val map = "testConfig/small_map_oats.json"
    override val farms = "farm_json/farm_small_map_sowingPlan.json"
    override val scenario = "incident/scenario_small_map_oats.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 0
    override val startYearTick = 1

    override suspend fun run() {
        // Initialization
        assertEventually(
            "[INFO] Initialization Info: small_map_oats.json successfully parsed and validated."
        )
        assertEventually(
            "[IMPORTANT] Initialization Info: farm_small_map_sowingPlan.json is invalid."
        )
    }
}
