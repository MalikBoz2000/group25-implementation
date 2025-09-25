package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.farms.invalid

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class FarmsMapOf50Tiles : ExampleSystemTestExtension() {
    override val name = "FarmsMapOf50Tiles"
    override val description = "Tests valid farms: fMapOf50Tiles"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "sysFarm/fMapOf50Tiles.json"
    override val scenario = "example/scenario.json"
    override val map = "example/mapParserTests/map_of_50_tiles.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 0
    override val startYearTick = 1

    override suspend fun run() {
        skipLines(1)
        assertNextLine(
            "[IMPORTANT] Initialization Info: fMapOf50Tiles.json is invalid."
        )
    }
}
