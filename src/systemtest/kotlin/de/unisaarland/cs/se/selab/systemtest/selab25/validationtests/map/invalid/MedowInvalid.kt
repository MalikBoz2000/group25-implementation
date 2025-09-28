package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.invalid

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class MedowInvalid : ExampleSystemTestExtension() {
    override val name = "Meadown on octa"
    override val description = "invalid meadow"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "example/farms.json"
    override val scenario = "example/scenario.json"
    override val map = "mapValidation/meadow_invalid.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 0
    override val startYearTick = 1

    override suspend fun run() {
        assertNextLine(
            "[IMPORTANT] Initialization Info: meadow_invalid.json is invalid."
        )
    }
}
