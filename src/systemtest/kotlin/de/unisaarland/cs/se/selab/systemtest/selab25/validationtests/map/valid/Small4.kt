package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.valid

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class Small4 : ExampleSystemTestExtension() {
    override val name = "Small4"
    override val description = "Tests a valid map: small4"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "example/farms.json"
    override val scenario = "example/scenario.json"
    override val map = "sysMap/small4.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 0
    override val startYearTick = 1

    override suspend fun run() {
        assertNextLine(
            "[INFO] Initialization Info: small4.json successfully parsed and validated."
        )
        skipLines()
    }
}
