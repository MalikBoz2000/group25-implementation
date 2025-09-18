package de.unisaarland.cs.se.selab.enums

import de.unisaarland.cs.se.selab.core.Config

/**
 * Represents different types of plants with their specific properties.
 *
 * @property requiredMoisture The required moisture level for optimal growth.
 * @property optimalSunlight The amount of sunlight (in hours) needed for optimal growth.
 * @property initialHarvestEstimate An estimation of the initial harvest yield for the plant.
 * @property harvestPeriod The list of fortnights (represented as a Tick) in which the plant can be harvested.
 * @property selfPollination Indicates if the plant is capable of self-pollination.
 * @property bloomingPeriod The list of fortnights (represented as a Tick) in which the plant blooms.
 * @property mowingPeriod The list of fortnights (represented as a Tick) in which the plant can be mowed.
 * @property cuttingPeriod The list of fortnights (represented as a Tick) in which the plant can be cut.
 * @property sowingPeriod The list of fortnights (represented as a Tick) in which the plant can be sown.
 */
enum class PlantType(
    val requiredMoisture: Int,
    val optimalSunlight: Int,
    val initialHarvestEstimate: Int,
    val harvestPeriod: List<Int> = emptyList(),
    val selfPollination: Boolean = false,
    val bloomingPeriod: List<Int> = (Config.JAN_FN1..Config.DEC_FN2).toList(),
    val mowingPeriod: List<Int> = emptyList(),
    val cuttingPeriod: List<Int> = emptyList(),
    val sowingPeriod: List<Int> = emptyList(),
) {
    POTATO(
        requiredMoisture = Config.POTATO_REQUIRED_MOISTURE,
        optimalSunlight = Config.POTATO_OPTIMAL_SUNLIGHT,
        initialHarvestEstimate = Config.POTATO_INITIAL_HARVEST,
        harvestPeriod = (Config.SEP_FN1..Config.OCT_FN2).toList(),
        bloomingPeriod = (Config.JUN_FN1..Config.JUL_FN1).toList(),
        sowingPeriod = (Config.APR_FN1..Config.MAY_FN2).toList()
    ),
    WHEAT(
        requiredMoisture = Config.WHEAT_REQUIRED_MOISTURE,
        optimalSunlight = Config.WHEAT_OPTIMAL_SUNLIGHT,
        initialHarvestEstimate = Config.WHEAT_INITIAL_HARVEST,
        harvestPeriod = (Config.JUN_FN1..Config.JUL_FN1).toList(),
        bloomingPeriod = (Config.MAY_FN1..Config.MAY_FN1).toList(),
        selfPollination = true,
        sowingPeriod = (Config.OCT_FN1..Config.OCT_FN2).toList()
    ),
    OAT(
        requiredMoisture = Config.OAT_REQUIRED_MOISTURE,
        optimalSunlight = Config.OAT_OPTIMAL_SUNLIGHT,
        initialHarvestEstimate = Config.OAT_INITIAL_HARVEST,
        harvestPeriod = (Config.JUL_FN1..Config.AUG_FN2).toList(),
        selfPollination = true,
        sowingPeriod = (Config.MAR_FN1..Config.MAR_FN1).toList()
    ),
    PUMPKIN(
        requiredMoisture = Config.PUMPKIN_REQUIRED_MOISTURE,
        optimalSunlight = Config.PUMPKIN_OPTIMAL_SUNLIGHT,
        initialHarvestEstimate = Config.PUMPKIN_INITIAL_HARVEST,
        harvestPeriod = (Config.SEP_FN1..Config.OCT_FN2).toList(),
        bloomingPeriod = (Config.AUG_FN1..Config.AUG_FN2).toList(),
        sowingPeriod = (Config.MAY_FN2..Config.JUN_FN2).toList()
    ),
    APPLE(
        requiredMoisture = Config.APPLE_REQUIRED_MOISTURE,
        optimalSunlight = Config.APPLE_OPTIMAL_SUNLIGHT,
        initialHarvestEstimate = Config.APPLE_INITIAL_HARVEST,
        harvestPeriod = (Config.SEP_FN1..Config.OCT_FN1).toList(),
        bloomingPeriod = (Config.APR_FN2..Config.MAY_FN1).toList(),
        cuttingPeriod = (Config.NOV_FN1..Config.NOV_FN2).toList(),
        mowingPeriod = listOf(Config.JUN_FN1, Config.SEP_FN1)
    ),
    ALMOND(
        requiredMoisture = Config.ALMOND_REQUIRED_MOISTURE,
        optimalSunlight = Config.ALMOND_OPTIMAL_SUNLIGHT,
        initialHarvestEstimate = Config.ALMOND_INITIAL_HARVEST,
        harvestPeriod = (Config.AUG_FN2..Config.OCT_FN1).toList(),
        bloomingPeriod = (Config.FEB_FN2..Config.MAR_FN1).toList(),
        cuttingPeriod = (Config.NOV_FN1..Config.SEP_FN2).toList(),
        mowingPeriod = listOf(Config.JUN_FN1, Config.SEP_FN1)
    ),
    CHERRY(
        requiredMoisture = Config.CHERRY_REQUIRED_MOISTURE,
        optimalSunlight = Config.CHERRY_OPTIMAL_SUNLIGHT,
        initialHarvestEstimate = Config.CHERRY_INITIAL_HARVEST,
        harvestPeriod = (Config.JUN_FN2..Config.JUL_FN2).toList(),
        bloomingPeriod = (Config.APR_FN2..Config.MAY_FN1).toList(),
        cuttingPeriod = (Config.NOV_FN1..Config.FEB_FN2).toList(),
        mowingPeriod = listOf(Config.JUN_FN1)
    ),
    GRAPE(
        requiredMoisture = Config.GRAPE_REQUIRED_MOISTURE,
        optimalSunlight = Config.GRAPE_OPTIMAL_SUNLIGHT,
        initialHarvestEstimate = Config.GRAPE_INITIAL_HARVEST,
        harvestPeriod = listOf(Config.SEP_FN1),
        bloomingPeriod = (Config.JUN_FN2..Config.JUL_FN1).toList(),
        cuttingPeriod = listOf(Config.JUL_FN2, Config.AUG_FN1, Config.AUG_FN2),
        mowingPeriod = listOf(Config.APR_FN1, Config.JUL_FN1)
    )
}
