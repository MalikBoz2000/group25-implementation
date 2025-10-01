package de.unisaarland.cs.se.selab.systemtest.selab25.harvesttests
import de.unisaarland.cs.se.selab.systemtest.api.SystemTestAssertionError
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class DroughtEffect0 : ExampleSystemTestExtension() {
    override val name = "After Drought 0 "
    override val description = "no reset and moisture reduction after Drought happens"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "example/farms.json"
    override val scenario = "harvest/drought0_scenario.json"
    override val map = "example/map.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 2
    override val startYearTick = 20

    override suspend fun run() {
        val incidentStart = "[IMPORTANT] Incident"
        skipUntilString(incidentStart)
        assertCurrentLine("[IMPORTANT] Incident: Incident 0 of type DROUGHT happened and affected tiles 1,2.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 1 changed to 0 g of APPLE.")
        skipLines(1)
        assertNextLine("[INFO] Soil Moisture: The soil moisture is below threshold in 0 FIELD and 0 PLANTATION tiles.")
        skipUntilString(incidentStart)
        assertCurrentLine("[IMPORTANT] Incident: Incident 1 of type DROUGHT happened and affected tiles 1,2.")
        assertNextLine("[IMPORTANT] Simulation Info: Simulation ended at tick 2.")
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
