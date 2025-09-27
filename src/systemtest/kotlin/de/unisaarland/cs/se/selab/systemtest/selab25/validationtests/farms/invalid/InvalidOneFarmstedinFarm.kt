package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.farms.invalid

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class InvalidOneFarmstedinFarm : ExampleSystemTestExtension() {
    override val name = "InvalidOneFarmstedinFarm"
    override val description = "InvalidOneFarmstedinFarm"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "sysFarm/farmhasFarmstead.json"
    override val scenario = "example/scenario.json"
    override val map = "sysMap/oneFarmstead.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 0
    override val startYearTick = 1

    override suspend fun run() {
        skipLines(1)
        assertNextLine(
            "[IMPORTANT] Initialization Info: farmhasFarmstead.json is invalid."
        )
    }
}
