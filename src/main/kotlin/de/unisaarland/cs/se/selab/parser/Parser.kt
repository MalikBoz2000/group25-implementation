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

        val mapFile = filenames[0]
        val farmFile = filenames[1]
        val scenarioFile = filenames[2]

        // Parse and validate Map
        val mapParser = MapParser(simulationData)
        if (!mapParser.parse(File(mapFile).readText())) {
            Logger.logInitializeInfoInvalid(mapFile)
            return Result.failure(Exception("Map parsing failed for $mapFile"))
        }
        Logger.logInitializeInfoValid(mapFile)

        // Parse and validate Farms
        val farmParser = FarmParser(simulationData)
        if (!farmParser.parse(File(farmFile).readText())) {
            Logger.logInitializeInfoInvalid(farmFile)
            return Result.failure(Exception("Farm parsing failed for $farmFile"))
        }
        Logger.logInitializeInfoValid(farmFile)

        // Parse and validate Scenario
        val scenarioParser = ScenarioParser(simulationData)
        if (!scenarioParser.parse(File(scenarioFile).readText())) {
            Logger.logInitializeInfoInvalid(scenarioFile)
            return Result.failure(Exception("Scenario parsing failed for $scenarioFile"))
        }
        Logger.logInitializeInfoValid(scenarioFile)

        // All files parsed successfully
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
