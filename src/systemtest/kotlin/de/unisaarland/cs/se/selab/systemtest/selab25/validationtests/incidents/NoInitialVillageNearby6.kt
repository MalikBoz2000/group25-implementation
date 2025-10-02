package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents

import de.unisaarland.cs.se.selab.systemtest.selab25.SystemTestRegistration.assertEventually
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class NoInitialVillageNearby6 : ExampleSystemTestExtension() {
    override val name = "No initial village nearby 6"
    override val description =
        "Checks if there city expansion occurs with new spec in a tile where initially had no village neighbors"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "sysFarm/fNoInitialVillageNearbyFixed.json"
    override val scenario = "sysScenario/sNoInitialVillageNearby.json"
    override val map = "sysMap/noInitialVillageNearbyFixed.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 5
    override val startYearTick = 1

    override suspend fun run() {
        assertEventually("[INFO] Initialization Info: sNoInitialVillageNearby.json successfully parsed and validated.")
        assertEventually("[IMPORTANT] Incident: Incident 1 of type CITY_EXPANSION happened and affected tiles 1.")
        assertEventually("[IMPORTANT] Incident: Incident 2 of type CITY_EXPANSION happened and affected tiles 2.")
        assertEventually("[IMPORTANT] Incident: Incident 3 of type CITY_EXPANSION happened and affected tiles 3.")
    }
}
