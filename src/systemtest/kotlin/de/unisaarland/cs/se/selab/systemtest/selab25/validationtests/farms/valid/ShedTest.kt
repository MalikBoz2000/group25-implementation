package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.farms.valid

import de.unisaarland.cs.se.selab.systemtest.selab25.SystemTestRegistration.assertEventually
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test for simple cloud movement eastwards
 */
class ShedTest : ExampleSystemTestExtension() {
    override val name = "Shed Test"
    override val description = "Does a farm need a shed?"

    override val map = "testConfig/small_map_shed.json"
    override val farms = "farm_json/farm_small_map_oats.json"
    override val scenario = "incident/scenario_small_map_oats.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 0
    override val startYearTick = 1

    override suspend fun run() {
        // Initialization
        assertEventually(
            "[INFO] Initialization Info: small_map_shed.json successfully parsed and validated."
        )
        assertEventually(
            "[INFO] Initialization Info: farm_small_map_oats.json successfully parsed and validated."
        )
        assertEventually(
            "[INFO] Initialization Info: scenario_small_map_oats.json successfully parsed and validated."
        )
    }
}
