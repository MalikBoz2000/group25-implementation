package de.unisaarland.cs.se.selab.systemtest.selab25

import de.unisaarland.cs.se.selab.systemtest.api.SystemTest
import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.ExampleSystemTest
import de.unisaarland.cs.se.selab.systemtest.selab25.environmenttests.CloudMovement
import de.unisaarland.cs.se.selab.systemtest.selab25.simulationtests.SimpleSimulation
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.CitiesDontHaveDroughtsTest
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.CloudMovementTest
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.CloudTillDissipation
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.CloudTillSunLight
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.DissipateNowTest
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.MoistureReduction
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.MoistureReduction2
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.NegativeIdTest
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.SameTileIdTest
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.TwoClouds1VillageScenarioTest
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.TwoClouds1WouldbeVillage
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.ValidCloudMove
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.ValidCloudMoveTest1
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.ValidCloudMoveTest2
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.ValidCloudSunlight
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.ValidMapFarmTest
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.ValidNewCloudMoves
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.ValidScenario
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.farms.invalid.FarmsMapOf17TilesAllRoad
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.farms.invalid.FarmsMapOf50Tiles
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.farms.valid.FarmsMapBig
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.farms.valid.FarmsMapMedium
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.farms.valid.FarmsMapOf17Tiles
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.farms.valid.FarmsMapOf3TilesAirflowTrue
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.BrokenMachineTest
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.invalid.Small10
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.invalid.Small11
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.invalid.Small12
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.invalid.Small13
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.invalid.Small14
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.invalid.Small15
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.invalid.Small16
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.invalid.Small17
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.invalid.Small18
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.invalid.Small19
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.invalid.Small6
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.invalid.Small7
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.invalid.Small8
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.invalid.Small9
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.invalid.Tiles17CheckingWrongCases
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.invalid.VillageAdjoinForest
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.valid.MapBig
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.valid.MapMedium
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.valid.MapOf17Tiles
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.valid.MapOf17TilesAllRoad
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.valid.MapOf3TilesAirflowTrue
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.valid.MapOf50Tiles
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.valid.Small1
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.valid.Small2
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.valid.Small3
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.valid.Small4
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.valid.Small5
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.valid.SoilMoistureMap

/**
 * Used for test registration
 */
object SystemTestRegistration {
    /**
     * Register your tests to run against the reference implementation!
     * This can also be used to debug our system test, or to see if we
     * understood something correctly or not (everything should work
     * the same as their reference implementation)
     */
    fun registerSystemTestsForReferenceImplementation(testSuite: SELab25TestSuite) {
        testSuite.registerTest(SimpleSimulation())
//
        testSuite.registerTest(ValidScenario()) // Valid Scenario
        testSuite.registerTest(ValidCloudMove())
        testSuite.registerTest(ValidCloudMoveTest1())
        testSuite.registerTest(ValidCloudMoveTest2())
        testSuite.registerTest(ValidCloudSunlight())
        testSuite.registerTest(ValidNewCloudMoves())
        testSuite.registerTest(MoistureReduction2())
        testSuite.registerTest(DissipateNowTest())

        testSuite.registerTest(ValidScenario())
        testSuite.registerTest(MoistureReduction())
        testSuite.registerTest(CloudMovementTest())
        testSuite.registerTest(TwoClouds1VillageScenarioTest())
        testSuite.registerTest(TwoClouds1WouldbeVillage())
        testSuite.registerTest(CitiesDontHaveDroughtsTest())
        testSuite.registerTest(CloudTillSunLight())
        testSuite.registerTest(CloudTillDissipation())

        // MapParser specific tests - Valid
        testSuite.registerTest(Small1())
        testSuite.registerTest(Small2())
        testSuite.registerTest(Small3())
        testSuite.registerTest(Small4())
        testSuite.registerTest(Small5())
        testSuite.registerTest(MapOf50Tiles())
        testSuite.registerTest(MapOf17Tiles())
        testSuite.registerTest(MapOf17TilesAllRoad())
        testSuite.registerTest(MapMedium())
        testSuite.registerTest(MapBig())
        testSuite.registerTest(MapOf3TilesAirflowTrue())
        testSuite.registerTest(SoilMoistureMap())

        // MapParser specific tests - Invalid
        testSuite.registerTest(Tiles17CheckingWrongCases())
        testSuite.registerTest(VillageAdjoinForest())
        testSuite.registerTest(Small6())
        testSuite.registerTest(Small7())
        testSuite.registerTest(Small8())
        testSuite.registerTest(Small9())
        testSuite.registerTest(Small10())
        testSuite.registerTest(Small11())
        testSuite.registerTest(Small12())
        testSuite.registerTest(Small13())
        testSuite.registerTest(Small14())
        testSuite.registerTest(Small15())
        testSuite.registerTest(Small16())
        testSuite.registerTest(Small17())
        testSuite.registerTest(Small18())
        testSuite.registerTest(Small19())

        // FarmParser specific tests - Valid
        testSuite.registerTest(FarmsMapBig())
        testSuite.registerTest(FarmsMapMedium())
        testSuite.registerTest(FarmsMapOf3TilesAirflowTrue())
        testSuite.registerTest(FarmsMapOf17Tiles())

        // FarmParser specific tests - Invalid
        testSuite.registerTest(FarmsMapOf17TilesAllRoad())
        testSuite.registerTest(FarmsMapOf50Tiles())

        // Incidents specific tests - Valid
        testSuite.registerTest(BrokenMachineTest())
        // cloud tests
        testSuite.registerTest(CloudMovement())

        // These have passed server tests previously

        testSuite.registerTest(SameTileIdTest())
        testSuite.registerTest(NegativeIdTest())
        testSuite.registerTest(ValidMapFarmTest())
    }

