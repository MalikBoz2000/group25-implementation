package de.unisaarland.cs.se.selab.farm.action

import de.unisaarland.cs.se.selab.enums.PlantType
import de.unisaarland.cs.se.selab.tile.FieldPlant
import de.unisaarland.cs.se.selab.tile.Tile
import kotlin.math.roundToInt
import de.unisaarland.cs.se.selab.core.Config.SOW_PENALITY

/** Sowing action. */
class Sowing(tile: Tile, private val plantT: PlantType, private val tick: Int) : Action(tile) {
    /**
     * execute sowing
     */
    override fun execute() {
        val max = plantT.sowingPeriod.maxOrNull() ?: error("list empty")
        when (tick) {
            in plantT.sowingPeriod -> {
                tile.plant = FieldPlant(plantT, plantT.initialHarvest, lastSowed = tick)
            }
            max + 1 -> {
                tile.plant = FieldPlant(plantT, (SOW_PENALITY * plantT.initialHarvest).roundToInt(), lastSowed = tick)
            }
            max + 2 -> {
                tile.plant = FieldPlant(plantT, (SOW_PENALITY * SOW_PENALITY * plantT.initialHarvest).roundToInt(), lastSowed = tick)
            }
        }
    }
}
