package de.unisaarland.cs.se.selab.environment.incident

abstract  class Incident (
    private val id : Int ,
    private val tick :Int ,
    private val location : Tile,
    private val radius :Int
) {

    fun getId(): Int = id
    fun getLocation(): Tile = location
    fun getRadius(): Int = radius


    abstract fun execute(): Unit


}