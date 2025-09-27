package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Check city expansion
 */
class TwoCities : ExampleSystemTestExtension() {

    override val name = "CE then CE"
    override val description = "CityExpansion neighbouring CityExpansion"

    // Paths are relative from the src/systemtest/resources directory.
    override val farms = "sysFarm/fTwoCities.json"
    override val scenario = "sysScenario/sTwoCities.json"
    override val map = "sysMap/twoCities.json"

    override val logLevel = "INFO"
    override val maxTicks = 1
    override val startYearTick = 1

    override suspend fun run() {
        assertNextLine("[INFO] Initialization Info: twoCities.json successfully parsed and validated.")
        assertNextLine("[INFO] Initialization Info: fTwoCities.json successfully parsed and validated.")
        assertNextLine("[IMPORTANT] Initialization Info: sTwoCities.json is invalid.")
    }
}
