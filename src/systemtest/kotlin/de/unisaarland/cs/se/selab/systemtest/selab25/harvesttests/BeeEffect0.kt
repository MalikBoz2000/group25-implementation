package de.unisaarland.cs.se.selab.systemtest.selab25.harvesttests
import de.unisaarland.cs.se.selab.systemtest.api.SystemTestAssertionError
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class BeeEffect0 : ExampleSystemTestExtension() {
    override val name = "Bee Happy for Almond and Cherry"
    override val description = "only pollinate at your period"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "harvest/animal0_farm.json"
    override val scenario = "harvest/bee0_scenario.json"
    override val map = "harvest/bee0_map.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 4
    override val startYearTick = 5

    override suspend fun run() {
        val incidentStart = "[IMPORTANT] Incident"
        skipUntilString(incidentStart)
        assertCurrentLine("[IMPORTANT] Incident: Incident 0 of type BEE_HAPPY happened and affected tiles 1.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 1 changed to 880000 g of ALMOND.")
//
        skipUntilString(incidentStart)
        assertCurrentLine("[IMPORTANT] Incident: Incident 1 of type BEE_HAPPY happened and affected tiles 2.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 2 changed to 1320000 g of CHERRY.")

        assertNextLine("[IMPORTANT] Simulation Info: Simulation ended at tick 4.")
        skipLines()
    }

    private suspend fun skipUntilString(startString: String): String {
        val line: String = getNextLine()
            ?: throw SystemTestAssertionError("End of log reached when there should be more.")
        return if (line.startsWith(startString)) {
            line
        } else {
            skipUntilString(startString)
        }
    }
}
