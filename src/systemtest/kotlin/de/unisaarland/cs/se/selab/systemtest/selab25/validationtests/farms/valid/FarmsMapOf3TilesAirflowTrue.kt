package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.farms.valid

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class FarmsMapOf3TilesAirflowTrue : ExampleSystemTestExtension() {
    override val name = "FarmsMapOf3TilesAirflowTrue"
    override val description = "Tests valid farms: fMapOf3TilesAirflowTrue"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "sysFarm/fMapOf3TilesAirflowTrue.json"
    override val scenario = "example/scenario.json"
    override val map = "example/mapParserTests/map_Of_3Tiles_airflow_true.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 0
    override val startYearTick = 1

    override suspend fun run() {
        skipLines(1)
        assertNextLine(
            "[INFO] Initialization Info: fMapOf3TilesAirflowTrue.json successfully parsed and validated."
        )
        skipLines()
    }
}
