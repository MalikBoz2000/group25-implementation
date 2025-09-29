package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.farms.valid

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class DiffFarmSameSowID : ExampleSystemTestExtension() {
    override val name = "DiffFarmSameSowID"
    override val description = "Tests valid farms: Two farms have same sowing ID"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "sysFarm/fsmall2.json"
    override val scenario = "example/scenario.json"
    override val map = "sysMap/small2with2Farms.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 0
    override val startYearTick = 1

    override suspend fun run() {
        assertNextLine(
            "[INFO] Initialization Info: small2with2Farms.json successfully parsed and validated."
        )
        assertNextLine(
            "[INFO] Initialization Info: fsmall2.json successfully parsed and validated."
        )
    }
}
