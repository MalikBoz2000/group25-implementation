package de.unisaarland.cs.se.selab.environment.incident

import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.core.Simulation
import de.unisaarland.cs.se.selab.enums.IncidentType
import de.unisaarland.cs.se.selab.enums.PlantType
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.tile.Coordinates
import de.unisaarland.cs.se.selab.tile.FieldPlant
import de.unisaarland.cs.se.selab.tile.PlantationPlant
import de.unisaarland.cs.se.selab.tile.Tile

/**
 * Incident type representing the "Bee Happy" event.
 *
 * Bees from MEADOW tiles within the affected radius swarm and
 * excessively pollinate plants on nearby FIELD and PLANTATION tiles.
 *
 * @property effect the pollination increase percentage
 * @property tilesByCoordinates mapping of coordinates to tiles in the simulation
 */
class BeeHappy(
    id: Int,
    tick: Int,
    location: Tile,
    val radius: Int,
    incidentType: IncidentType,
    private val effect: Double,
    private val tilesByCoordinates: Map<Coordinates, Tile>
) : Incident(id, tick, location, incidentType) {

    /**
     * executes the BeeHappy incident.
     *
     * finds MEADOW tiles in range, then boosts nearby FIELD and PLANTATION tiles
     * (within 2 tiles) if they require insect pollination and are blooming.
     * each tile is only boosted once per incident.
     */
    override fun execute() {
        val affectedTile = location().coordinates
        val affectedNeighbors = affectedTile.getAdjacents(radius) + affectedTile

        val coordinateToTile = affectedNeighbors.mapNotNull { coordinate ->
            tilesByCoordinates[coordinate]
        }

        val meadows = coordinateToTile.filter { it.category == TileCategory.MEADOW }
        if (meadows.isEmpty()) return // in case no meadow exists

        val beeHappyTiles = mutableListOf<Tile>() // a set so we don't have duplicates of tiles
        // in incidentsApplied list that are affected by diff meadows
        // in the same tick

        meadows.forEach { meadow ->
            val nearbyCoords = meadow.coordinates.getAdjacents(2) + meadow.coordinates
            val nearbyTiles = nearbyCoords.mapNotNull { tilesByCoordinates[it] }

            nearbyTiles.forEach { tile ->
                if (canBeBoosted(tile, Simulation.getYearTick()) && tile !in beeHappyTiles) {
                    beeHappyTiles += tile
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
        val plantationplant = plant as? PlantationPlant
        if (plant.type.selfPollination || plantationplant?.disabled ?: false) {
            return false
        } // if self_pollination is true then no need for BEE_HAPPY

        var flag1 = false
        val relBloomPlants = setOf(PlantType.POTATO, PlantType.PUMPKIN)

        if (plant.type in relBloomPlants) {
            val fieldPlant = plant as FieldPlant ?: return false
            val tickAfterSowing = tick() - fieldPlant.lastSowed
            flag1 = tickAfterSowing in plant.type.bloomAfter
        }
        val flag2 = yearTick in plant.type.periods.blooming
        // must be in blooming period now
        return flag1 || flag2
    }

    /**
     * gets the effect of this incident.
     *
     * @return effect value as Double
     */
    fun effect(): Double = effect
}
