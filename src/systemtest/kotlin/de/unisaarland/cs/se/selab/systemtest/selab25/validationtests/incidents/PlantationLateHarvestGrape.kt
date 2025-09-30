package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents

import de.unisaarland.cs.se.selab.systemtest.selab25.SystemTestRegistration.assertEventually
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension
/**
 * System test for checking if CE makes drought invalid in the same tick if it is executed first
 */
class PlantationLateHarvestGrape : ExampleSystemTestExtension() {
    override val name = "Plantation Reset Check Tick 18 grape"
    override val description = "checking the late harvest calculations"

    override val map = "incident/plantation_reset_grape.json"
    override val farms = "incident/plantation_reset_farm.json"
    override val scenario = "example/scenario.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 4
    override val startYearTick = 18

    override suspend fun run() {
        assertEventually("[INFO] Harvest Estimate: Harvest estimate on tile 8 changed to 1083000 g of GRAPE.")
    }
}
