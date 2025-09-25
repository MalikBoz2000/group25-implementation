package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.valid

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class MapBig : ExampleSystemTestExtension() {
    override val name = "MapBig"
    override val description = "Tests a valid map: map_big"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "example/farms.json"
    override val scenario = "example/scenario.json"
    override val map = "testConfig/map_big.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 0
    override val startYearTick = 1

    override suspend fun run() {
        assertNextLine(
            "[INFO] Initialization Info: map_big.json successfully parsed and validated."
        )
        skipLines()
    }
}
