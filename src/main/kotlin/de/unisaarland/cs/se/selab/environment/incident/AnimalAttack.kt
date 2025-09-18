package de.unisaarland.cs.se.selab.environment.incident

import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.core.Simulation
import de.unisaarland.cs.se.selab.enums.IncidentType
import de.unisaarland.cs.se.selab.enums.PlantType
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.tile.Coordinates
import de.unisaarland.cs.se.selab.tile.PlantationPlant
import de.unisaarland.cs.se.selab.tile.Tile

/** Animal Attack */
class AnimalAttack(
    id: Int,
    tick: Int,
    location: Tile,
    radius: Int,
    val effect: Double,
    private val tilesByCoordinates: Map<Coordinates, Tile>,
    incidentType: IncidentType
) : Incident(id, tick, location, radius, incidentType) {
    /** executes the animal attack incident  */

    override fun execute() {
        val affectedTile = location().coordinates
        val affectedNeighbors = affectedTile.getAdjacents(radius()) + affectedTile

        val coordinateToTile = affectedNeighbors.mapNotNull { tilesByCoordinates[it] }

        // must have at least one FOREST (validated earlier, but double check)
        val forests = coordinateToTile.filter { it.category == TileCategory.FOREST }
        if (forests.isEmpty()) return

        val attackedTiles = mutableSetOf<Tile>()

        forests.forEach { forest ->
            val adjacentCoords = forest.coordinates.getAdjacents(1) + forest.coordinates
            val nearbyTiles = adjacentCoords.mapNotNull { tilesByCoordinates[it] }

            nearbyTiles.forEach { tile ->
                if (canBeAttacked(tile) && attackedTiles.add(tile)) {
                    applyAttackEffects(tile)
                }
            }
        }

        Logger.logIncident(this, attackedTiles.toMutableList())
    }

    private fun canBeAttacked(tile: Tile): Boolean {
        return tile.category == TileCategory.FIELD || tile.category == TileCategory.PLANTATION
    }

    private fun applyAttackEffects(tile: Tile) {
        tile.incidentsApplied.add(this)

        val plant = tile.plant
        if (plant is PlantationPlant) {
            when (plant.type) {
                PlantType.APPLE, PlantType.ALMOND, PlantType.CHERRY -> {
                    plant.lastMowed = Simulation.getYearTick()
                }
                else -> {
                    // GRAPE or others → harvest effect handled later in HarvestHandler
                }
            }
        }
    }

    fun effect(): Double {
        return TODO("Provide the return value")
    }
}

