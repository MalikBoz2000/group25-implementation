package de.unisaarland.cs.se.selab.systemtest.selab25

import de.unisaarland.cs.se.selab.systemtest.api.SystemTest
import de.unisaarland.cs.se.selab.systemtest.selab25.environmenttests.CloudDuration
import de.unisaarland.cs.se.selab.systemtest.selab25.simulationtests.SimpleSimulation
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.BadCompany
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.CitiesDontHaveDroughtsTest
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.CloudMovementTest
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.CloudTillDissipation
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.CloudTillSunLight
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.MoistureReduction
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.MoistureReduction2
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.NegativeIdTest
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.SameTileIdTest
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.TwoClouds1VillageScenarioTest
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.TwoClouds1WouldbeVillage
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.ValidCloudMove
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.ValidMapFarmTest
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.ValidScenario
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.farms.invalid.FarmsMapOf17TilesAllRoad
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.farms.invalid.FarmsMapOf50Tiles
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.farms.valid.FarmsMapBig
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.farms.valid.FarmsMapMedium
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.farms.valid.FarmsMapOf17Tiles
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.farms.valid.FarmsMapOf3TilesAirflowTrue
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.BrokenMachineTest
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.TwoCities
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.invalid.MutantsCheck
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
     * When you want to run a specific test locally, instead of commenting everything, simply add it to this list.
     * WARNING: Make sure to only push when this list is empty, otherwise server runs will only test these.
     */
    private val locallyRun = testList(
        // Put your local tests here like below
    )

    /**
     * List all the [ExampleSystemTestExtension] tests you want to register and their matching [TestType].
     *
     * Reminder:
     * - REF only registers for reference test
     * - MUTANT registeres for both reference and mutant tests
     * - MUTANT_SIM registers for all tests.
     */
    private val tests = mapOf(
        SimpleSimulation() to TestType.REF,
        ValidScenario() to TestType.REF,
        ValidCloudMove() to TestType.REF,
        CloudDuration() to TestType.REF,
        MoistureReduction2() to TestType.REF,
        // DissipateNowTest() to TestType.REF,

        MoistureReduction() to TestType.REF,
        CloudMovementTest() to TestType.REF,
        TwoClouds1VillageScenarioTest() to TestType.REF,
        TwoClouds1WouldbeVillage() to TestType.REF,
        CitiesDontHaveDroughtsTest() to TestType.REF,
        CloudTillSunLight() to TestType.REF,
        CloudTillDissipation() to TestType.REF,
        MutantsCheck() to TestType.REF,
        BadCompany() to TestType.REF,

        // Incidents specific tests - Valid
        BrokenMachineTest() to TestType.REF,
        TwoCities() to TestType.REF,

        // cloud tests
        // CloudMovement() to TestType.REF,

        // MapParser specific tests - Valid
        Small1() to TestType.MUTANT,
        Small2() to TestType.MUTANT,
        Small3() to TestType.MUTANT,
        Small4() to TestType.MUTANT,
        Small5() to TestType.MUTANT,
        MapOf50Tiles() to TestType.MUTANT,
        MapOf17Tiles() to TestType.MUTANT,
        MapOf17TilesAllRoad() to TestType.MUTANT,
        MapMedium() to TestType.MUTANT,
        MapBig() to TestType.MUTANT,
        MapOf3TilesAirflowTrue() to TestType.MUTANT,
        SoilMoistureMap() to TestType.MUTANT,
        BadCompany() to TestType.MUTANT,

        // MapParser specific tests - Invalid
        Tiles17CheckingWrongCases() to TestType.MUTANT,
        VillageAdjoinForest() to TestType.MUTANT,
        Small6() to TestType.MUTANT,
        Small7() to TestType.MUTANT,
        Small8() to TestType.MUTANT,
        Small9() to TestType.MUTANT,
        Small10() to TestType.MUTANT,
        Small11() to TestType.MUTANT,
        Small12() to TestType.MUTANT,
        Small13() to TestType.MUTANT,
        Small14() to TestType.MUTANT,
        Small15() to TestType.MUTANT,
        Small16() to TestType.MUTANT,
        Small17() to TestType.MUTANT,
        Small18() to TestType.MUTANT,
        Small19() to TestType.MUTANT,

        // FarmParser specific tests - Valid
        FarmsMapBig() to TestType.MUTANT,
        FarmsMapMedium() to TestType.MUTANT,
        FarmsMapOf3TilesAirflowTrue() to TestType.MUTANT,
        FarmsMapOf17Tiles() to TestType.MUTANT,
        MutantsCheck() to TestType.MUTANT,

        // FarmParser specific tests - Invalid
        FarmsMapOf17TilesAllRoad() to TestType.MUTANT,
        FarmsMapOf50Tiles() to TestType.MUTANT,

        // These have passed server tests previously
        SameTileIdTest() to TestType.MUTANT,
        NegativeIdTest() to TestType.MUTANT,
        ValidMapFarmTest() to TestType.MUTANT,
        SimpleSimulation() to TestType.MUTANT,
        FarmsMapOf17TilesAllRoad() to TestType.MUTANT,
        CitiesDontHaveDroughtsTest() to TestType.MUTANT,
        TwoClouds1VillageScenarioTest() to TestType.MUTANT,
        TwoClouds1WouldbeVillage() to TestType.MUTANT,

        // Test for Mutant Simulation
        ValidCloudMove() to TestType.MUTANT_SIM,
        BrokenMachineTest() to TestType.MUTANT_SIM,
        CloudTillDissipation() to TestType.MUTANT_SIM,
        CloudTillSunLight() to TestType.MUTANT_SIM,
        ValidScenario() to TestType.MUTANT_SIM,
        MoistureReduction2() to TestType.MUTANT_SIM,
        MoistureReduction() to TestType.MUTANT_SIM,
        CloudMovementTest() to TestType.MUTANT_SIM,
    )

    /**
     * Register your tests to run against the reference implementation!
     * This can also be used to debug our system test, or to see if we
     * understood something correctly or not (everything should work
     * the same as their reference implementation)
     */
    fun registerSystemTestsForReferenceImplementation(testSuite: SELab25TestSuite) {
        testSuite.registerTests(TestType.REF)
    }

    /**
     * Register the tests you want to run against the validation mutants here!
     * The test only check validation, so they log messages will only possibly
     * be incorrect during the parsing/validation.
     * Everything after 'Simulation start' works correctly
     */
    fun registerSystemTestsMutantValidation(testSuite: SELab25TestSuite) {
        testSuite.registerTests(TestType.MUTANT)
    }

    /**
     * The same as above, but the log message only (possibly) become incorrect
     * from the 'Simulation start' log onwards
     */
    fun registerSystemTestsMutantSimulation(testSuite: SELab25TestSuite) {
        testSuite.registerTests(TestType.MUTANT_SIM)
    }

