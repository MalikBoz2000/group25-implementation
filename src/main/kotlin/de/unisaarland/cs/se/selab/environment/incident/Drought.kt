package de.unisaarland.cs.se.selab.environment.incident

import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.core.Config
import de.unisaarland.cs.se.selab.enums.IncidentType
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.tile.Coordinates
import de.unisaarland.cs.se.selab.tile.FieldPlant
import de.unisaarland.cs.se.selab.tile.PlantationPlant
import de.unisaarland.cs.se.selab.tile.Tile

/**
 * Incident type representing a drought incident.
 *
 * affects all FIELD and PLANTATION tiles in the given radius
 *
 * other tile types (VILLAGE, FOREST, MEADOW, ROAD, FARMSTEAD) are not affected.
 */
class Drought(

    id: Int,
    tick: Int,
    location: Tile,
    radius: Int,
    private val tilesByCoordinates: Map<Coordinates, Tile>,
    incidentType: IncidentType
) : Incident(id, tick, location, radius, incidentType) {

    /**
     * executes the drought incident.
     *
     * - sets soil moisture and harvest estimate to 0.
     * - FIELD: removes plant and sets fallow period.
     * - PLANTATION: removes plant and marks it as permanently disabled.
     * - Logs only FIELD and PLANTATION tiles that were affected.
     */
    override fun execute() {
        val affectedTile = location().coordinates

        val affectedNeighbors = affectedTile.getAdjacents(radius()) + affectedTile

        val coordinateToTile = affectedNeighbors.mapNotNull { coordinate ->
            tilesByCoordinates[coordinate]
        }

        val affectedCrops = coordinateToTile.filter {
            it.category == TileCategory.FIELD || it.category == TileCategory.PLANTATION
        }

        if (affectedCrops.isEmpty()) {
            Logger.logIncident(this, mutableListOf())
            return
        }

        val changedTiles = mutableSetOf<Tile>() // we only collect tiles that actually changed

        affectedCrops.forEach { tile ->
            val changed = when (tile.category) {
                TileCategory.FIELD -> applyDroughtToField(tile)
                TileCategory.PLANTATION -> applyDroughtToPlantation(tile)
                else -> false
            }
            if (changed) changedTiles.add(tile)
        }

        Logger.logIncident(this, changedTiles.toMutableList())
    }
    private fun applyDroughtToField(tile: Tile): Boolean {
        if (tile.plant == null && tile.soilMoisture == 0) return false

        tile.soilMoisture = 0
        tile.plant?.currentHarvestEstimate = 0

        if (tile.plant is FieldPlant) {
            val field = (tile.plant ?: error("it can not be null "))as FieldPlant
            field.fallowUntil = tick() + Config.FALLOW_TIME
        }

        tile.plant = null
        return true
    }

    private fun applyDroughtToPlantation(tile: Tile): Boolean {
        if (tile.plant !is PlantationPlant) {
            return false
        }
        val plantation = (tile.plant ?: error("it can not be null ")) as PlantationPlant
        if (plantation.disabled) return false

        tile.soilMoisture = 0
        tile.plant?.currentHarvestEstimate = 0
        plantation.disabled = true
        tile.plant = null
        return true
    }
}
