package de.unisaarland.cs.se.lab
import  de.unisaarland.cs.se.selab.enums.LogLevel
import  de.unisaarland.cs.se.selab.environment.Cloud
import  de.unisaarland.cs.se.selab.tile.Tile
import java.io.PrintWriter


object Logger {
    private var logLevel: LogLevel = LogLevel.INFO
    private var writer: PrintWriter? = null

    fun init(outputfile: File, level: LogLevel) {
        writer = PrintWriter(outputfile)
        logLevel = level
    }

    private fun log(level: LogLevel, message: String) {

        val logWhen = when (level){
            LogLevel.IMPORTANT -> true
            LogLevel.INFO -> logLevel != LogLevel.IMPORTANT
            LogLevel.DEBUG -> logLevel == LogLevel.DEBUG
        }

            if (logWhen) {
            writer?.println("[$level.name] $message")
            writer?.flush()
        }
    }

    fun logInitializeInfoValid (filename: String) {
        log(LogLevel.INFO, "Initialization Info: $filename successfully parsed and validated.")
    }
    fun logInitializeInfoInvalid (filename: String) {
        log(LogLevel.IMPORTANT, "Initialization Info: $filename is invalid.")
    }

    fun logSimulationStart (startYearTick: Int) {
        log(LogLevel.INFO, "Simulation Info: Simulation started at tick $startYearTick within the year.")
    }
    fun logSimulationEnded (tick: Int) {
        log(LogLevel.IMPORTANT, "Simulation Info: Simulation ended at tick $tick.")
    }
    fun logSimulationTick (tick: Int, startYearTick: Int) {
        log(LogLevel.INFO, "Simulation Info: Tick $tick started at tick $startYearTick within the year.")
    }
    fun logSoilMoistureBelowMinimum (amountField: Int, amountPlantation: Int){
        log(LogLevel.INFO, "Soil Moisture: The soil moisture is below threshold in $amountField FIELD " +
                "and $amountPlantation PLANTATION tiles.")
    }
    fun logCloudRain (cloud: Cloud, tile: Tile, amount: Int){
        log(LogLevel.IMPORTANT, "Cloud Rain: Cloud $cloud on tile $tile rained down $amount L water")
    }
    fun logCloudMovement (cloud: Cloud, amount: Int, startTile: Tile, endTile: Tile){
        log(LogLevel.INFO, "Cloud Movement: Cloud $cloud with $amount L water moved" +
                "from tile $startTile to tile $endTile.")
    }
    fun logCloudMovemementSunlight (startTile: Tile, amountSunlight: Int){
        log(LogLevel.DEBUG, "Cloud Movement: On tile $startTile, the amount of sunlight is" +
                "$amountSunlight.")
    }


}