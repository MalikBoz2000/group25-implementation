package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.farms.valid

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class FarmsMapMedium : ExampleSystemTestExtension() {
    override val name = "FarmsMapMedium"
    override val description = "Tests valid farms: fMapMedium"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "sysFarm/fMapMedium.json"
    override val scenario = "example/scenario.json"
    override val map = "testConfig/map_medium.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 0
    override val startYearTick = 1

    override suspend fun run() {
        skipLines(1)
        assertNextLine(
            "[INFO] Initialization Info: fMapMedium.json successfully parsed and validated."
        )
        skipLines()
    }
}
