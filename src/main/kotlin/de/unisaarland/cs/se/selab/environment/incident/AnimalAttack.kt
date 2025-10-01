package de.unisaarland.cs.se.selab.environment.incident

import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.enums.ActionType
import de.unisaarland.cs.se.selab.enums.IncidentType
import de.unisaarland.cs.se.selab.enums.PlantType
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.tile.Coordinates
import de.unisaarland.cs.se.selab.tile.PlantationPlant
import de.unisaarland.cs.se.selab.tile.Tile

/**
 * Incident type representing an animal attack.
 *
 * animals break out from FOREST tiles within the affected area and attack
 * adjoining FIELD and PLANTATION tiles.
 *
 * @property tilesByCoordinates mapping of coordinates to tiles in the simulation
 */
class AnimalAttack(
    id: Int,
    tick: Int,
    location: Tile,
    val radius: Int,
    incidentType: IncidentType,
    // this effect is constant defined in Constants class
//    val effect: Double,
    private val tilesByCoordinates: Map<Coordinates, Tile>
) : Incident(id, tick, location, incidentType) {

    /**
     * executes the Animal Attack incident.
     *
     * finds all FOREST tiles in range, gets their adjoining FIELD/PLANTATION tiles,
     * applies the attack effects, and logs the impacted tiles.
     */
    override fun execute() {
        val affectedTile = location().coordinates

        val affectedNeighbors = affectedTile.getAdjacents(radius) + affectedTile

        val coordinateToTile = affectedNeighbors.mapNotNull { tilesByCoordinates[it] }

        // must have at least one FOREST (validated earlier, but double check)
        val forests = coordinateToTile.filter { it.category == TileCategory.FOREST }
        if (forests.isEmpty()) return

        val attackedTiles = mutableListOf<Tile>()

        forests.forEach { forest ->
            val adjacentCoords = forest.coordinates.getAdjacents(1) + forest.coordinates
            val nearbyTiles = adjacentCoords.mapNotNull { tilesByCoordinates[it] }

            nearbyTiles.forEach { tile ->
                if (canBeAttacked(tile) && tile !in attackedTiles) {
                    attackedTiles += tile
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
//            plant.lastMowed = tick() + 1

            when (plant.type) {
                PlantType.APPLE, PlantType.ALMOND, PlantType.CHERRY -> {
                    tile.missedActions.remove(ActionType.MOWING)
                    plant.lastMowed = tick() + 1
                }
                else -> {
                    // GRAPE or others → harvest effect handled later in HarvestHandler
                }
            }
        }
    }
}
