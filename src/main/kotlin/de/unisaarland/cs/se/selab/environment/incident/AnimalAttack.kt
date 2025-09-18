package de.unisaarland.cs.se.selab.environment.incident

import de.unisaarland.cs.se.selab.environment.incident.Incident

class AnimalAttack (
    id : Int,
    tick : Int,
    location : Tile,
    radius: Int,
    val effect : Double
) : Incident(id , tick , location, radius)
{


    override fun execute():Unit {

    }

    fun effect() : Double {

        return TODO("Provide the return value")
    }

}