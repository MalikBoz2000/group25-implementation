package de.unisaarland.cs.se.selab.farm.action

import de.unisaarland.cs.se.selab.tile.PlantationPlant
import de.unisaarland.cs.se.selab.tile.Tile

/** mowing action. */
class Mowing(tile: Tile, private val tick: Int) : Action(tile) {
    /**
     * execute mowing
     */
    override fun execute() {
        require(tile.plant is PlantationPlant) { "Mowing requires PlantationPlant" }
        (tile.plant as? PlantationPlant)?.lastMowed = tick
    }
}
