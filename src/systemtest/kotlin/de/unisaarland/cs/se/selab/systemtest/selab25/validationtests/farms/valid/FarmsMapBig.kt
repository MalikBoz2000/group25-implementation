package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.farms.valid

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class FarmsMapBig : ExampleSystemTestExtension() {
    override val name = "FarmsMapBig 1"
    override val description = "Tests valid farms: fMapBig"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "sysFarm/fMapBig.json"
    override val scenario = "example/scenario.json"
    override val map = "testConfig/map_big.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 0
    override val startYearTick = 1

    override suspend fun run() {
        skipLines(1)
        assertNextLine(
            "[INFO] Initialization Info: fMapBig.json successfully parsed and validated."
        )
        skipLines()
    }
}
