package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test for negative id negative capacity , negative farm id
 */
class NegativeIdTest : ExampleSystemTestExtension() {
    override val name = "NegativeIdTest"
    override val description = "Tests tile with negative id negative capacity , negative farm id "

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "example/farms.json"
    override val scenario = "example/scenario.json"
    override val map = "mapValidation/17tiles_checking_wrong_cases.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 0
    override val startYearTick = 1

    override suspend fun run() {
        assertNextLine("[IMPORTANT] Initialization Info: 17tiles_checking_wrong_cases.json is invalid.")
    }
}
