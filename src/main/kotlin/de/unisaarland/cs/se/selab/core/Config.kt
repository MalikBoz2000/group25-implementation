package de.unisaarland.cs.se.selab.core

/**
 * Configuration object containing constants and mappings used in the simulation.
 */
object Config {
    /**
     * Total number of ticks in a year.
     */
    const val TOTAL_YEAR_TICKS: Int = 24

    /**
     * Maximum number of ticks possible in the simulation.
     */
    const val MAX_TICKS_POSSIBLE: Int = 1000
    const val HUNDRED = 100.0

    /**
     * Direction constants in degrees.
     */
    const val N = 0
    const val NE = 45
    const val E = 90
    const val SE = 135
    const val S = 180
    const val SW = 225
    const val W = 270
    const val NW = 315

    /**
     * First and second half of each month represented as ticks.
     */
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

    /**
     * Mapping of year ticks to sunlight hours.
     */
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

    /**
     * Sunlight hours per tick table mapping each tick in a year (1-24) to its corresponding sunlight hours.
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
     * Constants used in each PlantType.
     */
    const val POTATO_REQUIRED_MOISTURE = 500
    const val POTATO_OPTIMAL_SUNLIGHT = 130
    const val POTATO_INITIAL_HARVEST = 1000000
    const val WHEAT_WEED_START = 4
    const val WHEAT_WEED_END = 10

    const val WHEAT_REQUIRED_MOISTURE = 450
    const val WHEAT_OPTIMAL_SUNLIGHT = 90
    const val WHEAT_INITIAL_HARVEST = 1500000

    const val OAT_REQUIRED_MOISTURE = 300
    const val OAT_OPTIMAL_SUNLIGHT = 90
    const val OAT_INITIAL_HARVEST = 1200000

    const val PUMPKIN_REQUIRED_MOISTURE = 600
    const val PUMPKIN_OPTIMAL_SUNLIGHT = 120
    const val PUMPKIN_INITIAL_HARVEST = 500000

    const val APPLE_REQUIRED_MOISTURE = 100
    const val APPLE_OPTIMAL_SUNLIGHT = 50
    const val APPLE_INITIAL_HARVEST = 1700000

    const val ALMOND_REQUIRED_MOISTURE = 400
    const val ALMOND_OPTIMAL_SUNLIGHT = 130
    const val ALMOND_INITIAL_HARVEST = 800000

    const val CHERRY_REQUIRED_MOISTURE = 150
    const val CHERRY_OPTIMAL_SUNLIGHT = 120
    const val CHERRY_INITIAL_HARVEST = 1200000

    const val GRAPE_REQUIRED_MOISTURE = 250
    const val GRAPE_OPTIMAL_SUNLIGHT = 150
    const val GRAPE_INITIAL_HARVEST = 1200000

    /**
     * Maximum amount of moves that a cloud can do before it stops and dissipates.
     */
    const val MAX_MOVES_CLOUD = 10

    /**
     * Amount of sunlight reduced by a cloud when it is the last move in a tile.
     */
    const val SUNLIGHT_AT_CLOUD_END = 50

    /**
     * Amount of sunlight reduced by a cloud when it is passing by a tile.
     */
    const val SUNLIGHT_AT_CLOUD_MOVE = 3

    /**
     * Amount of water required for the cloud to automatically stop and rain.
     */
    const val AMOUNT_FOR_RAIN = 5000

    /**
     * Pentality for late sowing represented in %.
     */
    const val SOW_PENALITY = 0.8

    const val ORDER_WEEDING = 0
    const val ORDER_CUTTING = 1
    const val ORDER_MOWING = 2
    const val ORDER_IRRIGATING = 3
    const val ORDER_HARVESTING = 4

    /**
     * Fallow time after harvesting.
     */
    const val FALLOW_TIME = 4

    /**
     * Amount of days per tick.
     */
    const val DAYS_IN_TICK = 14

    const val SUNLIGHT_DAMAGE_UNIT = 25
    const val SUNLIGHT_DAMAGE = 0.9
    const val MOISTURE_DAMAGE_UNIT = 100
    const val MOISTURE_DAMAGE = 50

    const val WEEDING_DAMAGE = 0.9
    const val CUTTING_DAMAGE = 0.5
    const val MOWING_DAMAGE = 0.9
    const val HARVEST_WHEAT_OAT_DAMAGE = 0.8
    const val HARVEST_APPLE_DAMAGE = 0.5
    const val HARVEST_ALMOND_DAMAGE = 0.9
    const val HARVEST_CHERRY_DAMAGE = 0.3
    const val HARVEST_GRAPE_DAMAGE = 0.95

    const val ANIMAL_DAMAGE_FIELD_GRAPE = 0.5
    const val ANIMAL_DAMAGE_OTHER = 0.9
}
