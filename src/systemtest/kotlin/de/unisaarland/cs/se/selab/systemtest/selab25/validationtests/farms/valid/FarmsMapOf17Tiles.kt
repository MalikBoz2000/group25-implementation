package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.farms.valid

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class FarmsMapOf17Tiles : ExampleSystemTestExtension() {
    override val name = "FarmsMapOf17Tiles"
    override val description = "Tests valid farms: fMapOf17Tiles"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "sysFarm/fMapOf17Tiles.json"
    override val scenario = "example/scenario.json"
    override val map = "example/mapParserTests/mapOf_17_Tiles.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 0
    override val startYearTick = 1

    override suspend fun run() {
        skipLines(1)
        assertNextLine(
            "[INFO] Initialization Info: fMapOf17Tiles.json successfully parsed and validated."
        )
        skipLines()
    }
}
