package de.unisaarland.cs.se.selab.parser

import de.unisaarland.cs.se.selab.environment.Cloud
import de.unisaarland.cs.se.selab.environment.incident.Incident
import de.unisaarland.cs.se.selab.farm.Farm
import de.unisaarland.cs.se.selab.farm.Machine
import de.unisaarland.cs.se.selab.farm.SowingPlan
import de.unisaarland.cs.se.selab.tile.Coordinates
import de.unisaarland.cs.se.selab.tile.Tile

/**
 * The SimulationData class collects all the data objects
 * created by the parser
 */
data class SimulationData(
    val tilesById: MutableMap<Int, Tile> = mutableMapOf(),
    val tilesByCoordinates: MutableMap<Coordinates, Tile> = mutableMapOf(),
    val farmsById: MutableMap<Int, Farm> = mutableMapOf(),
    val machinesById: MutableMap<Int, Machine> = mutableMapOf(),
    val sowingPlansById: MutableMap<Int, SowingPlan> = mutableMapOf(),
    val cloudsById: MutableMap<Int, Cloud> = mutableMapOf(),
    val incidentsById: MutableMap<Int, Incident> = mutableMapOf(),
    val incidentsByTick: MutableMap<Int, MutableList<Incident>> = mutableMapOf(),
) {

    /**
     * Initializes the `maxCloudsId` field
     */
    fun initializeMaxCloudId() {
        maxCloudsId = (cloudsById.keys.maxOrNull() ?: -1) + 1
    }

    /**
     * Holds static data and utility functions related to SimulationData.
     */
    companion object {
        private var maxCloudsId: Int = 0

        /**
         * Returns a new unique cloud ID by incrementing the internal counter.
         *
         * @return the new unique cloud ID
         */
        fun getNewMaxCloudId(): Int {
            val id = maxCloudsId
            maxCloudsId++
            return id
        }
    }
}
