package de.unisaarland.cs.se.selab.farm.action

import de.unisaarland.cs.se.selab.tile.FieldPlant
import de.unisaarland.cs.se.selab.tile.Tile

/** Weeding action. */
class Weeding(tile: Tile, private val tick: Int) : Action(tile) {
    /**
     * execute weeding
     */
    override fun execute() {
        require(tile.plant is FieldPlant) { "Weeding requires FieldPlant" }
        (tile.plant as? FieldPlant)?.lastWeed = tick
    }
}
