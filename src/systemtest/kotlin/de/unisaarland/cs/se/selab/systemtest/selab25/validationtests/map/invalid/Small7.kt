package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.invalid

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class Small7 : ExampleSystemTestExtension() {
    override val name = "Small7"
    override val description = "Tests an invalid map: small7"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "example/farms.json"
    override val scenario = "example/scenario.json"
    override val map = "sysMap/small7.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 0
    override val startYearTick = 1

    override suspend fun run() {
        assertNextLine(
            "[IMPORTANT] Initialization Info: small7.json is invalid."
        )
    }
}
