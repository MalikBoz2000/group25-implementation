package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.invalid

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension

/**
 * Example system test
 */
class MutantsCheck : ExampleSystemTestExtension() {
    override val name = "mutants check"
    override val description = "Tests an invalid tile does not belong to any farm"

    // Paths are relative from the `src/systemtest/resources` directory.
    override val farms = "sysFarm/mutantsCheck_farm.json"
    override val scenario = "example/scenario.json"
    override val map = "sysMap/mutantsCheck_map.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 0
    override val startYearTick = 1

    override suspend fun run() {
        assertNextLine(
            "[INFO] Initialization Info: mutantsCheck_map.json successfully parsed and validated."
        )
        assertNextLine(
            "[IMPORTANT] Initialization Info: mutantsCheck_farm.json is invalid."
        )
    }
}
