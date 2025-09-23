package de.unisaarland.cs.se.selab.handlers

import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.core.Config
import de.unisaarland.cs.se.selab.core.Simulation
import de.unisaarland.cs.se.selab.enums.ActionType
import de.unisaarland.cs.se.selab.enums.IncidentType
import de.unisaarland.cs.se.selab.enums.PlantType
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.environment.incident.BeeHappy
import de.unisaarland.cs.se.selab.tile.Plant
import de.unisaarland.cs.se.selab.tile.Tile
import kotlin.math.abs
import kotlin.math.pow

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
            .filter {
                (it.category == TileCategory.FIELD || it.category == TileCategory.PLANTATION) &&
                    it.plant != null
            }
            .forEach { tile ->
                val plant = tile.plant ?: return@forEach
                val lastHarvestEstimate = plant.currentHarvestEstimate
                if (tile.category == TileCategory.PLANTATION && Simulation.getYearTick() == Config.OCT_FN2) {
                    plant.currentHarvestEstimate = plant.type.initialHarvestEstimate
                } else {
                    calculateSunlightDamage(plant, tile)
                    calculateMoistureDamage(plant, tile)
                    calculateMissedActionsDamage(plant, tile)
                    calculateIncidentDamage(plant, tile)
                }
                if (lastHarvestEstimate != plant.currentHarvestEstimate) {
                    Logger.logHarvestEstimateTileUpdate(
                        tile,
                        abs(lastHarvestEstimate - plant.currentHarvestEstimate),
                        plant
                    )
                }
            }
    }

    private fun calculateSunlightDamage(plant: Plant, tile: Tile) {
        val optimalSunlight = plant.type.optimalSunlight
        val sunlightBeyondComfort = maxOf(0, tile.sunlight - optimalSunlight)

        val damageRate = Config.SUNLIGHT_DAMAGE.pow(sunlightBeyondComfort / Config.SUNLIGHT_DAMAGE_UNIT)
        plant.currentHarvestEstimate = (plant.currentHarvestEstimate * damageRate).toInt()
    }

    private fun calculateMoistureDamage(plant: Plant, tile: Tile) {
        val requiredMoisture = plant.type.requiredMoisture
        val moistureBelowRequired = maxOf(0, requiredMoisture - tile.soilMoisture)

        val damageAmount = Config.MOISTURE_DAMAGE * (moistureBelowRequired / Config.MOISTURE_DAMAGE_UNIT)
        plant.currentHarvestEstimate = maxOf(0, plant.currentHarvestEstimate - damageAmount)
    }

    private fun calculateMissedActionsDamage(plant: Plant, tile: Tile) {
        val missedActions = tile.missedActions
        if (missedActions.isNotEmpty()) {
            Logger.logHarvestEstimateActionsIncomplete(tile, missedActions)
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
                else -> { return }
            }
        }
    }

    private fun applyLateHarvestDamage(plant: Plant) {
        val tick = Simulation.getYearTick()
        val maxHarvestTick = plant.type.periods.harvest.max() // max number tick in preferred period
        when (plant.type) {
            PlantType.POTATO, PlantType.PUMPKIN, PlantType.WHEAT, PlantType.OAT -> {
                applyHarvestDamageOnField(plant, tick, maxHarvestTick)
            }

            else -> {
                applyLateHarvestDamageOnPlantation(plant, tick, maxHarvestTick)
            }
        }
    }

    private fun applyHarvestDamageOnField(plant: Plant, tick: Int, maxHarvestTick: Int) {
        when (plant.type) {
            PlantType.POTATO, PlantType.PUMPKIN -> {
                if (tick == maxHarvestTick) {
                    plant.currentHarvestEstimate == 0
                }
            }

            PlantType.WHEAT, PlantType.OAT -> {
                if (tick == maxHarvestTick || tick == maxHarvestTick + 1) {
                    plant.currentHarvestEstimate =
                        (plant.currentHarvestEstimate * Config.HARVEST_WHEAT_OAT_DAMAGE).toInt()
                }

                if (tick == maxHarvestTick + 2) {
                    plant.currentHarvestEstimate = 0
                }
            }

            else -> {
                return
            }
        }
    }

    private fun applyLateHarvestDamageOnPlantation(plant: Plant, tick: Int, maxHarvestTick: Int) {
        when (plant.type) {
            PlantType.APPLE -> {
                if (tick == maxHarvestTick) {
                    plant.currentHarvestEstimate =
                        (plant.currentHarvestEstimate * Config.HARVEST_APPLE_DAMAGE).toInt()
                }
                if (tick == maxHarvestTick + 1) {
                    plant.currentHarvestEstimate = 0
                }
            }

            PlantType.ALMOND -> {
                if (tick == maxHarvestTick) {
                    plant.currentHarvestEstimate =
                        (plant.currentHarvestEstimate * Config.HARVEST_ALMOND_DAMAGE).toInt()
                }
                if (tick == maxHarvestTick + 1) {
                    plant.currentHarvestEstimate = 0
                }
            }

            PlantType.CHERRY -> {
                if (tick == maxHarvestTick) {
                    plant.currentHarvestEstimate =
                        (plant.currentHarvestEstimate * Config.HARVEST_CHERRY_DAMAGE).toInt()
                }
                if (tick == maxHarvestTick + 1) {
                    plant.currentHarvestEstimate = 0
                }
            }

            PlantType.GRAPE -> {
                applyHarvestDamageForGrape(plant, tick, maxHarvestTick)
            }

            else -> {
                return
            }
        }
    }

    private fun applyHarvestDamageForGrape(plant: Plant, tick: Int, maxHarvestTick: Int) {
        if (plant.type == PlantType.GRAPE) {
            if (tick in maxHarvestTick until maxHarvestTick + 3) {
                plant.currentHarvestEstimate =
                    (plant.currentHarvestEstimate * Config.HARVEST_GRAPE_DAMAGE).toInt()
            }
            if (tick == maxHarvestTick + 3) {
                plant.currentHarvestEstimate = 0
            }
        }

        return
    }
}
