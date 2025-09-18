package de.unisaarland.cs.se.selab.enums

/**
 * Represents the various types of actions or operations that can be performed on plants
 * during their lifecycle in an agricultural or environmental management system.
 * Each action corresponds to a specific activity that can be associated with plant care or harvesting processes.
 *
 * HARVESTING - Action to collect mature crops or parts of a plant.
 * MOWING - Action to trim or cut plants or grass.
 * WEEDING - Action to remove weeds or unwanted plants.
 * CUTTING - Action to cut plant parts such as branches or stems.
 * IRRIGATING - Action to supply water to plants or crops.
 * SOWING - Action to plant seeds in the ground.
 */
enum class ActionType {
    HARVESTING,
    MOWING,
    WEEDING,
    CUTTING,
    IRRIGATING,
    SOWING
}
