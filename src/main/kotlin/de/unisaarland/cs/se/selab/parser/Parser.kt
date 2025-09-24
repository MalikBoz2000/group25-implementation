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
class Parser(private val maxTick: Int) {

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
            Logger.logInitializeInfoInvalid(File(filenames[0]).name)
            return Result.failure(Exception("Map parsing failed for $mapFile"))
        }
        Logger.logInitializeInfoValid(File(filenames[0]).name)

        // Parse and validate Farms
        val farmParser = FarmParser(simulationData, maxTick)
        if (!farmParser.parse(File(farmFile).readText())) {
            Logger.logInitializeInfoInvalid(File(filenames[1]).name)
            return Result.failure(Exception("Farm parsing failed for $farmFile"))
        }
        Logger.logInitializeInfoValid(File(filenames[1]).name)

        // Parse and validate Scenario
        val scenarioParser = ScenarioParser(simulationData, maxTick)
        if (!scenarioParser.parse(File(scenarioFile).readText())) {
            Logger.logInitializeInfoInvalid(File(filenames[2]).name)
            return Result.failure(Exception("Scenario parsing failed for $scenarioFile"))
        }
        Logger.logInitializeInfoValid(File(filenames[2]).name)

        // All files parsed successfully
        return Result.success(simulationData)
    }
}
