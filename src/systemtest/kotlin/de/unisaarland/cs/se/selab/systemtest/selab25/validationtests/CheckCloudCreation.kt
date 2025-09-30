package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class CheckCloudCreation : ExampleSystemTestExtension() {
    override val name = "CheckCloudCreation"
    override val description = "Tests if the new merged cloud does its rain and movement after"

    override val farms = "testConfig/farm_seq_3_version.json"
    override val scenario = "incident/checkcloudcreation.json"
    override val map = "testConfig/map_seq_3_version.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 1
    override val startYearTick = 8

    override suspend fun run() {
        skipLines()
    }
}
