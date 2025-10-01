package de.unisaarland.cs.se.selab.handlers
import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.Logger.logCloudRain
import de.unisaarland.cs.se.selab.core.Config
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.environment.Cloud
import de.unisaarland.cs.se.selab.parser.SimulationData
import de.unisaarland.cs.se.selab.tile.Tile
import kotlin.math.max
import kotlin.math.min

/**
 * Handler class responsible for managing all cloud-related simulation logic.
 *
 * Responsibilities:
 * - Updating cloud states during each tick.
 * - Handles cloud movement in order Rain, Move and Dissipation
 * Clouds are always processed in ascending order of their IDs.
 * When two clouds merge, a new cloud is created with a new ID
 * (the next available maximum ID). This cloud is then scheduled
 * for further processing within the same tick after all smaller-ID clouds.
 */
class CloudHandler(private val cloudsById: MutableMap<Int, Cloud>) {

    /**
     * Entry point for updating cloud states during a simulation tick.
     * Processing order:
     * - Clouds are placed into a queue sorted by ID.
     * - Each cloud is processed in turn, with newly created clouds
     *   (via merging) inserted into the queue at the appropriate position.
     * - After movement and raining, sunlight reduction is applied
     *   to affected tiles.
     * - At the end, cloud positions and sunlight values are logged
     *   for FIELD and PLANTATION tiles.
     */
    fun updateClouds() {
//        val cloudsOnVillage = cloudsById.values.filter { it.location.category == TileCategory.VILLAGE }
//        cloudsOnVillage.forEach { cloud -> // Handles clouds that gets parsed on Village Tile
// //            Logger.logCloudStuck(cloud, cloud.location)
//            dissipate(cloud)
//        }
        val cloudQueue = ArrayDeque(cloudsById.keys.sorted())

        while (cloudQueue.isNotEmpty()) { // Check if the cloud exists
            val cloudId = cloudQueue.removeFirst()
            val cloud = cloudsById[cloudId] ?: continue
            if (cloud.location.category == TileCategory.VILLAGE) {
                dissipate(cloud)
            }
            val newCloudId = processCloud(cloud)
            if (newCloudId != null) {
                val newCloudIndex = cloudQueue.indexOfFirst { it > newCloudId }
                if (newCloudIndex == -1) {
                    cloudQueue.addLast(newCloudId)
                } else {
                    cloudQueue.add(newCloudIndex, newCloudId)
                }
            }
        }
        // After all the cloud Movements have been done !
        val cloudListAfterMove = cloudsById.values.sortedBy { it.location.id }
        cloudListAfterMove.forEach { cloud ->
            reduceSunlight(cloud.location, Config.SUNLIGHT_AT_CLOUD_END)
        }

        val fieldAndPlantation = cloudListAfterMove.filter { cloud ->
            cloud.location.category == TileCategory.FIELD || cloud.location.category == TileCategory.PLANTATION
        }

        fieldAndPlantation.forEach { cloud ->
            Logger.logCloudPosition(cloud, cloud.location, cloud.location.sunlight)
        }
    }

    /**
     * Processes a single cloud for this tick.
     * @return new cloud ID if merged, null otherwise
     */
    private fun processCloud(cloud: Cloud): Int? {
        cloud.moveCount = 0

        var currentCloud: Cloud? = cloud
        while (currentCloud != null && currentCloud.moveCount < Config.MAX_MOVES_CLOUD) { // Should be 10
            val possibleNewCloud =
                handleCloudStep(currentCloud) ?: // cloud dissipated or got stuck, so its turn is over.
                    return null
            if (possibleNewCloud != currentCloud) { // Handle Merge Case
                return possibleNewCloud.id
            }
            currentCloud = possibleNewCloud
        }
        cloud.duration++
        // Check if there is still duration left for the cloud
        if (cloud.maxDuration != -1 && cloud.duration >= cloud.maxDuration) {
            dissipate(cloud)
            Logger.logDissipation(cloud, cloud.location)
        }
        return null
    }

