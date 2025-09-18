package de.unisaarland.cs.se.selab

import Parser
import de.unisaarland.cs.se.selab.core.Simulation
import de.unisaarland.cs.se.selab.enums.LogLevel
import de.unisaarland.cs.se.selab.parser.SimulationData
import kotlin.system.exitProcess

/**
 * Main entry point of the application.
 *
 *
 */
class Main {
    private fun printHelp() {
        println(
            """
            Required parameters: 
            --map <path>                Path to the map file
            --farms <path>              Path to the farms file
            --scenario <path>           Path to the scenario file
            --ticks <amount>            Maximum number of ticks to simulate (1-1000)
            --logLevel <level>          Log level (INFO, DEBUG, ERROR)
            --out <path>                Path to the output file
            
            Optional parameters:
            --start_year_tick <year>    Start year tick (default: 1)
            --help                      Show this help message
        """.trimIndent()
        )
    }

    fun main(args: Array<String>) {
        if ("--help" in args) {
            printHelp()
            exitProcess(0)
        }

        val allArgs = args.toList()
            .windowed(2, 2, true)
            .filter { it.size == 2 }
            .associate { it[0] to it[1] }

        val fileNames = mutableListOf<String>()

        val mapFile = allArgs["--map"] ?: error("Missing required argument: --map <path>")
        val farmsFile = allArgs["--farms"] ?: error("Missing required argument: --farms <path>")
        val scenarioFile = allArgs["--scenario"] ?: error("Missing required argument: --scenario <path>")
        val maxTicks = allArgs["--ticks"]?.toIntOrNull() ?: error("Missing required argument: --maxTicks <amount>")
        require(maxTicks in 1..1000) { "maxTicks must be between 1 and 1000" }
        val logLevel = allArgs["--logLevel"] ?: error("Missing required argument: --logLevel <level>")
        require(LogLevel.exists(logLevel)) { "logLevel does not exist" }

        fileNames.add(mapFile)
        fileNames.add(farmsFile)
        fileNames.add(scenarioFile)

        val startYearTick = allArgs["--start_year_tick"]?.toIntOrNull() ?: 1
        require(startYearTick in 1..24) { "startYearTick must be between 1 and 24" }

        val output = allArgs["--output"] ?: "stdout"

        val data = SimulationData()
        val parser = Parser(data)
        parser.parse(fileNames)

        // Still a lot to do
        val simulation = Simulation(data, maxTicks, startYearTick)
        simulation.run()
        simulation.printEndStats()
    }
}
