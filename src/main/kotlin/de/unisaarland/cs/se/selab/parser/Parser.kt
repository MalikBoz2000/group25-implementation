package de.unisaarland.cs.se.selab.parser

import de.unisaarland.cs.se.selab.Logger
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
    fun parse(filenames: List<String>): Result<SimulationData> {
        if (filenames.size != 3) {
            return Result.failure(IllegalArgumentException("There should be 3 filenames"))
        }
        val (mapFile, farmFile, scenarioFile) = filenames

        val mapJsonString = File(filenames[0]).readText()
        val farmJsonString = File(filenames[1]).readText()
        val scenarioJsonString = File(filenames[2]).readText()

        // Map
        val mapParser = MapParser(simulationData)
        if (!mapParser.parse(mapJsonString)) {
            Logger.logInitializeInfoInvalid(mapFile)
            return Result.failure(Exception("Map parsing failed for $mapFile"))
        }

        // Farms
        val farmParser = FarmParser(simulationData)
        if (!farmParser.parse(farmJsonString)) {
            Logger.logInitializeInfoInvalid(farmFile)
            return Result.failure(Exception("Farm parsing failed for $farmFile"))
        }

        // Scenario
        val scenarioParser = ScenarioParser(simulationData)
        if (!scenarioParser.parse(scenarioJsonString)) {
            Logger.logInitializeInfoInvalid(scenarioFile)
            return Result.failure(Exception("Scenario parsing failed for $scenarioFile"))
        }

        // Everything succeeded
        Logger.logInitializeInfoValid(mapFile)
        return Result.success(simulationData)
    }

    /** Parses the map JSON using MapParser. */
    private fun mapParser(jsonString: String): Boolean {
        val parser = MapParser(simulationData)
        return parser.parse(jsonString)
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
