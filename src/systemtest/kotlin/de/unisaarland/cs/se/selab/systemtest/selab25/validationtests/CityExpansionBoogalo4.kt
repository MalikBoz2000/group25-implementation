package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests

import de.unisaarland.cs.se.selab.systemtest.selab25.SystemTestRegistration.assertEventually
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * System test for simple cloud movement eastwards
 */
class CityExpansionBoogalo4 : ExampleSystemTestExtension() {
    override val name = "City Expansion Boogalo 4"
    override val description = "Checks if the city expansion dissipates the clouds directly"

    override val map = "incident/map_boogalo_1.json"
    override val farms = "incident/farms_boogalo_1.json"
    override val scenario = "incident/scenario_boogalo_1.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 3
    override val startYearTick = 1

    override suspend fun run() {
        assertEventually(
            "[IMPORTANT] Incident: Incident 1 of type CITY_EXPANSION happened and affected tiles 1.",
            "[INFO] Simulation Info: Tick 2 started at tick 3 within the year.",
            "[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.",
            "[INFO] Cloud Dissipation: Cloud 1 got stuck on tile 1.",
            "[INFO] Cloud Dissipation: Cloud 1 dissipates on tile 1."
        )
    }
}
