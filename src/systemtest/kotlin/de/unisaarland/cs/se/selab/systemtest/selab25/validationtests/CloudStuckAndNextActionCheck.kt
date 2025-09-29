package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class CloudStuckAndNextActionCheck : ExampleSystemTestExtension() {
    override val name = "CheckCloudStuckAndNextActionCheck"
    override val description = "test to check if farm actions happen after a cloud stuck"

    override val farms = "testConfig/farm_seq_3.json"
    override val scenario = "testConfig/scenario3_1cloud_stuck.json"
    override val map = "testConfig/map_seq_3.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 1
    override val startYearTick = 8

    override suspend fun run() {
        skipLines(16)
        assertNextLine("[INFO] Cloud Dissipation: Cloud 3 got stuck on tile 16.")
        assertNextLine("[IMPORTANT] Farm: Farm 2 starts its actions.")
        assertNextLine(
            "[DEBUG] Farm: Farm 2 has the following active sowing plans it intends to pursue in this tick: ."
        )
        skipLines()
    }
}
