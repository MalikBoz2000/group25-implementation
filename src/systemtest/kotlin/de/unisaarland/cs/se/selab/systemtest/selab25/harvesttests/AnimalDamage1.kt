package de.unisaarland.cs.se.selab.systemtest.selab25.harvesttests
import de.unisaarland.cs.se.selab.systemtest.api.SystemTestAssertionError
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class AnimalDamage1 : ExampleSystemTestExtension() {
    override val name = "Animal damage on Apple and Grape"
    override val description = "reset the Mowing need for Apple and Grape, missed Mowing logged"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "harvest/animal0_farm.json"
    override val scenario = "harvest/animal0_scenario.json"
    override val map = "harvest/animal0_map.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 3
    override val startYearTick = 11

    override suspend fun run() {
        val incidentStart = "[IMPORTANT] Incident"
        skipUntilString(incidentStart)
        assertCurrentLine("[IMPORTANT] Incident: Incident 0 of type ANIMAL_ATTACK happened and affected tiles 1,2.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 1 changed to 1003833 g of APPLE.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 2 changed to 600000 g of GRAPE.")

        skipUntilString(incidentStart)
        assertCurrentLine("[IMPORTANT] Incident: Incident 1 of type ANIMAL_ATTACK happened and affected tiles 1,2.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 1 changed to 592751 g of APPLE.")
        assertNextLine("[INFO] Harvest Estimate: Harvest estimate on tile 2 changed to 300000 g of GRAPE.")
//
        skipUntilString("[INFO] Harvest Estimate")
        assertCurrentLine("[INFO] Harvest Estimate: Harvest estimate on tile 1 changed to 388902 g of APPLE.")
        assertNextLine("[DEBUG] Harvest Estimate: Required actions on tile 2 were not performed: MOWING.")
//        assertNextLine("[IMPORTANT] Simulation Info: Simulation ended at tick 3.")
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
