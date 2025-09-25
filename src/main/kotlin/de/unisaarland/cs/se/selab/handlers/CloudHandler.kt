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
     * Handles movement, rain, merging, and dissipation in ascending order of cloud Ids.
     */
    fun updateClouds() {
        val cloudQueue = ArrayDeque(cloudsById.keys.sorted())

        while (cloudQueue.isNotEmpty()) { // Check if the cloud exists
            val cloudId = cloudQueue.removeFirst()
            val cloud = cloudsById[cloudId] ?: continue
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
     * Helper function for cloud's turn
     */
    private fun processCloud(cloud: Cloud): Int? {
        // Check if there is still duration left for the cloud
        cloud.duration++
        cloud.moveCount = 0

        var currentCloud: Cloud? = cloud
        while (currentCloud != null && currentCloud.moveCount < Config.MAX_MOVES_CLOUD) { // Should be 10
            val possibleNewCloud = handleCloudStep(currentCloud) // cloud dissipated or got stuck, so its turn is over.
            if (possibleNewCloud != currentCloud) {
                return possibleNewCloud?.id
            }
            currentCloud = possibleNewCloud
        }
        if (currentCloud != null && shouldDissipate(currentCloud)) {
            dissipate(currentCloud)
            Logger.logDissipation(currentCloud, currentCloud.location)
        }
        return null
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
            if (cloud.waterAmount == 0) { // dissipate only if empty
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
            }
        }

        // Rain Check after moving/merging.
        if (canRain(cloudAfterMove, cloudAfterMove.location)) {
            val amountRained = rain(cloudAfterMove, cloudAfterMove.location)
            logCloudRain(cloudAfterMove, cloudAfterMove.location, amountRained)
            if (cloudAfterMove.waterAmount == 0) {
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
        return tile.maxSoilMoisture == -1 || tile.soilMoisture < tile.maxSoilMoisture
    }

    private fun rain(cloud: Cloud, tile: Tile): Int {
        val rainAmount = if (tile.maxSoilMoisture == -1) {
            cloud.waterAmount
        } else {
            val neededRain = tile.maxSoilMoisture - tile.soilMoisture
            min(neededRain, cloud.waterAmount)
        }
        cloud.waterAmount -= rainAmount
        if (tile.maxSoilMoisture != -1) {
            tile.soilMoisture += rainAmount
        }

        return rainAmount
    }
    private fun shouldDissipate(cloud: Cloud): Boolean {
        val expired = if (cloud.maxDuration != -1) cloud.duration >= cloud.maxDuration else false
        return cloud.waterAmount == 0 || expired || cloud.location.category == TileCategory.VILLAGE
    }

    private fun dissipate(cloud: Cloud) {
        cloudsById.remove(cloud.id)
    }

    private fun canMove(cloud: Cloud): Tile? {
        val dir = cloud.location.airflowDirection ?: return null
        val nextTile = cloud.location.neighbors[dir]

        // No movement onto unspecified tiles
        // Cloud can always traverse, only restriction: cannot move if neighbor missing
        return nextTile
    }

    private fun reduceSunlight(tile: Tile, amount: Int) { // fixed
        tile.sunlight = (tile.sunlight - amount).coerceAtLeast(0)
        if (tile.category == TileCategory.PLANTATION ||
            tile.category == TileCategory.FIELD
        ) {
            if (amount != Config.SUNLIGHT_AT_CLOUD_END) Logger.logCloudMovementSunlight(tile, tile.sunlight)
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
        val remainingDur1 = if (original.maxDuration == -1) Int.MAX_VALUE else original.maxDuration - original.duration
        val remainingDur2 = if (other.maxDuration == -1) Int.MAX_VALUE else other.maxDuration - other.duration

        // The new cloud's max duration is the minimum of the remaining lifespans.
        // Its own duration (age) starts at 0.
        val newMaxDurationFromNow = min(remainingDur1, remainingDur2)
        val finalNewMaxDuration = if (newMaxDurationFromNow == Int.MAX_VALUE) -1 else newMaxDurationFromNow

        return Cloud(
            id = newId,
            location = other.location, // or original.location, they’re the same target
            waterAmount = newWater,
            duration = 0,
            maxDuration = finalNewMaxDuration,
            moveCount = maxOf(original.moveCount, other.moveCount)
        )
    }
}
