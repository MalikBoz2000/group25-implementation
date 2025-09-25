package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.farms.invalid

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class FarmsMapOf17TilesAllRoad : ExampleSystemTestExtension() {
    override val name = "FarmsMapOf17TilesAllRoad"
    override val description = "Tests valid farms: fMapOf17TilesAllRoad"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "sysFarm/fMapOf17TilesAllRoad.json"
    override val scenario = "example/scenario.json"
    override val map = "example/mapParserTests/mapOf_17_Tiles_all_ROAD.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 0
    override val startYearTick = 1

    override suspend fun run() {
        skipLines(1)
        assertNextLine(
            "[IMPORTANT] Initialization Info: fMapOf17TilesAllRoad.json is invalid."
        )
    }
}
