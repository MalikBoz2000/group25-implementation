package de.unisaarland.cs.se.selab.environment.incident

import de.unisaarland.cs.se.selab.environment.incident.Incident

class BrokenMachine(
    id : Int,
    tick : Int ,
    location : Tile ,
    radius : Int ,
    val machine : Machine ,
    val duration : Int

) : Incident(id ,tick ,location ,radius){

    override fun execute():Unit {

    }



}