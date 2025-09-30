package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents

import de.unisaarland.cs.se.selab.systemtest.selab25.SystemTestRegistration.assertEventually
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * This test is designed to find the "KnowYourLimits" mutant for the BEE_HAPPY incident.
 * It creates a situation with two plantations: one within the 2-tile range of a meadow,
 * and one just outside the range.
 *
 * - A correct implementation will only apply the harvest bonus to the plantation within the limit.
 * - The mutant will likely apply the bonus to both, failing the assertion for the distant tile.
 */
class CloudCreation9 : ExampleSystemTestExtension() {
    override val name = "CloudCreation9"
    override val description = "cloud creation on 9 tiles "

    // Note: Ensure your config files are named this way.
    override val farms = "sysFarm/plantationfarm8tiles.json"
    override val scenario = "incident/scenario_9clouds.json"
    override val map = "sysMap/plantationswith8tiles.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 4
    override val startYearTick = 5 // Start in March

    override suspend fun run() {
        assertEventually(
            "[INFO] Initialization Info: plantationswith8tiles.json successfully parsed and validated."
        )
        assertEventually(
            "[IMPORTANT] Incident: Incident 0 of type CLOUD_CREATION happened and affected tiles 0,1,2,3,4,9,10,11,12.",
            "[INFO] Harvest Estimate: Harvest estimate on tile 0 changed to 903449 g of APPLE."
        )
    }
}
