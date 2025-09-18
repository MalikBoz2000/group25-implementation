package de.unisaarland.cs.se.selab.parser
import org.json.JSONArray
import org.json.JSONObject
import de.unisaarland.cs.se.selab.parser.SimulationData
import de.unisaarland.cs.se.selab.environment.Cloud
import de.unisaarland.cs.se.selab.environment.incident.Incident



class ScenarioParser {
    private val data: SimulationData
    private val cloudsById: MutableMap<Int, Cloud> = mutableMapOf()
    private val incidentsById: MutableMap<Int, Incident> = mutableMapOf()
    private val cloudsLocations: MutableSet<Int> = mutableSetOf()
    private val incidentsByTick: MutableMap<Int, MutableList<Incident>> = mutableMapOf()
    private val occupiedTilesByTick: MutableMap<Int, MutableSet<Int>> = mutableMapOf()

    constructor(data: SimulationData) {
        this.data = data
    }

    fun parse(jsonString: String): Boolean {
        TODO()
    }

    private fun parseClouds(clouds: JSONArray): Boolean {
        TODO()
    }

    private fun validateAndCreateCloud(cloud: JSONObject): Result<Cloud> {
        TODO()
    }

    private fun parseIncidents(incidents: JSONArray): Boolean {
        TODO()
    }

    private fun validateAndCreateIncident(incident: JSONObject): Result<Incident> {
        TODO()
    }

    private fun validateCityExpansion(): Boolean {
        TODO()
    }

    private fun validateCloudCreation(): Boolean {
        TODO()
    }

    private fun validateAnimalAttack(): Boolean {
        TODO()
    }

    private fun validateBeeHappy(): Boolean {
        TODO()
    }

    private fun validateDrought(): Boolean {
        TODO()
    }

    private fun validateBrokenMachine(): Boolean {
        TODO()
    }

    private fun crossValidateSowingPlans(): Boolean {
        TODO()
    }

}