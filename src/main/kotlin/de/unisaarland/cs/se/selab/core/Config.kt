package de.unisaarland.cs.se.selab.core

import de.unisaarland.cs.se.selab.enums.ActionType
import de.unisaarland.cs.se.selab.farm.action.Action
import de.unisaarland.cs.se.selab.farm.action.Cutting
import de.unisaarland.cs.se.selab.farm.action.Harvesting
import de.unisaarland.cs.se.selab.farm.action.Irrigating
import de.unisaarland.cs.se.selab.farm.action.Mowing
import de.unisaarland.cs.se.selab.farm.action.Sowing
import de.unisaarland.cs.se.selab.farm.action.Weeding

/**
 * Configuration object containing constants and mappings used in the simulation.
 */
object Config {
    /**
     * Total number of ticks in a year.
     */
    const val TOTAL_YEAR_TICKS: Int = 24

    /**
     * Sunlight hours per tick table mapping each tick in a year (0-23) to its corresponding sunlight hours.
     */
    val SUNLIGHT_TABLE: Map<Int, Int> = mapOf(
        JAN_FN1 to JAN_SUNLIGHT, JAN_FN2 to JAN_SUNLIGHT,
        FEB_FN1 to FEB_SUNLIGHT, FEB_FN2 to FEB_SUNLIGHT,
        MAR_FN1 to MAR_SUNLIGHT, MAR_FN2 to MAR_SUNLIGHT,
        APR_FN1 to APR_SUNLIGHT, APR_FN2 to APR_SUNLIGHT,
        MAY_FN1 to MAY_SUNLIGHT, MAY_FN2 to MAY_SUNLIGHT,
        JUN_FN1 to JUN_SUNLIGHT, JUN_FN2 to JUN_SUNLIGHT,
        JUL_FN1 to JUL_SUNLIGHT, JUL_FN2 to JUL_SUNLIGHT,
        AUG_FN1 to AUG_SUNLIGHT, AUG_FN2 to AUG_SUNLIGHT,
        SEP_FN1 to SEP_SUNLIGHT, SEP_FN2 to SEP_SUNLIGHT,
        OCT_FN1 to OCT_SUNLIGHT, OCT_FN2 to OCT_SUNLIGHT,
        NOV_FN1 to NOV_SUNLIGHT, NOV_FN2 to NOV_SUNLIGHT,
        DEC_FN1 to DEC_SUNLIGHT, DEC_FN2 to DEC_SUNLIGHT
    )

    /**
     * Actions table mapping each [ActionType] to its corresponding [Action] handler instance.
     */
    val ACTIONS_TABLE: Map<ActionType, Action> = mapOf(
        ActionType.HARVESTING to Harvesting(),
        ActionType.IRRIGATING to Irrigating(),
        ActionType.MOWING to Mowing(),
        ActionType.SOWING to Sowing(),
        ActionType.CUTTING to Cutting(),
        ActionType.WEEDING to Weeding()
    )

    // Directions
    const val N = 0
    const val NE = 45
    const val E = 90
    const val SE = 135
    const val S = 180
    const val SW = 225
    const val W = 270
    const val NW = 315

    // SunlightTable
    const val JAN_FN1 = 1
    const val JAN_FN2 = 2
    const val FEB_FN1 = 3
    const val FEB_FN2 = 4
    const val MAR_FN1 = 5
    const val MAR_FN2 = 6
    const val APR_FN1 = 7
    const val APR_FN2 = 8
    const val MAY_FN1 = 9
    const val MAY_FN2 = 10
    const val JUN_FN1 = 11
    const val JUN_FN2 = 12
    const val JUL_FN1 = 13
    const val JUL_FN2 = 14
    const val AUG_FN1 = 15
    const val AUG_FN2 = 16
    const val SEP_FN1 = 17
    const val SEP_FN2 = 18
    const val OCT_FN1 = 19
    const val OCT_FN2 = 20
    const val NOV_FN1 = 21
    const val NOV_FN2 = 22
    const val DEC_FN1 = 23
    const val DEC_FN2 = 24

    const val JAN_SUNLIGHT = 98
    const val FEB_SUNLIGHT = 112
    const val MAR_SUNLIGHT = 126
    const val APR_SUNLIGHT = 140
    const val MAY_SUNLIGHT = 168
    const val JUN_SUNLIGHT = 168
    const val JUL_SUNLIGHT = 168
    const val AUG_SUNLIGHT = 154
    const val SEP_SUNLIGHT = 126
    const val OCT_SUNLIGHT = 112
    const val NOV_SUNLIGHT = 98
    const val DEC_SUNLIGHT = 84

// penalities
    const val SOW_PENALITY = 0.8
}
