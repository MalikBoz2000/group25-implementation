package de.unisaarland.cs.se.selab.systemtest.selab25

import de.unisaarland.cs.se.selab.systemtest.selab25.basictests.ExampleSystemTest
import de.unisaarland.cs.se.selab.systemtest.selab25.simulationtests.ApplySunlightDamage
import de.unisaarland.cs.se.selab.systemtest.selab25.simulationtests.ChangedStatistics
import de.unisaarland.cs.se.selab.systemtest.selab25.simulationtests.HaveSoilMoisture
import de.unisaarland.cs.se.selab.systemtest.selab25.simulationtests.NoSoilMoisture
import de.unisaarland.cs.se.selab.systemtest.selab25.simulationtests.SimpleSimulation
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.CloudMovementTest
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.MoistureReduction
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.NegativeIdTest
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.SameTileIdTest
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.ValidMapFarmTest
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.ValidScenario
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.MapBig
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.MapMedium
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.MapOf17Tiles
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.MapOf17TilesAllRoad
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.MapOf3TilesAirflowTrue
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.MapOf50Tiles
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.MapSmall
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.Small1
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.Small2
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.Small3
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.Small4
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.Small5
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.SoilMoistureMap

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
        testSuite.registerTest(NoSoilMoisture())
        testSuite.registerTest(HaveSoilMoisture())
        testSuite.registerTest(ApplySunlightDamage())
        testSuite.registerTest(ChangedStatistics())

        testSuite.registerTest(ValidScenario())
        testSuite.registerTest(MoistureReduction())
        testSuite.registerTest(CloudMovementTest())

        // MapParser specific tests
        testSuite.registerTest(Small1())
        testSuite.registerTest(Small2())
        testSuite.registerTest(Small3())
        testSuite.registerTest(Small4())
        testSuite.registerTest(Small5())
        testSuite.registerTest(MapOf50Tiles())
        testSuite.registerTest(MapOf17Tiles())
        testSuite.registerTest(MapOf17TilesAllRoad())
        testSuite.registerTest(MapSmall())
        testSuite.registerTest(MapMedium())
        testSuite.registerTest(MapBig())
        testSuite.registerTest(MapOf3TilesAirflowTrue())
        testSuite.registerTest(SoilMoistureMap())

        // These have passed server tests previously
        testSuite.registerTest(ExampleSystemTest())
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
    }

    /**
     * The same as above, but the log message only (possibly) become incorrect
     * from the 'Simulation start' log onwards
     */
    fun registerSystemTestsMutantSimulation(testSuite: SELab25TestSuite) {
        testSuite.registerTest(ExampleSystemTest())
        testSuite.registerTest(MoistureReduction())
    }
}
