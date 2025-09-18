package de.unisaarland.cs.se.selab.environment.incident

import de.unisaarland.cs.se.selab.environment.incident.Incident

class CityExpansion(
    id : Int,
    tick : Int,
    location : Tile,
    radius : Int

) : Incident(id ,tick ,location ,radius){


    override fun execute(): Unit {

    }

}