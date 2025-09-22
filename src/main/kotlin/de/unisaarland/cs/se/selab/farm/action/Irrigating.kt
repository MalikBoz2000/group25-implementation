package de.unisaarland.cs.se.selab.farm.action

import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.tile.PlantationPlant
import de.unisaarland.cs.se.selab.tile.Tile

/** irrigating action.
 * (plantation disabled ISN'T irrigated)
 * (log outside)
 */
class Irrigating(tile: Tile) : Action(tile) {
    /**
     * execute irrigating
     */
    override fun execute() {
        if (tile.category == TileCategory.PLANTATION && (tile.plant as? PlantationPlant)?.disabled ?: true) return
        tile.soilMoisture = tile.maxSoilMoisture
    }
}
