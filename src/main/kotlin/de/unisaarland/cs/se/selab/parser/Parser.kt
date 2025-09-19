package de.unisaarland.cs.se.selab.parser

import java.io.File

/**
 * Main parser for the simulation input files.
 *
 * Responsibilities:
 * - Parse map, farm, and scenario JSON files.
 * - Maintain a SimulationData object with parsed information.
 *
 * The files should be provided in the following order: map, farms, scenario.
 */
class Parser {

    /** Simulation data object where all parsed information is stored. */
    private val simulationData = SimulationData()

    /**
     * Parses the input JSON files in the required order: map, farms, scenario.
     *
     * @param filenames List of file paths. Must contain exactly 3 files.
     * @return true if all files were successfully parsed, false otherwise.
     */
    fun parse(filenames: List<String>): Boolean {
        require(filenames.size == 3) { "There should be 3 filenames" }

        val mapJsonString = File(filenames[0]).readText()
        val farmJsonString = File(filenames[1]).readText()
        val scenarioJsonString = File(filenames[2]).readText()

        // Map
        if (!mapParser(mapJsonString, filenames[0])) return false

        // Farms
        if (!farmParser(farmJsonString)) return false

        // Scenario
        if (!scenarioParser(scenarioJsonString)) return false

        return true
    }

    /** Parses the map JSON using MapParser. */
    private fun mapParser(jsonString: String, filename: String): Boolean {
        val parser = MapParser(simulationData)
        return parser.parse(jsonString, filename)
    }

    /** Parses the farm JSON using FarmParser. */
    private fun farmParser(jsonString: String): Boolean {
        val parser = FarmParser(simulationData)
        return parser.parse(jsonString)
    }

    /** Parses the scenario JSON using ScenarioParser. */
    private fun scenarioParser(jsonString: String): Boolean {
        val parser = ScenarioParser(simulationData)
        return parser.parse(jsonString)
    }
}
