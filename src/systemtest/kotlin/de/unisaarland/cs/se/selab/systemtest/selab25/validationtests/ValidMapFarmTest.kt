package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class ValidMapFarmTest : ExampleSystemTestExtension() {
    override val name = "Valid Map Farm"
    override val description = "Tests valid map tiles and two farms own tiles "

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "mapValidation/valid_2Farms_ownTiles.json"
    override val scenario = "example/scenario.json"
    override val map = "mapValidation/small_map_edited.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 0
    override val startYearTick = 1

    override suspend fun run() {
        assertNextLine(
            "[INFO] Initialization Info: small_map_edited.json successfully parsed and validated."
        )
        assertNextLine(
            "[INFO] Initialization Info: valid_2Farms_ownTiles.json successfully parsed and validated."
        )
        assertNextLine(
            "[INFO] Initialization Info: scenario.json successfully parsed and validated."
        )
        skipLines()
    }
}