// ------------------------------------------------------------------------------------
//
// This is an utility to make our lifes easier, don't touch it please :)
//
// ------------------------------------------------------------------------------------
    /**
     * Represents the type of test it is.
     *
     * REF only registers for reference test
     * MUTANT registeres for both reference and mutant tests
     * MUTANT_SIM registers for all tests.
     */
    enum class TestType {
        REF,
        MUTANT,
        MUTANT_SIM
    }

    fun SELab25TestSuite.registerTests(type: TestType) {
        val supposedToRun = if (locallyRun.isEmpty()) {
            tests
        } else {
            tests.filter { t ->
                locallyRun.any { it.name == t.key.name && it.description == t.key.description }
            }
        }
        if (type == TestType.MUTANT_SIM) {
            supposedToRun.filter { it.value == TestType.MUTANT_SIM }.forEach { this.registerTest(it.key) }
        } else if (type == TestType.MUTANT) {
            supposedToRun.filter { it.value == TestType.MUTANT_SIM || it.value == TestType.MUTANT }
                .forEach { this.registerTest(it.key) }
        } else {
            supposedToRun.forEach { this.registerTest(it.key) }
        }
    }

    suspend fun SystemTest.assertEventually(vararg expected: String) {
        if (expected.isEmpty()) return
        var line: String?
        do {
            line = getNextLine() ?: error("Expected '${expected[0]}' but reached end of input.")
        } while (line != expected[0])

        assertCurrentLine(expected[0])

        for (i in 1 until expected.size) {
            val nextLine = getNextLine() ?: error("Expected '${expected[i]}' but reached end of input.")
            require(nextLine == expected[i]) {
                "Expected '${expected[i]}' but got '$nextLine'"
            }
            assertCurrentLine(expected[i])
        }
    }

    private fun testList(vararg test: ExampleSystemTestExtension): List<ExampleSystemTestExtension> {
        return test.toList()
    }
}
