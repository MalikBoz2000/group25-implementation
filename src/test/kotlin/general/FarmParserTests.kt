package general

import de.unisaarland.cs.se.selab.enums.ActionType
import de.unisaarland.cs.se.selab.enums.PlantType
import de.unisaarland.cs.se.selab.parser.FarmParser
import de.unisaarland.cs.se.selab.parser.MapParser
import de.unisaarland.cs.se.selab.parser.SimulationData
import org.junit.jupiter.api.Test
import utils.TestingUtils
import utils.model.FarmModel
import utils.model.MachineModel
import utils.model.SowingPlanModel
import java.nio.file.Files
import java.nio.file.Paths
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Tests for the FarmParser class.
 *
 * These tests validate the parsing of farm configurations from JSON strings.
 * Each test checks for specific scenarios, including valid and invalid configurations.
 */
class FarmParserTests {

    private fun quickParse(json: String, map: String = "testConfig/map_medium"): Boolean {
        val path = Paths.get("src/systemtest/resources/$map.json") ?: return false

        val mapJson = Files.readString(path)

        val simulationData = SimulationData()

        val mapParser = MapParser(simulationData)
        assertTrue(mapParser.parse(mapJson))

        val parser = FarmParser(simulationData)
        return parser.parse(json)
    }

    val baseMachine = MachineModel(
        name = "Tractor",
        actions = listOf(ActionType.SOWING, ActionType.IRRIGATING),
        plants = listOf(
            PlantType.PUMPKIN,
            PlantType.WHEAT
        ),
        location = 6
    )

    val baseSowingPlan = SowingPlanModel(
        tick = 5,
        plant = PlantType.PUMPKIN,
        fields = listOf(2, 3)
    )

    val baseFarm = FarmModel(
        id = 0,
        name = "Very Cool Farm",
        farmsteads = listOf(6, 14, 22),
        fields = listOf(2, 3, 4, 15, 21),
        plantations = listOf(5, 8, 11, 29),
        machines = listOf(baseMachine)
    )

    val baseFarmCopy = baseFarm.copy(
        id = 1,
        name = "Even Cooler Farm",
        farmsteads = listOf(37),
        fields = listOf(26, 19),
        plantations = listOf(18, 25, 27, 23),
        machines = listOf(baseMachine.copy(id = 1, name = "Tractor Pro", location = 37))
    )

    @Test
    fun `no duplicated farm ids`() {
        val json = TestingUtils.farmsJson(baseFarm, baseFarm)
        assertFalse(quickParse(json), "FarmParser should not parse farms with duplicated ids")
    }

    @Test
    fun `no duplicated farm names`() {
        val farm1 = baseFarm.copy(id = 1)
        val json = TestingUtils.farmsJson(baseFarm, farm1)
        assertFalse(quickParse(json), "FarmParser should not parse farms with duplicated names")
    }

    @Test
    fun `duplicated machine ids across farms`() {
        val farm1 = baseFarm.copy(
            id = 1,
            name = "Even Cooler Farm",
            farmsteads = listOf(37),
            fields = listOf(26),
            plantations = listOf(18)
        )
        val json = TestingUtils.farmsJson(baseFarm, farm1)
        assertFalse(quickParse(json), "FarmParser should not parse if duplicated machine ids across farms")
    }

    @Test
    fun `duplicated machine names across farms`() {
        val json = TestingUtils.farmsJson(baseFarm, baseFarmCopy.copy(machines = listOf(baseMachine.copy(id = 1))))
        assertFalse(quickParse(json), "FarmParser should not parse if duplicated machine names across farms")
    }

    @Test
    fun `valid single farm`() {
        val json = TestingUtils.farmsJson(baseFarm, baseFarmCopy)
        assertTrue(quickParse(json), "FarmParser should parse a single valid farm successfully")
    }

    @Test
    fun `empty farm array`() {
        val json = TestingUtils.farmsJson()
        assertFalse(quickParse(json), "FarmParser should not parse with empty farms array")
    }

    @Test
    fun `missing farms array`() {
        val json = "{}"
        assertFalse(quickParse(json), "FarmParser should not parse without farms array")
    }

    @Test
    fun `multiple farms in array`() {
        val json = TestingUtils.farmsJson(baseFarm, baseFarmCopy)
        assertTrue(quickParse(json), "FarmParser should parse multiple farms successfully")
    }