    /**
     * Executes one step of a cloud:
     * - Rain → Move → Merge / Stuck / Normal move → Rain again.
     * @return resulting cloud, or null if dissipated
     */
    private fun handleCloudStep(cloud: Cloud): Cloud? {
        val currentTile = cloud.location
        cloud.moveCount++

        // Rain check before moving

        if (canRain(cloud, currentTile)) {
            val amountRained = rain(cloud, currentTile)
            logCloudRain(cloud, currentTile, amountRained)
            if (shouldDissipate(cloud)) { // dissipate only if empty
                dissipate(cloud)
                Logger.logDissipation(cloud, cloud.location)
                return null
            }
        }

        val targetTile: Tile = canMove(cloud) ?: return cloud
        // Handle move outcome.
        val otherCloud = getAdjacentCloud(targetTile)
        var cloudAfterMove: Cloud?

        when {
            otherCloud != null -> {
                val newCloud = merge(cloud, otherCloud)
                Logger.logCloudMovement(cloud, cloud.waterAmount, cloud.location, otherCloud.location)
                reduceSunlight(cloud.location, Config.SUNLIGHT_AT_CLOUD_MOVE)
                Logger.logCloudUnion(
                    otherCloud,
                    cloud,
                    newCloud,
                    newCloud.waterAmount,
                    newCloud.maxDuration,
                    newCloud.location
                )
                dissipate(cloud)
                dissipate(otherCloud)
                cloudsById[newCloud.id] = newCloud
                cloudAfterMove = newCloud
            }

            targetTile.category == TileCategory.VILLAGE -> {
                Logger.logCloudMovement(cloud, cloud.waterAmount, cloud.location, targetTile)
                reduceSunlight(currentTile, Config.SUNLIGHT_AT_CLOUD_MOVE)
                move(cloud, targetTile)
                Logger.logCloudStuck(cloud, cloud.location)
                dissipate(cloud)
                return null // Dissipated, turn ends.
            }

            else -> {
                move(cloud, targetTile)
                Logger.logCloudMovement(cloud, cloud.waterAmount, currentTile, targetTile)
                cloudAfterMove = cloud
                reduceSunlight(currentTile, Config.SUNLIGHT_AT_CLOUD_MOVE) // Reduce sunlight on the source tile
                if (canRain(cloud, targetTile)) {
                    val amountRained = rain(cloud, targetTile)
                    logCloudRain(cloud, targetTile, amountRained)
                    if (shouldDissipate(cloud)) {
                        dissipate(cloud)
                        Logger.logDissipation(cloud, cloud.location)
                        return null
                    }
                }
            }
        }
        return cloudAfterMove
    }

    /** Checks if cloud can rain on current tile.
     */
    private fun canRain(cloud: Cloud, tile: Tile): Boolean {
        if (cloud.waterAmount < Config.AMOUNT_FOR_RAIN) {
            return false
        }
        return when (tile.category) {
            TileCategory.FIELD, TileCategory.PLANTATION -> {
                tile.soilMoisture < tile.maxSoilMoisture // Can only rain if required
            }
            TileCategory.VILLAGE -> { // No rain on Village
                false
            }
            else -> { // Else rain everywhere
                true
            }
        }
    }

    /** True if cloud should dissipate (empty, expired, or on village). */
    private fun rain(cloud: Cloud, tile: Tile): Int {
        val rainAmount: Int

        when (tile.category) {
            TileCategory.FIELD, TileCategory.PLANTATION -> { // changed condition to directly check with category
                val neededRain = tile.maxSoilMoisture - tile.soilMoisture
                rainAmount = min(neededRain, cloud.waterAmount)
                tile.soilMoisture += rainAmount
            }
            else -> {
                rainAmount = cloud.waterAmount
            }
        }
        cloud.waterAmount -= rainAmount
        return rainAmount
    }

    /** Removes cloud from map. */
    private fun shouldDissipate(cloud: Cloud): Boolean {
        val expired = if (cloud.maxDuration != -1) cloud.duration >= cloud.maxDuration else false
        return cloud.waterAmount == 0 || expired || cloud.location.category == TileCategory.VILLAGE
    }

    /** Removes cloud from map. */
    private fun dissipate(cloud: Cloud) {
        cloudsById.remove(cloud.id)
    }

    /** Returns next tile based on airflow. */
    private fun canMove(cloud: Cloud): Tile? {
        val dir = cloud.location.airflowDirection ?: return null
        val nextTile = cloud.location.neighbors[dir]

        // No movement onto unspecified tiles
        // Cloud can always traverse, only restriction: cannot move if neighbor missing
        return nextTile
    }

    /** Reduces tile sunlight, logs for fields/plantations. */
    private fun reduceSunlight(tile: Tile, amount: Int) { // fixed
        tile.sunlight = (tile.sunlight - amount).coerceAtLeast(0)
        if (tile.category == TileCategory.PLANTATION ||
            tile.category == TileCategory.FIELD
        ) {
            if (amount != Config.SUNLIGHT_AT_CLOUD_END) Logger.logCloudMovementSunlight(tile, tile.sunlight)
        }
    }

    /** Finds another cloud on target tile. */
    private fun getAdjacentCloud(target: Tile): Cloud? {
        return cloudsById.values.find { it.location == target }
    }

    /** Moves cloud to a new tile. */
    private fun move(cloud: Cloud, targetTile: Tile) {
        cloud.location = targetTile
    }

    /**
     * Merges two clouds into a new one.
     * - New ID = max ID + 1
     * - Water = sum
     * - Duration = min of remaining durations
     */
    private fun merge(original: Cloud, other: Cloud): Cloud {
        val newId = SimulationData.getNewMaxCloudId()
        val newWater = original.waterAmount + other.waterAmount

        fun remainingLifetime(cloud: Cloud): Int {
            return if (cloud.maxDuration == -1) -1 else cloud.maxDuration - cloud.duration
        }

        val originalRemaining = remainingLifetime(original)
        val otherRemaining = remainingLifetime(other)

        val newMaxDuration = when {
            originalRemaining == -1 && otherRemaining == -1 -> -1
            originalRemaining == -1 -> otherRemaining
            otherRemaining == -1 -> originalRemaining
            else -> min(originalRemaining, otherRemaining)
        }

        return Cloud(
            id = newId,
            location = other.location,
            waterAmount = newWater,
            duration = 0, // reset age
            maxDuration = newMaxDuration, // shortest remaining life wins
            moveCount = max(original.moveCount, other.moveCount)
        )
    }
}
