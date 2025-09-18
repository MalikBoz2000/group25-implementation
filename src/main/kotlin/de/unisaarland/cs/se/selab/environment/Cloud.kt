package de.unisaarland.cs.se.selab.environment

data class Cloud (
    val id :Int ,
    val location: Tile,
    var waterAmount: Int,
    var duration :Int ,
    val maxDuration :Int ,
    var moveCount :Int ,
)