    @Test
    fun `missing name single farm`() {
        val json = TestingUtils.farmsJson(baseFarm.copy(name = null), baseFarmCopy)
        assertFalse(quickParse(json), "FarmParser should not parse a farm without name")
    }

    @Test
    fun `incorrect data type farm id`() {
        val json = TestingUtils.farmsJson(baseFarm, baseFarmCopy)
            .replace("\"id\": 0,", "\"id\": \"one\",")
        assertFalse(quickParse(json), "FarmParser should not parse a farm with an incorrect data type")
    }

    @Test
    fun `negative farm id`() {
        val json = TestingUtils.farmsJson(baseFarm.copy(id = -1), baseFarmCopy)
        assertFalse(quickParse(json), "FarmParser should not parse a farm with a negative id")
    }

    @Test
    fun `negative tile ids`() {
        val json = TestingUtils.farmsJson(baseFarm.copy(fields = listOf(-6)), baseFarmCopy)
        assertFalse(quickParse(json), "FarmParser should not parse a farm with negative tile ids")
    }

    @Test
    fun `non-existent tile ids`() {
        val json = TestingUtils.farmsJson(baseFarm.copy(fields = listOf(29424)), baseFarmCopy)
        assertFalse(quickParse(json), "FarmParser should not parse a farm with non-existent tile ids")
    }

    @Test
    fun `no farmstead`() {
        val json = TestingUtils.farmsJson(baseFarm.copy(farmsteads = emptyList()), baseFarmCopy)
        assertFalse(quickParse(json), "FarmParser should not parse a farm without a farmstead")
    }

    @Test
    fun `no fields or plantations`() {
        val json = TestingUtils.farmsJson(baseFarm.copy(fields = emptyList(), plantations = emptyList()), baseFarmCopy)
        assertFalse(quickParse(json), "FarmParser should not parse a farm without atleast one field or plantation")
    }

    @Test
    fun `only a field present`() {
        val json = TestingUtils.farmsJson(baseFarm.copy(plantations = emptyList()), baseFarmCopy)
        assertTrue(
            quickParse(json, "mapValidation/map_medium_NoPlantations"),
            "FarmParser should parse a farm with only a field present"
        )
    }

    @Test
    fun `only a plantation present`() {
        val json = TestingUtils.farmsJson(baseFarm.copy(fields = emptyList()), baseFarmCopy)
        assertTrue(
            quickParse(json, "mapValidation/map_medium_noFields"),
            "FarmParser should parse a farm with only a plantation present"
        )
    }

    @Test
    fun `empty farm name`() {
        val json = TestingUtils.farmsJson(baseFarm.copy(name = ""), baseFarmCopy)
        assertTrue(quickParse(json), "FarmParser should parse a farm with an empty name")
    }

    @Test
    fun `no ownership in a tile`() {
        val json = TestingUtils.farmsJson(baseFarm.copy(farmsteads = listOf(37)), baseFarmCopy)
        assertFalse(quickParse(json), "FarmParser should not parse a farm with a tile that it does not own")
    }

    @Test
    fun `shared tiles across farms`() {
        val farm1 = baseFarm.copy(
            id = 1,
            name = "Even Cooler Farm",
            farmsteads = listOf(6),
            fields = listOf(26),
            plantations = listOf(18),
            machines = listOf(baseMachine.copy(id = 1, name = "Tractor Pro", location = 37))
        )
        val json = TestingUtils.farmsJson(baseFarm, farm1)
        assertFalse(quickParse(json), "FarmParser should not parse if multiple farms share the same tiles")
    }

    @Test
    fun `no machines`() {
        val json = TestingUtils.farmsJson(baseFarm.copy(machines = emptyList()), baseFarmCopy)
        assertFalse(quickParse(json), "FarmParser should not parse a farm without machines")
    }

    @Test
    fun `multiple machines`() {
        val machine1 = baseMachine.copy(id = 10, name = "Tractor Pros")
        val json = TestingUtils.farmsJson(baseFarm.copy(machines = listOf(baseMachine, machine1)), baseFarmCopy)
        assertTrue(quickParse(json), "FarmParser should parse a farm with multiple unique machines")
    }

