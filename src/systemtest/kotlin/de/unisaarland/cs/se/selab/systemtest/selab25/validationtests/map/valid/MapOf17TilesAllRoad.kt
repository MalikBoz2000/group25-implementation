package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.valid

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class MapOf17TilesAllRoad : ExampleSystemTestExtension() {
    override val name = "MapOf17TilesAllRoad"
    override val description = "Tests a valid map: mapOf_17_Tiles_all_ROAD"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "example/farms.json"
    override val scenario = "example/scenario.json"
    override val map = "example/mapParserTests/mapOf_17_Tiles_all_ROAD.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 0
    override val startYearTick = 1

    override suspend fun run() {
        assertNextLine(
            "[INFO] Initialization Info: mapOf_17_Tiles_all_ROAD.json successfully parsed and validated."
        )
        skipLines()
    }
}
