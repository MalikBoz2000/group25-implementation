package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests

import de.unisaarland.cs.se.selab.systemtest.selab25.SystemTestRegistration.assertEventually
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class MachineReturnToDIFFShed : ExampleSystemTestExtension() {
    override val name = "MachineReturnToDIFFShed"
    override val description =
        "machine has harvest and a village blocking it to go to its home location , it goes to other shed which " +
            "belongs to the same farm  "

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "mapValidation/HarvestingblockedByVillage.json"
    override val scenario = "example/scenario.json"
    override val map = "mapValidation/mapforShedBlockingdueVillage.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 24
    override val startYearTick = 20

    override suspend fun run() {
        assertEventually(
            "[IMPORTANT] Farm Harvest: Machine 1 has collected 308835 g of WHEAT harvest."
        )
        assertEventually("[IMPORTANT] Farm Machine: Machine 1 unloads 308835 g of WHEAT harvest in the shed.")
        assertEventually("[IMPORTANT] Farm Machine: Machine 1 is finished and returns to the shed at 15.")
    }
}
