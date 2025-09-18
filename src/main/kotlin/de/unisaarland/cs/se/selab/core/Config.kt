package de.unisaarland.cs.se.selab.core

object Config {
    /**
     * Total number of ticks in a year.
     */
    const val TOTAL_YEAR_TICKS: Int = 24

    /**
     * Sunlight hours per tick table mapping each tick in a year (0-23) to its corresponding sunlight hours.
     */
    val SUNLIGHT_TABLE: Map<Int, Int> = mapOf(
        0 to 98, 1 to 98,
        2 to 112, 3 to 112,
        4 to 126, 5 to 126,
        6 to 140, 7 to 140,
        8 to 168, 9 to 168,
        10 to 168, 11 to 168,
        12 to 168, 13 to 168,
        14 to 154, 15 to 154,
        16 to 126, 17 to 126,
        18 to 112, 19 to 112,
        20 to 98, 21 to 98,
        22 to 84, 23 to 84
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
}