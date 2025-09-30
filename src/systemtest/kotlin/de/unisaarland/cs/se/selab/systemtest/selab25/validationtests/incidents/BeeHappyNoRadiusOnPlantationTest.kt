package de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents

import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension
/**
 * System test for checking if CE makes drought invalid in the same tick if it is executed first
 */
class BeeHappyNoRadiusOnPlantationTest : ExampleSystemTestExtension() {
    override val name = "Bee Happy radius 0 on Plantation"
    override val description = "Checks if BEE HAPPY on plantation with radius 0 "

    override val map = "incident/bee_smallmapmeadow.json"
    override val farms = "incident/farm_smallmap.json"
    override val scenario = "incident/scenario7_beehappy.json"

    override val logLevel = "DEBUG"
    override val maxTicks = 18
    override val startYearTick = 19

    override suspend fun run() {
        assertNextLine(
            "[INFO] Initialization Info: bee_smallmapmeadow.json successfully parsed and validated."
        )
        assertNextLine(
            "[INFO] Initialization Info: farm_smallmap.json successfully parsed and validated."
        )
        assertNextLine(
            "[INFO] Initialization Info: cenario7_beehappy.json successfully parsed and validated."
        )
        skipLines()
    }
}