    @Test
    fun `no duplicated machines names`() {
        val machine1 = baseMachine.copy(id = 1)
        val json = TestingUtils.farmsJson(baseFarm.copy(machines = listOf(baseMachine, machine1)), baseFarmCopy)
        assertFalse(quickParse(json), "FarmParser should not parse machines with duplicated names")
    }

    @Test
    fun `no duplicated machines ids`() {
        val machine1 = baseMachine.copy(name = "Tractor Pro")
        val json = TestingUtils.farmsJson(baseFarm.copy(machines = listOf(baseMachine, machine1)), baseFarmCopy)
        assertFalse(quickParse(json), "FarmParser should not parse machines with duplicated ids")
    }

    @Test
    fun `non-existent ActionTypes in machines`() {
        val machine1 = baseMachine.copy(actions = listOf(ActionType.CUTTING))
        val json = TestingUtils.farmsJson(baseFarm.copy(machines = listOf(machine1)), baseFarmCopy)
            .replace("\"CUTTING\"", "[\"Something\"]")
        assertFalse(quickParse(json), "FarmParser should not parse machines with invalid ActionTypes")
    }

    @Test
    fun `non-existent PlantTypes in machines`() {
        val machine1 = baseMachine.copy(plants = listOf(PlantType.PUMPKIN))
        val json = TestingUtils.farmsJson(baseFarm.copy(machines = listOf(machine1)), baseFarmCopy)
            .replace("\"PUMPKIN\"", "[\"Something\"]")
        assertFalse(quickParse(json), "FarmParser should not parse machines with invalid PlantTypes")
    }

    @Test
    fun `negative id in machine`() {
        val json = TestingUtils.farmsJson(baseFarm.copy(id = -1), baseFarmCopy)
        assertFalse(quickParse(json), "FarmParser should not parse machines with a negative id")
    }

    @Test
    fun `empty name in machine`() {
        val machine1 = baseMachine.copy(name = "")
        val json = TestingUtils.farmsJson(baseFarm.copy(machines = listOf(machine1)), baseFarmCopy)
        assertTrue(quickParse(json), "FarmParser should not parse machines with an empty name")
    }

    @Test
    fun `null name in machine`() {
        val machine1 = baseMachine.copy(name = null)
        val json = TestingUtils.farmsJson(baseFarm.copy(machines = listOf(machine1)), baseFarmCopy)
        assertFalse(quickParse(json), "FarmParser should not parse machines with a null name")
    }

    @Test
    fun `single action in machine`() {
        val machine1 = baseMachine.copy(actions = listOf(ActionType.SOWING))
        val json = TestingUtils.farmsJson(baseFarm.copy(machines = listOf(machine1)), baseFarmCopy)
        assertTrue(quickParse(json), "FarmParser should parse machines with a single action")
    }

    @Test
    fun `no actions in machine`() {
        val machine1 = baseMachine.copy(actions = emptyList())
        val json = TestingUtils.farmsJson(baseFarm.copy(machines = listOf(machine1)), baseFarmCopy)
        assertFalse(quickParse(json), "FarmParser should not parse machines without actions")
    }

    @Test
    fun `no plants in machine`() {
        val machine1 = baseMachine.copy(plants = emptyList())
        val json = TestingUtils.farmsJson(baseFarm.copy(machines = listOf(machine1)), baseFarmCopy)
        assertFalse(quickParse(json), "FarmParser should not parse machines without plants")
    }

    @Test
    fun `negative duration in machine`() {
        val machine1 = baseMachine.copy(duration = -1)
        val json = TestingUtils.farmsJson(baseFarm.copy(machines = listOf(machine1)), baseFarmCopy)
        assertFalse(quickParse(json), "FarmParser should not parse machines with a negative duration")
    }

    @Test
    fun `zero duration in machine`() {
        val machine1 = baseMachine.copy(duration = 0)
        val json = TestingUtils.farmsJson(baseFarm.copy(machines = listOf(machine1)), baseFarmCopy)
        assertFalse(quickParse(json), "FarmParser should not parse machines with a duration of zero")
    }

    @Test
    fun `over threshold duration in machine`() {
        val machine1 = baseMachine.copy(duration = 15)
        val json = TestingUtils.farmsJson(baseFarm.copy(machines = listOf(machine1)), baseFarmCopy)
        assertFalse(quickParse(json), "FarmParser should not parse machines with a duration over 14")
    }

