package de.unisaarland.cs.se.selab.environment.incident

import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.core.Simulation
import de.unisaarland.cs.se.selab.enums.IncidentType
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.tile.Coordinates
import de.unisaarland.cs.se.selab.tile.Tile

/**  Bee_happy is an incident that impacts a tile and a specified radius around*/
class BeeHappy(
    id: Int,
    tick: Int,
    location: Tile,
    radius: Int,
    private val effect: Double,
    incidentType: IncidentType,
    private val tilesByCoordinates: Map<Coordinates, Tile>

) : Incident(id, tick, location, radius, incidentType) {

    /** it executes the incident BEE_HAPPY */
    override fun execute() {
        val affectedTile = location().coordinates
        val affectedNeighbors = affectedTile.getAdjacents(radius()) + affectedTile

        val coordinateToTile = affectedNeighbors.mapNotNull { coordinate ->
            tilesByCoordinates[coordinate]
        }

        val meadows = coordinateToTile.filter { it.category == TileCategory.MEADOW }
        if (meadows.isEmpty()) return // in case no meadow exists

        val beeHappyTiles = mutableSetOf<Tile>() // a set so we don't have duplicates of tiles
        // in incidentsApplied list that are affected by diff meadows
        // in the same tick

        meadows.forEach { meadow ->
            val nearbyCoords = meadow.coordinates.getAdjacents(2) + meadow.coordinates
            val nearbyTiles = nearbyCoords.mapNotNull { tilesByCoordinates[it] }

            nearbyTiles.forEach { tile ->
                if (canBeBoosted(tile, Simulation.getYearTick()) && beeHappyTiles.add(tile)) {
                    tile.incidentsApplied.add(this) // true if the element has been added, false if the
                    // element is already contained in the set.
                }
            }
        }
        Logger.logIncident(this, beeHappyTiles.toMutableList())
    }

    private fun canBeBoosted(tile: Tile, yearTick: Int): Boolean {
        val plant = tile.plant ?: return false

        // it must be FIELD or PLANTATION
        if (tile.category != TileCategory.FIELD && tile.category != TileCategory.PLANTATION) return false

        // it must require insect pollination
        if (plant.type.selfPollination) return false // if self_pollination is true then no need for BEE_HAPPY

        // must be in blooming period now
        return yearTick in plant.type.bloomingPeriod
    }

    fun effect(): Double {
        return TODO("Provide the return value")
    }
}
