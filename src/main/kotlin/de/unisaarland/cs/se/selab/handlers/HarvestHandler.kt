package de.unisaarland.cs.se.selab.handlers

import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.core.Config
import de.unisaarland.cs.se.selab.core.Config.FALLOW_TIME
import de.unisaarland.cs.se.selab.core.Config.NOV_FN1
import de.unisaarland.cs.se.selab.core.Config.ORDER_CUTTING
import de.unisaarland.cs.se.selab.core.Config.ORDER_HARVESTING
import de.unisaarland.cs.se.selab.core.Config.ORDER_IRRIGATING
import de.unisaarland.cs.se.selab.core.Config.ORDER_MOWING
import de.unisaarland.cs.se.selab.core.Config.ORDER_WEEDING
import de.unisaarland.cs.se.selab.core.Config.SOW_PENALITY
import de.unisaarland.cs.se.selab.core.Simulation
import de.unisaarland.cs.se.selab.enums.ActionType
import de.unisaarland.cs.se.selab.enums.IncidentType
import de.unisaarland.cs.se.selab.enums.PlantType
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.environment.incident.BeeHappy
import de.unisaarland.cs.se.selab.tile.FieldPlant
import de.unisaarland.cs.se.selab.tile.Plant
import de.unisaarland.cs.se.selab.tile.PlantationPlant
import de.unisaarland.cs.se.selab.tile.Tile
import kotlin.math.min
import kotlin.math.pow

/**
 * Handler to compute harvest estimate at end of every tick
 */
class HarvestHandler(private val tilesById: MutableMap<Int, Tile>) {
    private val estimateAtTickStart: MutableMap<Int, Int> = mutableMapOf()

    /**
     * compute the harvest estimate and log them
     * To be implemented
     */
    fun printMissedActionsAndHarvestEstimate(tick: Int) {
        if (tick != 0) recordPreviousHarvest(tilesById.values.toList())
        tilesById.values
            .filter {
                (it.category == TileCategory.FIELD || it.category == TileCategory.PLANTATION) &&
                    it.plant != null
            }
            .forEach { tile ->
                val plant = tile.plant ?: return@forEach

                calculateLateSowingDamage(plant, tile, tick)
                calculateSunlightDamage(plant, tile)
                calculateMoistureDamage(plant, tile, tick)
                calculateMissedActionsDamage(plant, tile)
                calculateIncidentDamage(plant, tile)

                val isPlantationDisabledByDrought = plant is PlantationPlant && plant.disabled
                val shouldLogPlantations = tile.category == TileCategory.PLANTATION && !isPlantationDisabledByDrought &&
                    tick == NOV_FN1

                if (tile.missedActions.contains(ActionType.HARVESTING) &&
                    (estimateAtTickStart[tile.id] != plant.currentHarvestEstimate || shouldLogPlantations)
                ) {
                    Logger.logHarvestEstimateTileUpdate(
                        tile,
                        plant.currentHarvestEstimate,
                        plant
                    )
                }

                tile.missedActions.clear()
                tile.incidentsApplied.clear()
            }
    }

    /**
     * Applies harvesting damage to plantations where the period had passed
     */
    fun applySimStartPlantationPenalities() {
        val yearTick = Simulation.getYearTick()
        tilesById.values
            .filter { tile -> tile.category == TileCategory.PLANTATION && tile.plant != null }
            .forEach { tile ->
                tile.plant?.let { plant ->
                    estimateAtTickStart[tile.id] = plant.currentHarvestEstimate
                    val maxHarvestTick = plant.type.periods.harvest.max()
                    if (yearTick >= maxHarvestTick) applyLateHarvestDamage(plant, min(3, yearTick - maxHarvestTick - 1))
                }
            }
    }

    /**
     * record the harvest estimate at start of the tick on every tile(before any actions)
     */
    fun recordPreviousHarvest(tiles: List<Tile>) {
        tiles.forEach { tile ->
            estimateAtTickStart[tile.id] = tile.plant?.currentHarvestEstimate ?: 0
        }
    }