    /**
     * Register the tests you want to run against the validation mutants here!
     * The test only check validation, so they log messages will only possibly
     * be incorrect during the parsing/validation.
     * Everything after 'Simulation start' works correctly
     */
    fun registerSystemTestsMutantValidation(testSuite: SELab25TestSuite) {
        testSuite.registerTest(ExampleSystemTest())
        testSuite.registerTest(SameTileIdTest())
        testSuite.registerTest(NegativeIdTest())
        testSuite.registerTest(ValidMapFarmTest())

        // MapParser specific tests - Valid
        testSuite.registerTest(Small1())
        testSuite.registerTest(Small2())
        testSuite.registerTest(Small3())
        testSuite.registerTest(Small4())
        testSuite.registerTest(Small5())
        testSuite.registerTest(MapOf50Tiles())
        testSuite.registerTest(MapOf17Tiles())
        testSuite.registerTest(MapOf17TilesAllRoad())
        testSuite.registerTest(MapMedium())
        testSuite.registerTest(MapBig())
        testSuite.registerTest(MapOf3TilesAirflowTrue())
        testSuite.registerTest(SoilMoistureMap())

        // MapParser specific tests - Invalid
        testSuite.registerTest(Tiles17CheckingWrongCases())
        testSuite.registerTest(VillageAdjoinForest())
        testSuite.registerTest(Small6())
        testSuite.registerTest(Small7())
        testSuite.registerTest(Small8())
        testSuite.registerTest(Small9())
        testSuite.registerTest(Small10())
        testSuite.registerTest(Small11())
        testSuite.registerTest(Small12())
        testSuite.registerTest(Small13())
        testSuite.registerTest(Small14())
        testSuite.registerTest(Small15())
        testSuite.registerTest(Small16())
        testSuite.registerTest(Small17())
        testSuite.registerTest(Small18())
        testSuite.registerTest(Small19())

        // FarmParser specific tests - Valid
        testSuite.registerTest(FarmsMapBig())
        testSuite.registerTest(FarmsMapMedium())
        testSuite.registerTest(FarmsMapOf3TilesAirflowTrue())
        testSuite.registerTest(FarmsMapOf17Tiles())

        // FarmParser specific tests - Invalid
        testSuite.registerTest(FarmsMapOf17TilesAllRoad())
        testSuite.registerTest(FarmsMapOf50Tiles())
    }

    /**
     * The same as above, but the log message only (possibly) become incorrect
     * from the 'Simulation start' log onwards
     */
    fun registerSystemTestsMutantSimulation(testSuite: SELab25TestSuite) {
        testSuite.registerTest(ExampleSystemTest())
        testSuite.registerTest(MoistureReduction())
    }

    suspend fun SystemTest.assertEventually(expected: String) {
        while (true) {
            val line = getNextLine() ?: error("Expected line '$expected' but reached end of input.")
            if (line == expected) {
                assertCurrentLine(expected)
                return
            }
        }
    }
}
