package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.invalid

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class Tiles17CheckingWrongCases : ExampleSystemTestExtension() {
    override val name = "17TilesCheckingWrongCases"
    override val description = "Tests an invalid map: 17tiles_checking_wrong_cases"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "example/farms.json"
    override val scenario = "example/scenario.json"
    override val map = "mapValidation/17tiles_checking_wrong_cases.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 0
    override val startYearTick = 1

    override suspend fun run() {
        assertNextLine(
            "[IMPORTANT] Initialization Info: 17tiles_checking_wrong_cases.json is invalid."
        )
    }
}
