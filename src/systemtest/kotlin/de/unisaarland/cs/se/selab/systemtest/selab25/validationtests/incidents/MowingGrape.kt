package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents

import de.unisaarland.cs.se.selab.systemtest.selab25.SystemTestRegistration.assertEventually
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension
/**
 * System test for checking if CE makes drought invalid in the same tick if it is executed first
 */
class MowingGrape : ExampleSystemTestExtension() {
    override val name = "Mowing grape"
    override val description = "mowing should not reset for this tick"

    override val map = "harvest/mowing_map2.json"
    override val farms = "harvest/farm_grape.json"
    override val scenario = "harvest/mowing_sce2.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 10
    override val startYearTick = 6

    override suspend fun run() {
        assertEventually("[IMPORTANT] Incident: Incident 1 of type ANIMAL_ATTACK happened and affected tiles 1,2.")
        assertEventually("[DEBUG] Harvest Estimate: Required actions on tile 1 were not performed: MOWING.")
    }
}
