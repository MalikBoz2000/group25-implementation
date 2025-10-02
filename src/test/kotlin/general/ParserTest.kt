package general

import de.unisaarland.cs.se.selab.parser.Parser
import java.nio.file.Paths
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class ParserTest {

    @Test
    fun `valid parser without scenario`() {
        val mapPath = Paths.get("src/systemtest/resources/testConfig/map_potato_trap.json")
        val farmPath = Paths.get("src/systemtest/resources/testConfig/farm_mismatch.json")
        val scenarioPath = Paths.get("src/systemtest/resources/example/scenario.json")

        val parser = Parser()
        val result = parser.parse(listOf(mapPath.toString(), farmPath.toString(), scenarioPath.toString()))

        assertNotNull(result, "Parser should succeed on valid files")
    }

    @Test
    fun `valid parser full input`() {
        val mapPath = Paths.get("src/systemtest/resources/testConfig/map_bad_wolf.json")
        val farmPath = Paths.get("src/systemtest/resources/testConfig/farm_bad_wolf.json")
        val scenarioPath = Paths.get("src/systemtest/resources/testConfig/scenario_bad_wolf.json")

        val parser = Parser()
        val result = parser.parse(listOf(mapPath.toString(), farmPath.toString(), scenarioPath.toString()))

        assertNotNull(result, "Parser should succeed on valid files")
    }

    @Test
    fun `valid parser full input `() {
        val mapPath = Paths.get("src/systemtest/resources/testConfig/map_lab.json")
        val farmPath = Paths.get("src/systemtest/resources/testConfig/farm_lab.json")
        val scenarioPath = Paths.get("src/systemtest/resources/testConfig/scenario_lab.json")

        val parser = Parser()
        val result = parser.parse(listOf(mapPath.toString(), farmPath.toString(), scenarioPath.toString()))

        assertNotNull(result, "Parser should succeed on valid files")
    }

    @Test
    fun `valid parser full input 2 `() {
        val mapPath = Paths.get("src/systemtest/resources/testConfig/map_two.json")
        val farmPath = Paths.get("src/systemtest/resources/testConfig/farm_complex.json")
        val scenarioPath = Paths.get("src/systemtest/resources/example/scenario.json")

        val parser = Parser()
        val result = parser.parse(listOf(mapPath.toString(), farmPath.toString(), scenarioPath.toString()))

        assertNotNull(result, "Parser should succeed on valid files")
    }

    @Test
    fun `valid parser full input 3 `() {
        val mapPath = Paths.get("src/systemtest/resources/testConfig/map_full_POTATO.json")
        val farmPath = Paths.get("src/systemtest/resources/testConfig/farm_full_POTATO.json")
        val scenarioPath = Paths.get("src/systemtest/resources/testConfig/scenario_seq_3.json")

        val parser = Parser()
        val result = parser.parse(listOf(mapPath.toString(), farmPath.toString(), scenarioPath.toString()))

        assertNotNull(result, "Parser should succeed on valid files")
    }

    @Test
    fun `valid parser full input 4 `() {
        val mapPath = Paths.get("src/systemtest/resources/sysMap/twoCities.json")
        val farmPath = Paths.get("src/systemtest/resources/sysFarm/fTwoCities.json")
        val scenarioPath = Paths.get("src/systemtest/resources/testConfig/cloud_creatioScnario.json")

        val parser = Parser()
        val result = parser.parse(listOf(mapPath.toString(), farmPath.toString(), scenarioPath.toString()))

        assertNotNull(result, "Parser should succeed on valid files")
    }

    @Test
    fun `valid parser full input 5 `() {
        val mapPath = Paths.get("src/systemtest/resources/incident/bee_smallmapmeadow.json")
        val farmPath = Paths.get("src/systemtest/resources/incident/farm_smallmap.json")
        val scenarioPath = Paths.get("src/systemtest/resources/incident/scenario4_beehappy.json")

        val parser = Parser()
        val result = parser.parse(listOf(mapPath.toString(), farmPath.toString(), scenarioPath.toString()))

        assertNotNull(result, "Parser should succeed on valid files")
    }

    @Test
    fun `invalid valid parser full input 6 `() {
        val mapPath = Paths.get("src/systemtest/resources/example/farms.json")
        val farmPath = Paths.get("src/systemtest/resources/incident/farm_smallmap.json")
        val scenarioPath = Paths.get("src/systemtest/resources/example/scenario.json")

        val parser = Parser()
        val result = parser.parse(listOf(mapPath.toString(), farmPath.toString(), scenarioPath.toString()))

        assertNull(result, "Parser should not succeed on invalid files")
    }

    @Test
    fun `invalid valid parser full input 7`() {
        val mapPath = Paths.get("src/systemtest/resources/mapValidation/meadow_invalid.json")
        val farmPath = Paths.get("src/systemtest/resources/incident/farm_smallmap.json")
        val scenarioPath = Paths.get("src/systemtest/resources/example/scenario.json")

        val parser = Parser()
        val result = parser.parse(listOf(mapPath.toString(), farmPath.toString(), scenarioPath.toString()))

        assertNull(result, "Parser should not succeed on invalid files")
    }

    @Test
    fun `invalid valid parser full input 8`() {
        val mapPath = Paths.get("src/systemtest/resources/example/mapParserTests/VILLAGE_adjoin_FOREST.json")
        val farmPath = Paths.get("src/systemtest/resources/incident/farm_smallmap.json")
        val scenarioPath = Paths.get("src/systemtest/resources/example/scenario.json")

        val parser = Parser()
        val result = parser.parse(listOf(mapPath.toString(), farmPath.toString(), scenarioPath.toString()))

        assertNull(result, "Parser should not succeed on invalid files")
    }

    @Test
    fun `invalid valid parser full input 9`() {
        val mapPath = Paths.get("src/systemtest/resources/example/mapParserTests/VILLAGE_adjoin_FOREST.json")
        val farmPath = Paths.get("src/systemtest/resources/incident/farm_smallmap.json")
        val scenarioPath = Paths.get("src/systemtest/resources/example/scenario.json")

        val parser = Parser()
        val result = parser.parse(listOf(mapPath.toString(), farmPath.toString(), scenarioPath.toString()))

        assertNull(result, "Parser should not succeed on invalid files")
    }

    @Test
    fun `invalid valid parser full input 10`() {
        val mapPath = Paths.get("src/systemtest/resources/example/mapParserTests/mapOf_17_Tiles_all_ROAD.json")
        val farmPath = Paths.get("src/systemtest/resources/sysFarm/fMapOf17TilesAllRoad.json")
        val scenarioPath = Paths.get("src/systemtest/resources/example/scenario.json")

        val parser = Parser()
        val result = parser.parse(listOf(mapPath.toString(), farmPath.toString(), scenarioPath.toString()))

        assertNull(result, "Parser should not succeed on invalid files")
    }

    @Test
    fun `invalid valid parser full input 11`() {
        val mapPath = Paths.get("src/systemtest/resources/testConfig/small_map_scenario.json")
        val farmPath = Paths.get("src/systemtest/resources/farm_json/farm_small_map_scenario.json")
        val scenarioPath = Paths.get("src/systemtest/resources/scenariosJSONS/ccInvalidatesDrought.json")

        val parser = Parser()
        val result = parser.parse(listOf(mapPath.toString(), farmPath.toString(), scenarioPath.toString()))

        assertNull(result, "Parser should not succeed on invalid files")
    }
}
