package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.invalid

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class VillageAdjoinForest : ExampleSystemTestExtension() {
    override val name = "VillageAdjoinForest"
    override val description = "Tests an invalid map: VILLAGE_adjoin_FOREST"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "example/farms.json"
    override val scenario = "example/scenario.json"
    override val map = "example/mapParserTests/VILLAGE_adjoin_FOREST.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 0
    override val startYearTick = 1

    override suspend fun run() {
        assertNextLine(
            "[IMPORTANT] Initialization Info: VILLAGE_adjoin_FOREST.json is invalid."
        )
    }
}
