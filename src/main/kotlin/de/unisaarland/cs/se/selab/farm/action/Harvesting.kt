package de.unisaarland.cs.se.selab.farm.action

import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.core.Config.FALLOW_TIME
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.farm.Machine
import de.unisaarland.cs.se.selab.tile.Tile

/** Harvest action. */
class Harvesting(tile: Tile, private val machine: Machine, private val tick: Int) : Action(tile) {
    /**
     * execute harvesting
     */
    override fun execute() {
        val plant = requireNotNull(tile.plant) { "no plant" }

        val type = plant.type
        val amount = plant.currentHarvestEstimate
        Logger.logFarmHarvest(machine, amount, plant)
        machine.carriedHarvest[type] =
            machine.carriedHarvest.getOrDefault(type, 0) + amount

        plant.currentHarvestEstimate = 0
        if (tile.category == TileCategory.FIELD) {
            tile.fallowUntil = tick + FALLOW_TIME
            tile.plant = null
        }
        // tick > fallow_until then it is ready for sowing
        // to do: where is the plant removed?
    }
}