    private fun calculateLateSowingDamage(plant: Plant, tile: Tile, tick: Int) {
        if (tile.category == TileCategory.FIELD) {
            val fieldPlant = plant as? FieldPlant ?: return
            if (fieldPlant.lastSowed == tick) {
                val maxp = fieldPlant.type.periods.sowing.max()
                if (tick == maxp + 1) {
                    plant.currentHarvestEstimate = (plant.currentHarvestEstimate * SOW_PENALITY).toInt()
                } else if (tick == maxp + 2) {
                    plant.currentHarvestEstimate = (plant.currentHarvestEstimate * SOW_PENALITY * SOW_PENALITY).toInt()
                }
            }
        }
    }

    private fun calculateSunlightDamage(plant: Plant, tile: Tile) {
        val optimalSunlight = plant.type.optimalSunlight
        val sunlightBeyondComfort = maxOf(0, tile.sunlight - optimalSunlight)
        val damageRate = Config.SUNLIGHT_DAMAGE.pow(sunlightBeyondComfort / Config.SUNLIGHT_DAMAGE_UNIT)
        plant.currentHarvestEstimate = (plant.currentHarvestEstimate * damageRate).toInt()
    }

    private fun calculateMoistureDamage(plant: Plant, tile: Tile, tick: Int) {
        val requiredMoisture = plant.type.requiredMoisture
        val moistureBelowRequired = maxOf(0, requiredMoisture - tile.soilMoisture)

        val damageAmount = Config.MOISTURE_DAMAGE * (moistureBelowRequired / Config.MOISTURE_DAMAGE_UNIT)
        if (tile.soilMoisture == 0) {
            plant.currentHarvestEstimate = 0
            if (tile.category == TileCategory.FIELD) {
                tile.plant = null
                tile.fallowUntil = tick + FALLOW_TIME
            }
            plant.dead = true
            return
        }
        plant.currentHarvestEstimate = maxOf(0, plant.currentHarvestEstimate - damageAmount)
    }

    private fun calculateMissedActionsDamage(plant: Plant, tile: Tile) {
        val actionOrder = mapOf(
            ActionType.WEEDING to ORDER_WEEDING,
            ActionType.CUTTING to ORDER_CUTTING,
            ActionType.MOWING to ORDER_MOWING,
            ActionType.IRRIGATING to ORDER_IRRIGATING,
            ActionType.HARVESTING to ORDER_HARVESTING
        )

        val missedActions = tile.missedActions
        val sortedMissedActions = missedActions.sortedBy { actionOrder[it] }.toMutableList()

        if (missedActions.isNotEmpty()) {
            Logger.logHarvestEstimateActionsIncomplete(tile, sortedMissedActions)
        } else {
            return
        }

        if (tile.category == TileCategory.FIELD) {
            if (ActionType.WEEDING in missedActions) {
                plant.currentHarvestEstimate = (plant.currentHarvestEstimate * Config.WEEDING_DAMAGE).toInt()
            }

            if (ActionType.HARVESTING in missedActions) {
                applyLateHarvestDamage(plant)
            }
        } else {
            if (ActionType.CUTTING in missedActions) {
                plant.currentHarvestEstimate = (plant.currentHarvestEstimate * Config.CUTTING_DAMAGE).toInt()
            }
            if (ActionType.MOWING in missedActions) {
                plant.currentHarvestEstimate = (plant.currentHarvestEstimate * Config.MOWING_DAMAGE).toInt()
            }
            if (ActionType.HARVESTING in missedActions) {
                applyLateHarvestDamage(plant)
            }
        }
    }