    @Test
    fun `max duration in machine`() {
        val machine1 = baseMachine.copy(duration = 14)
        val json = TestingUtils.farmsJson(baseFarm.copy(machines = listOf(machine1)), baseFarmCopy)
        assertTrue(quickParse(json), "FarmParser should parse machines with a maximum duration")
    }

    @Test
    fun `invalid shed in machine`() {
        val machine1 = baseMachine.copy(location = 2)
        val json = TestingUtils.farmsJson(baseFarm.copy(machines = listOf(machine1)), baseFarmCopy)
        assertFalse(quickParse(json), "FarmParser should not parse machines located in invalid sheds")
    }

    @Test
    fun `single sowing plan with fields`() {
        val json = TestingUtils.farmsJson(baseFarm.copy(sowingPlans = listOf(baseSowingPlan)), baseFarmCopy)
        assertTrue(quickParse(json), "FarmParser should parse a single valid sowing plan with fields successfully")
    }

    @Test
    fun `single sowing plan with location and radius`() {
        val spRadius = baseSowingPlan.copy(fields = null, location = 2, radius = 2)
        val json = TestingUtils.farmsJson(baseFarm.copy(sowingPlans = listOf(spRadius)), baseFarmCopy)
        assertTrue(quickParse(json), "FarmParser should parse a valid sowing plan with location and radius")
    }

    @Test
    fun `mixed sowing plans`() {
        val spRadius = baseSowingPlan.copy(id = 1, fields = null, location = 2, radius = 2)
        val json = TestingUtils.farmsJson(
            baseFarm.copy(
                sowingPlans = listOf(baseSowingPlan, spRadius)
            ),
            baseFarmCopy
        )
        assertTrue(quickParse(json), "FarmParser should parse a valid sowing plan with a mix of both types")
    }

    @Test
    fun `non-existent PlantType sowing plans`() {
        val newSp = baseSowingPlan.copy(plant = PlantType.POTATO)
        val json = TestingUtils.farmsJson(baseFarm.copy(sowingPlans = listOf(newSp)), baseFarmCopy)
            .replace("\"POTATO\"", "\"Something\"")
        assertFalse(quickParse(json), "FarmParser should not parse sowing plans with non-existent PlantTypes")
    }

    @Test
    fun `duplicated ids SP across farms`() {
        val copy = baseFarm.copy(sowingPlans = listOf(baseSowingPlan))
        val json = TestingUtils.farmsJson(copy, copy)
        assertFalse(quickParse(json), "FarmParser should not parse sowing plans with duplicated ids")
    }

    @Test
    fun `invalid PlantType sowing plans`() {
        val newSp = baseSowingPlan.copy(plant = PlantType.APPLE)
        val json = TestingUtils.farmsJson(baseFarm.copy(sowingPlans = listOf(newSp)), baseFarmCopy)
        assertFalse(quickParse(json), "FarmParser should not parse sowing plans with invalid PlantTypes")
    }

    @Test
    fun `null PlantType sowing plans`() {
        val newSp = baseSowingPlan.copy(plant = null)
        val json = TestingUtils.farmsJson(baseFarm.copy(sowingPlans = listOf(newSp)), baseFarmCopy)
        assertFalse(quickParse(json), "FarmParser should not parse sowing plans with a null PlantType")
    }

    @Test
    fun `negative tick sowing plans`() {
        val newSp = baseSowingPlan.copy(tick = -1)
        val json = TestingUtils.farmsJson(baseFarm.copy(sowingPlans = listOf(newSp)), baseFarmCopy)
        assertFalse(quickParse(json), "FarmParser should not parse sowing plans with a negative tick")
    }

    @Test
    fun `no fields but sowing plans`() {
        val newSp = baseSowingPlan.copy()
        val json = TestingUtils.farmsJson(
            baseFarm.copy(fields = emptyList(), sowingPlans = listOf(newSp)),
            baseFarmCopy
        )
        assertFalse(quickParse(json), "FarmParser should not parse sowing plans with a negative tick")
    }

    @Test
    fun `has farmstead but shed is false`() {
        val farm1 = baseFarm.copy(
            id = 0,
            name = "Even Cooler Farm",
            farmsteads = listOf(10),
            fields = emptyList(),
            plantations = listOf(1, 8),
            machines = listOf(baseMachine.copy(location = 10))
        )
        val json = TestingUtils.farmsJson(farm1, baseFarmCopy)
        assertFalse(
            quickParse(json, "mapValidation/small_map_wrongCase_UnitTest"),
            "FarmParser should not parse single farmstead where shed is false"
        )
    }

