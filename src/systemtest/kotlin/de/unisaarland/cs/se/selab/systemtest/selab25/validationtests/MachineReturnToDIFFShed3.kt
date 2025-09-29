package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests

import de.unisaarland.cs.se.selab.systemtest.selab25.SystemTestRegistration.assertEventually
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class MachineReturnToDIFFShed3 : ExampleSystemTestExtension() {
    override val name = "MachineReturnToDIFFShed 3"
    override val description =
        "machine has harvest and a village blocking it to go to its home location , it goes to other shed which " +
            "belongs to the same farm :Farm Machine: Machine 1 unloads 308835 g of WHEAT harvest in the shed."

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "mapValidation/HarvestingblockedByVillage2.json"
    override val scenario = "example/scenario.json"
    override val map = "mapValidation/mapforShedBlockingdueVillage2.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 24
    override val startYearTick = 20

    override suspend fun run() {
        assertEventually("[IMPORTANT] Farm Machine: Machine 1 unloads 274518 g of WHEAT harvest in the shed.")
    }
}
