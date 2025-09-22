package de.unisaarland.cs.se.selab.farm.action

import de.unisaarland.cs.se.selab.tile.PlantationPlant
import de.unisaarland.cs.se.selab.tile.Tile

/** Cutting action. */
class Cutting(tile: Tile, private val tick: Int) : Action(tile) {
    /**
     * execute cutting
     */
    override fun execute() {
        require(tile.plant is PlantationPlant) { "Cutting requires PlantationPlant" }
        (tile.plant as? PlantationPlant)?.lastCut = tick
    }
}
