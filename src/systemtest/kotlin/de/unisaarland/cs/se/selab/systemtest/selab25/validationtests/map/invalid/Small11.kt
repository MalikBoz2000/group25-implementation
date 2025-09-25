package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.invalid

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class Small11 : ExampleSystemTestExtension() {
    override val name = "Small11"
    override val description = "Tests an invalid map: small11"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "example/farms.json"
    override val scenario = "example/scenario.json"
    override val map = "sysMap/small11.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 0
    override val startYearTick = 1

    override suspend fun run() {
        assertNextLine(
            "[IMPORTANT] Initialization Info: small11.json is invalid."
        )
    }
}
