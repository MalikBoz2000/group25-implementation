package de.unisaarland.cs.se.selab.farm.action

import de.unisaarland.cs.se.selab.farm.Machine
import de.unisaarland.cs.se.selab.tile.Tile

/**
 * abstract class action
 */
abstract class Action {
    /**
     * execute method
     */
    abstract fun execute(machine: Machine, tile: Tile)
}