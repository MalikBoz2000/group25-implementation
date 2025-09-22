package de.unisaarland.cs.se.selab.farm.action

import de.unisaarland.cs.se.selab.tile.Tile

/**
 * abstract class action
 * todo: logging
 */
abstract class Action(protected val tile: Tile) {
    /**
     * execute method
     */
    abstract fun execute()
}
