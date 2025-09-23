package de.unisaarland.cs.se.selab.handlers
import de.unisaarland.cs.se.selab.Logger
import de.unisaarland.cs.se.selab.Logger.logCloudRain
import de.unisaarland.cs.se.selab.core.Config
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.environment.Cloud
import de.unisaarland.cs.se.selab.parser.SimulationData
import de.unisaarland.cs.se.selab.tile.Tile
import kotlin.math.min

/**
 * Handler for clouds
 */
class CloudHandler(private val cloudsById: MutableMap<Int, Cloud>) {

    /**
     * Main function point for updating all cloud states during a tick.
     * Handles movement, rain, merging, and dissipation in ascending order of cloud IDs.
     */
    fun updateClouds() {
        val sortedCloudIds = cloudsById.keys.sorted()

        for (cloudId in sortedCloudIds) { // Check if the cloud exists
            val cloud = cloudsById[cloudId] ?: continue
            processCloud(cloud)
        }
        // After all the cloud Movements have been done !
        cloudsById.values.sortedBy { it.location.id }.forEach { cloud ->
            reduceSunlight(cloud.location, Config.SUNLIGHT_AT_CLOUD_END)
            Logger.logCloudPosition(cloud, cloud.location, cloud.location.sunlight)
        }
    }

    /**
     * Helper function for cloud's turn
     */
    private fun processCloud(cloud: Cloud) {
        // Check if there is still duration left for the cloud
        cloud.duration++
        cloud.moveCount = 0

        var currentCloud: Cloud? = cloud
        while (currentCloud != null && currentCloud.moveCount < Config.MAX_MOVES_CLOUD) { // Should be 10
            currentCloud = handleCloudStep(currentCloud) // cloud dissipated or got stuck, so its turn is over.
        }
        if (currentCloud != null && shouldDissipate(currentCloud)) {
            dissipate(currentCloud)
            Logger.logDissipation(currentCloud, currentCloud.location)
        }
    }

    /**
     * Helper function to handle a Cloud's Steps
     * return's an active cloud, or null if the cloud's turn should end.
     */
    private fun handleCloudStep(cloud: Cloud): Cloud? {
        val currentTile = cloud.location
        cloud.moveCount++

        // Rain check before moving
        if (canRain(cloud, currentTile)) {
            val amountRained = rain(cloud, currentTile)
            logCloudRain(cloud, currentTile, amountRained)
            if (shouldDissipate(cloud)) {
                dissipate(cloud)
                Logger.logDissipation(cloud, cloud.location)
                return null
            }
        }

        val targetTile: Tile = canMove(cloud) ?: return cloud
        reduceSunlight(currentTile, Config.SUNLIGHT_AT_CLOUD_MOVE) // Reduce sunlight on the last tile
        Logger.logCloudMovementSunlight(currentTile, currentTile.sunlight)

        // Handle move outcome.
        val otherCloud = getAdjacentCloud(targetTile)
        var cloudAfterMove: Cloud?

        when {
            otherCloud != null -> {
                val newId = SimulationData.getNewMaxCloudId()
                val newCloud = merge(cloud, otherCloud)
                Logger.logCloudUnion(
                    cloud,
                    otherCloud,
                    newCloud,
                    newCloud.waterAmount,
                    newCloud.maxDuration,
                    newCloud.location
                )
                dissipate(cloud)
                dissipate(otherCloud)
                cloudsById[newId] = newCloud
                cloudAfterMove = newCloud
            }
            targetTile.category == TileCategory.VILLAGE -> {
                move(cloud, targetTile)
                Logger.logCloudStuck(cloud, cloud.location)
                dissipate(cloud)
                return null // Dissipated, turn ends.
            }
            else -> {
                move(cloud, targetTile)
                Logger.logCloudMovement(cloud, cloud.waterAmount, currentTile, targetTile)
                cloudAfterMove = cloud
            }
        }

        // Rain Check after moving/merging
        if (canRain(cloudAfterMove, cloudAfterMove.location)) {
            rain(cloudAfterMove, cloudAfterMove.location)
            val amountRained = rain(cloudAfterMove, cloudAfterMove.location)
            logCloudRain(cloudAfterMove, cloudAfterMove.location, amountRained)
            if (shouldDissipate(cloudAfterMove)) {
                dissipate(cloudAfterMove)
                Logger.logDissipation(cloudAfterMove, cloudAfterMove.location)
                return null
            }
        }

        return cloudAfterMove
    }

    /**
     * Checks if a cloud can rain or not
     */
    private fun canRain(cloud: Cloud, tile: Tile): Boolean {
        if (cloud.waterAmount < Config.AMOUNT_FOR_RAIN) {
            return false
        }
        val maxCapacity = tile.maxSoilMoisture
        return maxCapacity == -1 || tile.soilMoisture < maxCapacity
    }

    private fun rain(cloud: Cloud, tile: Tile): Int {
        val maxCapacity = tile.maxSoilMoisture
        val rainAmount = if (maxCapacity == -1) {
            cloud.waterAmount
        } else {
            val neededRain = maxCapacity - tile.soilMoisture
            min(neededRain, cloud.waterAmount)
        }
        cloud.waterAmount -= rainAmount
        tile.soilMoisture += rainAmount
        return rainAmount
    }
    private fun shouldDissipate(cloud: Cloud): Boolean {
        val expired = if (cloud.maxDuration != -1) {
            cloud.duration >= cloud.maxDuration
        } else {
            false
        }
        return cloud.waterAmount == 0 || cloud.location.category == TileCategory.VILLAGE ||
            expired
    }

    private fun dissipate(cloud: Cloud) {
        cloudsById.remove(cloud.id)
    }

    private fun canMove(cloud: Cloud): Tile? {
        val dir = cloud.location.airflowDirection ?: return null
        val nextTile = cloud.location.neighbors[dir] ?: return null

        // No movement onto unspecified tiles
        // Cloud can always traverse, only restriction: cannot move if neighbor missing
        return nextTile
    }

    private fun reduceSunlight(tile: Tile, amount: Int) {
        tile.sunlight -= amount
        if (tile.sunlight < 0) {
            tile.sunlight = 0
        }
    }

    private fun getAdjacentCloud(target: Tile): Cloud? {
        return cloudsById.values.find { it.location == target }
    }

    private fun move(cloud: Cloud, targetTile: Tile) {
        cloud.location = targetTile
    }

    private fun merge(original: Cloud, other: Cloud): Cloud {
        val newId = SimulationData.getNewMaxCloudId()
        val newWater = original.waterAmount + other.waterAmount
        val newMaxDuration = minOf(
            if (original.maxDuration == -1) Int.MAX_VALUE else original.maxDuration,
            if (other.maxDuration == -1) Int.MAX_VALUE else other.maxDuration
        ).let { if (it == Int.MAX_VALUE) -1 else it }

        return Cloud(
            id = newId,
            location = other.location, // or original.location, they’re the same target
            waterAmount = newWater,
            duration = min(original.duration, other.duration),
            maxDuration = newMaxDuration,
            moveCount = min(original.moveCount, other.moveCount)
        )
    }
}
