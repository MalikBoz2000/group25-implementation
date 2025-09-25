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
        testSuite.registerTest(CloudMovementTest())

        // These have passed server tests previously
        testSuite.registerTest(ExampleSystemTest())
        testSuite.registerTest(SameTileIdTest())
        testSuite.registerTest(NegativeIdTest())
        testSuite.registerTest(ValidMapFarmTest())
        testSuite.registerTest(ValidScenario())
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