    @Test
    fun `non-field center with sowable neighbors`() {
        val newSp = baseSowingPlan.copy(fields = null, location = 12, radius = 2)
        val json = TestingUtils.farmsJson(baseFarm.copy(sowingPlans = listOf(newSp)), baseFarmCopy)
        assertTrue(quickParse(json), "FarmParser should parse plans with a non-field center with sowable neighbors")
    }

    @Test
    fun `tile has farmid but farm does not have tile`() {
        val json = TestingUtils.farmsJson(baseFarm.copy(farmsteads = listOf(6, 14)), baseFarmCopy)
        assertFalse(quickParse(json), "FarmParser shouldn't parse a P. w/ non-field center with non-sowable adj.")
    }

    @Test
    fun `duplicate field id in same farm`() {
        val farm = baseFarm.copy(fields = listOf(2, 2, 3))
        val json = TestingUtils.farmsJson(farm, baseFarm)
        assertFalse(quickParse(json), "FarmParser shouldn't parse a farm with duplicate field ids")
    }

    @Test
    fun `field list contains a plantation tile id`() {
        val farm = baseFarm.copy(fields = listOf(2, 5))
        val json = TestingUtils.farmsJson(farm, baseFarm)
        assertFalse(quickParse(json), "FarmParser shouldn't parse a farm with a plantation tile id in the field list")
    }

    @Test
    fun `same tile listed as field and plantation`() {
        val wrongFarm = baseFarm.copy(
            fields = baseFarm.fields + baseFarm.plantations.first(),
            plantations = baseFarm.plantations
        )
        val json = TestingUtils.farmsJson(wrongFarm, baseFarmCopy)
        assertFalse(quickParse(json), "FarmParser should reject when a tile is listed in multiple categories")
    }

    @Test
    fun `machine on shed of another farm`() {
        val farm = baseFarm.copy(machines = listOf(baseMachine.copy(location = 37)))
        val json = TestingUtils.farmsJson(farm, baseFarmCopy)
        assertFalse(quickParse(json), "FarmParser should reject machines located on sheds not owned by the farm")
    }

    @Test
    fun `sowing plan contains fields and location with radius`() {
        val spConflict = baseSowingPlan.copy(fields = listOf(2, 3), location = 2, radius = 1)
        val json = TestingUtils.farmsJson(baseFarm.copy(sowingPlans = listOf(spConflict)), baseFarmCopy)
        assertFalse(
            quickParse(json),
            "FarmParser should reject sowing plans specifying both fields and location+radius"
        )
    }

    @Test
    fun `sowing plan with non-field center and 0 radius yuelds no fields`() {
        val spNoFields = baseSowingPlan.copy(fields = null, location = 6, radius = 0) // 6 is a farmstead
        val json = TestingUtils.farmsJson(baseFarm.copy(sowingPlans = listOf(spNoFields)), baseFarmCopy)
        assertFalse(quickParse(json), "FarmParser should reject plans that resolve to an empty field set")
    }

    @Test
    fun `sowing plan fields owned by another farm`() {
        val spForeignField = baseSowingPlan.copy(fields = listOf(26))
        val json = TestingUtils.farmsJson(baseFarm.copy(sowingPlans = listOf(spForeignField)), baseFarmCopy)
        assertFalse(quickParse(json), "FarmParser should reject plans that do not target at least one owned field")
    }

    @Test
    fun `machine with duplicate actions and plants`() {
        val machine = baseMachine.copy(
            actions = listOf(ActionType.SOWING, ActionType.SOWING),
            plants = listOf(PlantType.PUMPKIN, PlantType.PUMPKIN)
        )
        val json = TestingUtils.farmsJson(baseFarm.copy(machines = listOf(machine)), baseFarmCopy)
        assertTrue(quickParse(json), "FarmParser should accept duplicate actions/plants as sets")
    }

    @Test
    fun `machine name with only whitespace`() {
        val machine = baseMachine.copy(name = "   ")
        val json = TestingUtils.farmsJson(baseFarm.copy(machines = listOf(machine)), baseFarmCopy)
        assertTrue(quickParse(json), "FarmParser should accept machines with whitespace-only names")
    }
}
