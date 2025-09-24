package de.unisaarland.cs.se.selab

import de.unisaarland.cs.se.selab.core.Config
import de.unisaarland.cs.se.selab.core.Simulation
import de.unisaarland.cs.se.selab.enums.LogLevel
import de.unisaarland.cs.se.selab.parser.Parser
import java.io.File
import java.io.PrintWriter

/**
 * Main function to start the simulation.
 *
 * @param args Command line arguments.
 */
fun main(args: Array<String>) {
    if ("--help" in args) {
        Logger.logHelp()
        return
    }

    val allArgs = args.toList()
        .windowed(2, 2, true)
        .filter { it.size == 2 }
        .associate { it[0] to it[1] }

    val fileNames = mutableListOf<String>()

    val mapFile = allArgs["--map"] ?: error("Missing required argument: --map <path>")
    val farmsFile = allArgs["--farms"] ?: error("Missing required argument: --farms <path>")
    val scenarioFile = allArgs["--scenario"] ?: error("Missing required argument: --scenario <path>")
    val maxTicks = allArgs["--max_ticks"]?.toIntOrNull() ?: error("Missing required argument: --max_ticks <amount>")
    require(maxTicks in 0..Config.MAX_TICKS_POSSIBLE) { "max_ticks must be between 0 and 1000" }
    val logLevel = allArgs["--log_level"] ?: error("Missing required argument: --log_level <level>")
    require(LogLevel.exists(logLevel)) { "log_level does not exist" }

    fileNames.add(mapFile)
    fileNames.add(farmsFile)
    fileNames.add(scenarioFile)

    val startYearTick = allArgs["--start_year_tick"]?.toIntOrNull() ?: 1
    require(startYearTick in 1..Config.TOTAL_YEAR_TICKS) { "start_year_tick must be between 1 and 24" }

    val output = allArgs["--out"] ?: "stdout"
    val outWriter = if (output == "stdout") PrintWriter(System.out, true) else PrintWriter(File(output))

    Logger.init(outWriter, LogLevel.valueOf(logLevel.uppercase()))

    val mainParser = Parser(maxTicks)
    val dataResult = mainParser.parse(fileNames)
    val data = dataResult.getOrElse { return }

    val simulation = Simulation(data, maxTicks, startYearTick)
    simulation.run()
    simulation.printEndStats()
}
