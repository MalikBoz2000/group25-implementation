package de.unisaarland.cs.se.selab.enums

import de.unisaarland.cs.se.selab.core.Config

/**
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
    val harvestPeriod: IntRange,
    val selfPollination: Boolean = false,
    val bloomingPeriod: IntRange = IntRange.EMPTY,
    val mowingPeriod: IntRange = IntRange.EMPTY,
    val cuttingPeriod: IntRange = IntRange.EMPTY,
    val sowingPeriod: IntRange = IntRange.EMPTY,
) {
    POTATO(
        requiredMoisture = Config.POTATO_REQUIRED_MOISTURE,
        optimalSunlight = Config.POTATO_OPTIMAL_SUNLIGHT,
        initialHarvestEstimate = Config.POTATO_INITIAL_HARVEST,
        harvestPeriod = Config.SEP_FN1..Config.OCT_FN2,
        bloomingPeriod = Config.JUN_FN1..Config.JUL_FN1,
        sowingPeriod = Config.APR_FN1..Config.MAY_FN2
    ),
    WHEAT(
        requiredMoisture = Config.WHEAT_REQUIRED_MOISTURE,
        optimalSunlight = Config.WHEAT_OPTIMAL_SUNLIGHT,
        initialHarvestEstimate = Config.WHEAT_INITIAL_HARVEST,
        harvestPeriod = Config.JUN_FN1..Config.JUL_FN1,
        bloomingPeriod = Config.MAY_FN1..Config.MAY_FN1,
        selfPollination = true,
        sowingPeriod = Config.OCT_FN1..Config.OCT_FN2
    ),
    OAT(
        requiredMoisture = Config.OAT_REQUIRED_MOISTURE,
        optimalSunlight = Config.OAT_OPTIMAL_SUNLIGHT,
        initialHarvestEstimate = Config.OAT_INITIAL_HARVEST,
        harvestPeriod = Config.JUL_FN1..Config.AUG_FN2,
        selfPollination = true,
        bloomingPeriod = Config.,
        sowingPeriod = Config.MAR_FN1..Config.MAR_FN1
    ),
    PUMPKIN(
        requiredMoisture = Config.PUMPKIN_REQUIRED_MOISTURE,
        optimalSunlight = Config.PUMPKIN_OPTIMAL_SUNLIGHT,
        initialHarvestEstimate = Config.PUMPKIN_INITIAL_HARVEST,
        harvestPeriod = Config.OCT_FN1..Config.OCT_FN2,
        bloomingPeriod = Config.JUL_FN1..Config.AUG_FN2,
        sowingPeriod = Config.MAY_FN2..Config.JUN_FN2
    ),
    APPLE(1700000),
    ALMOND(800000),
    CHERRY(1200000),
    GRAPE(1200000);


    fun initialHarvestEstimate(): Int = initialHarvestEstimate
}
