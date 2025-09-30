package de.unisaarland.cs.se.selab.enums

import de.unisaarland.cs.se.selab.core.Config
import de.unisaarland.cs.se.selab.core.Config.WHEAT_WEED_END
import de.unisaarland.cs.se.selab.core.Config.WHEAT_WEED_START

/**
 * Represents different types of plants with their specific properties.
 *
 * @property requiredMoisture The required moisture level for optimal growth.
 * @property optimalSunlight The amount of sunlight (in hours) needed for optimal growth.
 * @property initialHarvestEstimate An estimation of the initial harvest yield for the plant.
 * @property selfPollination Indicates if the plant is capable of self-pollination.
 * @property periods Represents the various periods relevant to the plant's lifecycle.
 */
enum class PlantType(
    val requiredMoisture: Int,
    val optimalSunlight: Int,
    val initialHarvestEstimate: Int,
    val selfPollination: Boolean = false,
    val weedAfter: List<Int> = emptyList(),
    val bloomAfter: List<Int> = emptyList(),
    val periods: Periods = Periods()
) {
    POTATO(
        requiredMoisture = Config.POTATO_REQUIRED_MOISTURE,
        optimalSunlight = Config.POTATO_OPTIMAL_SUNLIGHT,
        initialHarvestEstimate = Config.POTATO_INITIAL_HARVEST,
        weedAfter = (2..24 step 2).toList(),
        bloomAfter = (4..4).toList(),
        periods = Periods(
            harvest = (Config.SEP_FN1..Config.OCT_FN2).toList(),
            sowing = (Config.APR_FN1..Config.MAY_FN2).toList()
        ),
    ),
    WHEAT(
        requiredMoisture = Config.WHEAT_REQUIRED_MOISTURE,
        optimalSunlight = Config.WHEAT_OPTIMAL_SUNLIGHT,
        initialHarvestEstimate = Config.WHEAT_INITIAL_HARVEST,
        weedAfter = listOf(WHEAT_WEED_START, WHEAT_WEED_END),
        periods = Periods(
            harvest = (Config.JUN_FN1..Config.JUL_FN1).toList(),
            blooming = (Config.MAY_FN1..Config.MAY_FN1).toList(),
            sowing = (Config.OCT_FN1..Config.OCT_FN2).toList()
        ),
        selfPollination = true,

    ),
    OAT(
        requiredMoisture = Config.OAT_REQUIRED_MOISTURE,
        optimalSunlight = Config.OAT_OPTIMAL_SUNLIGHT,
        initialHarvestEstimate = Config.OAT_INITIAL_HARVEST,
        weedAfter = (1..3).toList(),
        periods = Periods(
            harvest = (Config.JUL_FN1..Config.AUG_FN2).toList(),
            sowing = (Config.MAR_FN2..Config.MAR_FN2).toList()
        ),
        selfPollination = true,
    ),
    PUMPKIN(
        requiredMoisture = Config.PUMPKIN_REQUIRED_MOISTURE,
        optimalSunlight = Config.PUMPKIN_OPTIMAL_SUNLIGHT,
        initialHarvestEstimate = Config.PUMPKIN_INITIAL_HARVEST,
        weedAfter = (2..24 step 2).toList(),
        bloomAfter = (3..4).toList(),
        periods = Periods(
            harvest = (Config.SEP_FN1..Config.OCT_FN2).toList(),
            sowing = (Config.MAY_FN2..Config.JUN_FN2).toList()
        ),
    ),
    APPLE(
        requiredMoisture = Config.APPLE_REQUIRED_MOISTURE,
        optimalSunlight = Config.APPLE_OPTIMAL_SUNLIGHT,
        initialHarvestEstimate = Config.APPLE_INITIAL_HARVEST,
        periods = Periods(
            harvest = (Config.SEP_FN1..Config.OCT_FN1).toList(),
            blooming = (Config.APR_FN2..Config.MAY_FN1).toList(),
            cutting = listOf(Config.NOV_FN1, Config.NOV_FN2, Config.FEB_FN1, Config.FEB_FN2),
            mowing = listOf(Config.JUN_FN1, Config.SEP_FN1)
        ),
    ),
    GRAPE(
        selfPollination = true,
        requiredMoisture = Config.GRAPE_REQUIRED_MOISTURE,
        optimalSunlight = Config.GRAPE_OPTIMAL_SUNLIGHT,
        initialHarvestEstimate = Config.GRAPE_INITIAL_HARVEST,
        periods = Periods(
            harvest = listOf(Config.SEP_FN1),
            blooming = (Config.JUN_FN2..Config.JUL_FN1).toList(),
            cutting = listOf(Config.JUL_FN2, Config.AUG_FN1, Config.AUG_FN2),
            mowing = listOf(Config.APR_FN1, Config.JUL_FN1)
        ),
    ),
    ALMOND(
        requiredMoisture = Config.ALMOND_REQUIRED_MOISTURE,
        optimalSunlight = Config.ALMOND_OPTIMAL_SUNLIGHT,
        initialHarvestEstimate = Config.ALMOND_INITIAL_HARVEST,
        periods = Periods(
            harvest = (Config.AUG_FN2..Config.OCT_FN1).toList(),
            blooming = (Config.FEB_FN2..Config.MAR_FN1).toList(),
            cutting = listOf(Config.NOV_FN1, Config.NOV_FN2, Config.FEB_FN1, Config.FEB_FN2),
            mowing = listOf(Config.JUN_FN1, Config.SEP_FN1)
        ),

    ),
    CHERRY(
        requiredMoisture = Config.CHERRY_REQUIRED_MOISTURE,
        optimalSunlight = Config.CHERRY_OPTIMAL_SUNLIGHT,
        initialHarvestEstimate = Config.CHERRY_INITIAL_HARVEST,
        periods = Periods(
            harvest = (Config.JUL_FN1..Config.JUL_FN2).toList(),
            blooming = (Config.APR_FN2..Config.MAY_FN1).toList(),
            cutting = listOf(Config.NOV_FN1, Config.NOV_FN2, Config.FEB_FN1, Config.FEB_FN2),
            mowing = listOf(Config.JUN_FN1)
        ),
    );

    /**
     * Represents all possible periods for a plant.
     *
     * @property harvest List of fortnights (Ticks) when the plant can be harvested.
     * @property blooming List of fortnights (Ticks) when the plant blooms.
     * @property mowing List of fortnights (Ticks) when the plant can be mowed.
     * @property cutting List of fortnights (Ticks) when the plant can be cut.
     * @property sowing List of fortnights (Ticks) when the plant can be sown.
     */
    data class Periods(
        val harvest: List<Int> = emptyList(),
        val blooming: List<Int> = (Config.JAN_FN1..Config.DEC_FN2).toList(),
        val mowing: List<Int> = emptyList(),
        val cutting: List<Int> = emptyList(),
        val sowing: List<Int> = emptyList()
    )
}