    private fun calculateIncidentDamage(plant: Plant, tile: Tile) {
        tile.incidentsApplied.forEach { incident ->
            when (incident.incidentType()) {
                IncidentType.ANIMAL_ATTACK -> {
                    if (tile.category == TileCategory.FIELD || plant.type == PlantType.GRAPE) {
                        plant.currentHarvestEstimate =
                            (plant.currentHarvestEstimate * Config.ANIMAL_DAMAGE_FIELD_GRAPE).toInt()
                    } else {
                        plant.currentHarvestEstimate =
                            (plant.currentHarvestEstimate * Config.ANIMAL_DAMAGE_OTHER).toInt()
                    }
                }
                IncidentType.BEE_HAPPY -> {
                    if (incident !is BeeHappy) { return }
                    if (plant.type in listOf(PlantType.PUMPKIN, PlantType.APPLE, PlantType.ALMOND, PlantType.CHERRY)) {
                        plant.currentHarvestEstimate += plant.currentHarvestEstimate * incident.effect().toInt()
                    }
                }

                IncidentType.DROUGHT -> {
                    handleDrought(plant, tile)
                }
                else -> { return }
            }
        }
    }

    private fun handleDrought(plant: Plant, tile: Tile) {
        plant.currentHarvestEstimate = 0
        if (tile.category == TileCategory.FIELD) {
            tile.plant = null
        }
    }

    private fun applyLateHarvestDamage(plant: Plant, diffInTime: Int = 0) {
        when (plant.type) {
            PlantType.POTATO, PlantType.PUMPKIN, PlantType.WHEAT, PlantType.OAT -> {
                applyHarvestDamageOnField(plant, diffInTime)
            }

            else -> {
                applyLateHarvestDamageOnPlantation(plant, diffInTime)
            }
        }
    }

    private fun applyHarvestDamageOnField(plant: Plant, diffInTime: Int = 0) {
        when (plant.type) {
            PlantType.POTATO, PlantType.PUMPKIN -> {
                if (diffInTime >= 0) {
                    plant.currentHarvestEstimate = 0
                }
            }

            PlantType.WHEAT, PlantType.OAT -> {
                if (diffInTime == 0 || diffInTime == 1) {
                    plant.currentHarvestEstimate =
                        (plant.currentHarvestEstimate * Config.HARVEST_WHEAT_OAT_DAMAGE.pow(diffInTime + 1)).toInt()
                }

                if (diffInTime >= 2) {
                    plant.currentHarvestEstimate = 0
                }
            }

            else -> {
                return
            }
        }
    }

    private fun applyLateHarvestDamageOnPlantation(
        plant: Plant,
        diffInTime: Int = 0
    ) {
        when (plant.type) {
            PlantType.APPLE -> {
                if (diffInTime == 0) {
                    plant.currentHarvestEstimate =
                        (plant.currentHarvestEstimate * Config.HARVEST_APPLE_DAMAGE).toInt()
                }
                if (diffInTime >= 1) {
                    plant.currentHarvestEstimate = 0
                }
            }

            PlantType.ALMOND -> {
                if (diffInTime == 0) {
                    plant.currentHarvestEstimate =
                        (plant.currentHarvestEstimate * Config.HARVEST_ALMOND_DAMAGE).toInt()
                }
                if (diffInTime >= 1) {
                    plant.currentHarvestEstimate = 0
                }
            }

            PlantType.CHERRY -> {
                if (diffInTime == 0) {
                    plant.currentHarvestEstimate =
                        (plant.currentHarvestEstimate * Config.HARVEST_CHERRY_DAMAGE).toInt()
                }
                if (diffInTime >= 1) {
                    plant.currentHarvestEstimate = 0
                }
            }

            PlantType.GRAPE -> {
                applyHarvestDamageForGrape(plant, diffInTime)
            }

            else -> {
                return
            }
        }
    }

    private fun applyHarvestDamageForGrape(plant: Plant, diffInTime: Int = 0) {
        if (plant.type == PlantType.GRAPE) {
            if (diffInTime in 0..2) {
                plant.currentHarvestEstimate =
                    (plant.currentHarvestEstimate * Config.HARVEST_GRAPE_DAMAGE.pow(diffInTime + 1)).toInt()
            }
            if (diffInTime >= 3) {
                plant.currentHarvestEstimate = 0
            }
        }

        return
    }
}
