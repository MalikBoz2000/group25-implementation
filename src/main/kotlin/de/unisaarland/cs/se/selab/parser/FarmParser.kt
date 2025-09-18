package de.unisaarland.cs.se.selab.parser
import org.json.JSONArray
import org.json.JSONObject
import de.unisaarland.cs.se.selab.farm.Farm
import de.unisaarland.cs.se.selab.farm.Machine
import de.unisaarland.cs.se.selab.farm.SowingPlan
import de.unisaarland.cs.se.selab.tile.Tile
import de.unisaarland.cs.se.selab.parser.SimulationData
import kotlin.Result




class FarmParser(data: SimulationData) {
    private val farmById: MutableMap<Int, Farm> = mutableMapOf()
    private val machinesById: MutableMap<Int, Machine> = mutableMapOf()
    private val plansById: MutableMap<Int, SowingPlan> = mutableMapOf()
    private val farmNames: MutableSet<String> = mutableSetOf()
    private val machineNames: MutableSet<String> = mutableSetOf()
    private val tilesAlreadyAppeared: MutableSet<Int> = mutableSetOf()

    fun parse(jsonString: String): Boolean {
        TODO()
    }

    private fun parseFarms(farms: JSONArray): Boolean {
        TODO()
    }

    private fun validateAndCreateFarm(farm: JSONObject): Result<Farm> {
        TODO()
    }

    private fun validateFarmsteadsExist(farm: Farm, farmsteads: List<Int>): Boolean {
        TODO()
    }

    private fun validateFieldsExist(farm: Farm, fields: List<Int>): Boolean {
        TODO()
    }

    private fun validatePlantationsExist(farm: Farm, plantations: List<Int>): Boolean {
        TODO()
    }

    private fun validateFarmsteadsNeighbors(farm: Farm, tile: Tile): Boolean {
        TODO()
    }

    private fun parseMachines(farm: Farm, machines: JSONArray): Boolean {
        TODO()
    }

    private fun validateAndCreateMachine(farm: Farm, machine: JSONObject): Result<Machine> {
        TODO()
    }

    private fun validateMachineLocation(location: Int): Boolean {
        TODO()
    }

    private fun parseSowingPlans(farm: Farm, plans: JSONArray): Boolean {
        TODO()
    }

    private fun validateAndCreateSowingPlan(farm: Farm, plan: JSONObject): Result<SowingPlan> {
        TODO()
    }
}
