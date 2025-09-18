package de.unisaarland.cs.se.selab.enums

/**
 * @property requiredMoisture The required moisture level for optimal growth.
 * @property optimalSunlight The amount of sunlight (in hours) needed for optimal growth.
 * @property initialHarvestEstimate An estimation of the initial harvest yield for the plant.
 * @property capabilities The set of actions that can be performed on the plant during its lifecycle.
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
    val capabilities: Set<ActionType>,
    val harvestPeriod: List<Int>,
    val selfPollination: Boolean,
    val bloomingPeriod: List<Int>,
    val mowingPeriod: List<Int>,
    val cuttingPeriod: List<Int>,
    val sowingPeriod: List<Int>
) {
    POTATO()
    // Todo

}
