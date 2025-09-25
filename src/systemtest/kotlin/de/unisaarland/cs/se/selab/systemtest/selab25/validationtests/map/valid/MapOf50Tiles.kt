package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.valid

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class MapOf50Tiles : ExampleSystemTestExtension() {
    override val name = "ValidMapOf50Tiles"
    override val description = "Tests a valid map: map_of_50_tiles"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "example/farms.json"
    override val scenario = "example/scenario.json"
    override val map = "example/mapParserTests/map_of_50_tiles.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 0
    override val startYearTick = 1

    override suspend fun run() {
        assertNextLine(
            "[INFO] Initialization Info: map_of_50_tiles.json successfully parsed and validated."
        )
        skipLines()
    }
}
