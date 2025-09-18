package de.unisaarland.cs.se.selab.core

class Simulation(
    private val data: SimulationData,
    private val maxTicks: Int,
    private val startYearTick: Int
) {
    val environmentHandler: EnvironmentHandler = EnvironmentHandler(data.tilesById)
    val incidentHandler: IncidentHandler = IncidentHandler(data.incidentsByTick)
    val cloudHandler: CloudHandler = CloudHandler(data.cloudsById)
    val pathFinder: PathFinder = PathFinder(data)
    val machineHandler: MachineHandler = MachineHandler(pathFinder)
    val farmHandler: FarmHandler = FarmHandler(data.farmsById, machineHandler)
    val harvestHandler: HarvestHandler = HarvestHandler(data.tilesById)

    init {
        Companion.startYearTick = startYearTick
    }

    companion object {
        private var simulationTick: Int = 0
        var startYearTick: Int = 0

        fun getYearTick(): Int {
            return (simulationTick + startYearTick - 1) % 24 + 1
        }
    }

    fun run() {
        // logic
    }

    fun currentTick(): Int {
        return simulationTick
    }

    fun currentTick(tick: Int) = { simulationTick = tick }

    fun printEndStats() {}
}