package de.unisaarland.cs.se.selab.handlers

import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.tile.Tile

/**
 * Handler to compute harvest estimate at end of every tick
 */
class HarvestHandler(private val tilesById: MutableMap<Int, Tile>) {
    /**
     * compute the harvest estimate and log them
     * To be implemented
     */
    public fun printMissedActionsAndHarvestEstimate() {
        tilesById.values
            .filter { it.category == TileCategory.FIELD || it.category == TileCategory.PLANTATION }
            .forEach { tile ->
                if (tile.category == TileCategory.FIELD) {
                    calculateLateSowingDamage(tile)
                    calculateSunlightDamage(tile)
                    calculateMoistureDamage(tile)
                    calculateMissedActionsDamage(tile)
                    calculateIncidentDamage(tile)
                } else {
                    calculateSunlightDamage(tile)
                    calculateMoistureDamage(tile)
                    calculateMissedActionsDamage(tile)
                    calculateIncidentDamage(tile)
                }
            }
    }

    private fun calculateSunlightDamage(tile: Tile): Int {
        return tile.plant?.currentHarvestEstimate ?: 0
    }

    private fun calculateMoistureDamage(tile: Tile): Int {
        return tile.plant?.currentHarvestEstimate ?: 0
    }

    private fun calculateMissedActionsDamage(tile: Tile): Int {
        return tile.plant?.currentHarvestEstimate ?: 0
    }

    private fun calculateLateSowingDamage(tile: Tile): Int {
        return tile.plant?.currentHarvestEstimate ?: 0
    }

    private fun calculateIncidentDamage(tile: Tile): Int {
        return tile.plant?.currentHarvestEstimate ?: 0
    }
}
