package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class DissipateNowTest : ExampleSystemTestExtension() {
    override val name = "Dissipate Now"
    override val description = "Checks if cloud created on village dissipates"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "testConfig/farm_seq_3.json"
    override val scenario = "testConfig/one_cloud.json"
    override val map = "testConfig/map_seq_3.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 1
    override val startYearTick = 8

    override suspend fun run() {
        assertNextLine(
            "[INFO] Initialization Info: map_seq_3.json successfully parsed and validated."
        )
        assertNextLine(
            "[INFO] Initialization Info: farm_seq_3.json successfully parsed and validated."
        )
        assertNextLine(
            "[IMPORTANT] Initialization Info: one_cloud.json is invalid."
        )
    }
}
