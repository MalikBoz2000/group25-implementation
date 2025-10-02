package de.unisaarland.cs.se.selab.systemtest.selab25

import de.unisaarland.cs.se.selab.systemtest.api.SystemTest
import de.unisaarland.cs.se.selab.systemtest.api.SystemTestAssertionError
import de.unisaarland.cs.se.selab.systemtest.selab25.environmenttests.CheckDissipateParser
import de.unisaarland.cs.se.selab.systemtest.selab25.environmenttests.CheckingParser1
import de.unisaarland.cs.se.selab.systemtest.selab25.environmenttests.CheckingParser2
import de.unisaarland.cs.se.selab.systemtest.selab25.environmenttests.CloudDuration
import de.unisaarland.cs.se.selab.systemtest.selab25.harvesttests.AnimalDamage1
import de.unisaarland.cs.se.selab.systemtest.selab25.harvesttests.Apple0
import de.unisaarland.cs.se.selab.systemtest.selab25.harvesttests.Apple1
import de.unisaarland.cs.se.selab.systemtest.selab25.harvesttests.Apple2
import de.unisaarland.cs.se.selab.systemtest.selab25.harvesttests.Apple3
import de.unisaarland.cs.se.selab.systemtest.selab25.harvesttests.Apple4
import de.unisaarland.cs.se.selab.systemtest.selab25.harvesttests.Apple5
import de.unisaarland.cs.se.selab.systemtest.selab25.harvesttests.Apple6
import de.unisaarland.cs.se.selab.systemtest.selab25.harvesttests.BeeEffect0
import de.unisaarland.cs.se.selab.systemtest.selab25.harvesttests.Continue0
import de.unisaarland.cs.se.selab.systemtest.selab25.harvesttests.Continue1
import de.unisaarland.cs.se.selab.systemtest.selab25.harvesttests.Continue2
import de.unisaarland.cs.se.selab.systemtest.selab25.harvesttests.DroughtEffect0
import de.unisaarland.cs.se.selab.systemtest.selab25.harvesttests.Oat0
import de.unisaarland.cs.se.selab.systemtest.selab25.harvesttests.PlantationZero
import de.unisaarland.cs.se.selab.systemtest.selab25.harvesttests.Potato
import de.unisaarland.cs.se.selab.systemtest.selab25.harvesttests.Potato0
import de.unisaarland.cs.se.selab.systemtest.selab25.harvesttests.Potato1
import de.unisaarland.cs.se.selab.systemtest.selab25.harvesttests.Pumpkin0
import de.unisaarland.cs.se.selab.systemtest.selab25.harvesttests.Wheat0
import de.unisaarland.cs.se.selab.systemtest.selab25.harvesttests.Wheat1
import de.unisaarland.cs.se.selab.systemtest.selab25.harvesttests.Wheat2
import de.unisaarland.cs.se.selab.systemtest.selab25.machines.MachineActions1
import de.unisaarland.cs.se.selab.systemtest.selab25.machines.MachineActions2
import de.unisaarland.cs.se.selab.systemtest.selab25.simulationtests.*
import de.unisaarland.cs.se.selab.systemtest.selab25.simulationtests.WheatLifecycleTest
import de.unisaarland.cs.se.selab.systemtest.selab25.utils.ExampleSystemTestExtension
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.*
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.InvalidFarm1
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.farms.invalid.DifferentSowingTile
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.farms.invalid.FarmsMapOf17TilesAllRoad
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.farms.invalid.FarmsMapOf50Tiles
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.farms.invalid.InvalidOneFarmstedinFarm
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.farms.invalid.SowingPlanInvalid
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.farms.invalid.TakeOverTest
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.farms.invalid.UnclaimedFieldTest
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.farms.valid.FarmsMapBig
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.farms.valid.FarmsMapMedium
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.farms.valid.FarmsMapOf17Tiles
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.farms.valid.FarmsMapOf3TilesAirflowTrue
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.farms.valid.OatsTwoMachines
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.farms.valid.OatsValidTest
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.farms.valid.OatsValidTest2
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.farms.valid.OatsValidTest3
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.farms.valid.OatsValidTest4
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.farms.valid.ShedTest
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.farms.valid.SwissArmyTest
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.BeeHappyIncidentTest
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.BeeHappyNoRadiusOnPlantationTest
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.BeeHappySTACKEDTest
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.BeeHappyTest
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.BeeHappyTest2
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.BeeHappyinMeadow
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.BrokenMachineTest
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.CityExpansionDissipateTest
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.CloudCreation9
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.CloudCreationTest1
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.CloudCreationTests
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.DroughtAndBeeHappyLONGTest
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.DroughtAndBeeHappyTest
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.DroughtAndBeeHappyTest2
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.DroughtRadius2Test
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.DroughtTest
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.DroughtWIthHarvestLoggingTest
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.HarvestThenDroughtTest
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.MowingGrape
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.MowingNeedReset
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.MultipleCloudCreations
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.NineCloudMerge
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.NineCloudMergeRadius2
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.NoInitialVillageNearby
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.NoInitialVillageNearby2
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.NoInitialVillageNearby3
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.NoInitialVillageNearby4
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.NoInitialVillageNearby5
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.NoInitialVillageNearby6
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.PlantationLateHarvestGrape
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.PlantationResetCheck
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.PlantationResetCheckTick18
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.RadiusIncidentTest
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.StackedDroughtsLONGexecONPlantationTest
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.StackedDroughtsLONGexecTest
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.StackedDroughtsTest
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.StackedDroughtsTest2
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.StackedDroughtsThenSowPartTwoTest2
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.StackedDroughtsThenSowTest
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.StackedDroughtsThenSowTest2
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.incidents.TwoCities
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.invalid.FarmsteadInvalid
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.invalid.FarmsteadInvalidNeigh
import de.unisaarland.cs.se.selab.systemtest.selab25.validationtests.map.invalid.MedowInvalid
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
     * - MUTANT_AND_REF registers for both reference and mutant tests
     * - MUTANT_SIM registers for all tests.
     */
    private val tests = mapOf(
        PlantationZero() to TestType.MUTANT_AND_REF,
//        Plantation0ShouldFail() to TestType.REF,
        MowingNeedReset() to TestType.MUTANT_AND_REF,
        MowingGrape() to TestType.MUTANT_AND_REF,
        MultipleCloudCreations() to TestType.MUTANT_AND_REF,
        // MultipleCloudCreationsFalse() to TestType.MUTANT_AND_REF,
        StackedDroughtsThenSowTest() to TestType.MUTANT_AND_REF,
        // StackedDroughtsThenSowPartTwoTest() to TestType.REF,
        CloudCreationTests() to TestType.MUTANT_AND_REF,
        CityExpansionDissipateTest() to TestType.MUTANT_AND_REF,

        ShedTest() to TestType.MUTANT_AND_REF,
        DifferentSowingTile() to TestType.MUTANT_AND_REF,
        SwissArmyTest() to TestType.MUTANT_AND_REF,
        NIMBYTest() to TestType.MUTANT_AND_REF,
        DoubleHarvestTest() to TestType.MUTANT_AND_REF,

        Potato0() to TestType.MUTANT_AND_REF,
        Oat0() to TestType.MUTANT_AND_REF,
        Pumpkin0() to TestType.MUTANT_AND_REF,
        Potato1() to TestType.MUTANT_AND_REF,
//        Oat1() to TestType.REF,
//        Pumpkin1() to TestType.REF,
//        Wheat10() to TestType.REF,

        InvalidFarm0() to TestType.MUTANT_AND_REF,
        InvalidFarm1() to TestType.MUTANT_AND_REF,
        InvalidFarm3() to TestType.MUTANT_AND_REF,
        InvalidFarm4() to TestType.MUTANT_AND_REF,
        Potato() to TestType.MUTANT_AND_REF,

        UnclaimedFieldTest() to TestType.MUTANT_AND_REF,
        OatsValidTest() to TestType.MUTANT_AND_REF,
        OatsValidTest2() to TestType.MUTANT_AND_REF,
        OatsValidTest3() to TestType.MUTANT_AND_REF,
        OatsValidTest4() to TestType.MUTANT_AND_REF,
        OatsTwoMachines() to TestType.MUTANT_AND_REF,
        StackedDroughtsLONGexecONPlantationTest() to TestType.MUTANT_AND_REF,
        LateGrapeHarvestTest() to TestType.MUTANT_AND_REF,
        HarvestThenDroughtTest() to TestType.REF,
        NineCloudMerge() to TestType.MUTANT_AND_REF,
        SwapTest() to TestType.MUTANT_SIM,

        PlantationResetCheck() to TestType.MUTANT_AND_REF,
        PlantationResetCheckTick18() to TestType.MUTANT_AND_REF,
        PlantationLateHarvestGrape() to TestType.MUTANT_AND_REF,
        LateAppleHarvestTest() to TestType.MUTANT_AND_REF,
        FullSimulationPotato() to TestType.MUTANT_AND_REF,
        FullSimulationPumpkin() to TestType.MUTANT_AND_REF,
        CheckBrokenAndSowing() to TestType.MUTANT_AND_REF,

        Wheat0() to TestType.MUTANT_AND_REF,
        Wheat1() to TestType.MUTANT_AND_REF,
        Wheat2() to TestType.MUTANT_AND_REF,

        Apple0() to TestType.MUTANT_AND_REF,
        Apple1() to TestType.MUTANT_AND_REF,
        Apple2() to TestType.MUTANT_AND_REF,
        Apple3() to TestType.MUTANT_AND_REF,
        Apple4() to TestType.MUTANT_AND_REF,
        Apple5() to TestType.MUTANT_AND_REF,
        Apple6() to TestType.MUTANT_AND_REF,

        BeeEffect0() to TestType.MUTANT_AND_REF,
        AnimalDamage1() to TestType.MUTANT_AND_REF,
        DroughtEffect0() to TestType.MUTANT_AND_REF,
        Continue0() to TestType.MUTANT_AND_REF,
        Continue1() to TestType.MUTANT_AND_REF,
        Continue2() to TestType.MUTANT_AND_REF,
        MaybeInvalid() to TestType.MUTANT_AND_REF,

        CityExpansionBoogalo2() to TestType.MUTANT_AND_REF,

        BeeHappyNoRadiusOnPlantationTest() to TestType.REF,

        CloudCreation9() to TestType.MUTANT_AND_REF,
        DroughtRadius2Test() to TestType.MUTANT_AND_REF,
        WheatLifecycleTest() to TestType.MUTANT_AND_REF,
        NineCloudMergeRadius2() to TestType.MUTANT_AND_REF,
        DroughtSameTick() to TestType.MUTANT_AND_REF,
        SeperateFarmsTest() to TestType.MUTANT_AND_REF,
        TestMatlab() to TestType.MUTANT_AND_REF,

        // SowingSpecialistTest() to TestType.REF,
        SowingSpecialistTest() to TestType.MUTANT_AND_REF,
        CatchMatlabMutant() to TestType.MUTANT_AND_REF,
        // SwissArmyKnifeTest() to TestType.REF,
        SwissArmyKnifeTest() to TestType.MUTANT_SIM,
        BigBadWolfTest() to TestType.MUTANT_AND_REF,
        // SwissArmyKnifeTest() to TestType.REF,
        // ActionPlantMismatchTest() to TestType.REF,
        ActionPlantMismatchTest() to TestType.MUTANT_AND_REF,
        BeeHappyIncidentTest() to TestType.MUTANT_AND_REF,
        RadiusIncidentTest() to TestType.MUTANT_AND_REF,
        BeeHappySTACKEDTest() to TestType.MUTANT_AND_REF,
        // ValidScenario() to TestType.REF,
        // ValidCloudMove() to TestType.REF,
        BeeHappyinMeadow() to TestType.MUTANT_AND_REF,
        DroughtAndBeeHappyLONGTest() to TestType.MUTANT_AND_REF,
        BeeHappyTest() to TestType.MUTANT_AND_REF,
        BeeHappyTest2() to TestType.MUTANT_AND_REF,
        DroughtAndBeeHappyTest() to TestType.MUTANT_AND_REF,
        NoInitialVillageNearby() to TestType.REF,
        NoInitialVillageNearby2() to TestType.REF,
        NoInitialVillageNearby3() to TestType.REF,
        NoInitialVillageNearby4() to TestType.REF,
        NoInitialVillageNearby5() to TestType.REF,
        NoInitialVillageNearby6() to TestType.REF,
        DroughtAndBeeHappyTest2() to TestType.REF,
        TakeOverTest() to TestType.MUTANT_AND_REF,

        DroughtTest() to TestType.MUTANT_AND_REF,
        DroughtWIthHarvestLoggingTest() to TestType.MUTANT_AND_REF,
        StackedDroughtsTest() to TestType.MUTANT_AND_REF,
        StackedDroughtsTest2() to TestType.MUTANT_AND_REF,
        StackedDroughtsLONGexecTest() to TestType.MUTANT_AND_REF,
        StackedDroughtsThenSowTest2() to TestType.REF,
        StackedDroughtsThenSowPartTwoTest2() to TestType.REF,
        // AlternateShedTest() to TestType.REF,
        AlternateShedTest() to TestType.MUTANT_AND_REF,
//        CloudCreationTest() to TestType.REF,
        CloudCreationTest1() to TestType.MUTANT_AND_REF,
//        FarmSmallMap() to TestType.REF,
        FarmsteadInvalidNeigh() to TestType.MUTANT_AND_REF,
        FarmsteadInvalid() to TestType.MUTANT_AND_REF,
        MedowInvalid() to TestType.MUTANT_AND_REF,
        SowingPlanInvalid() to TestType.MUTANT_AND_REF,
//        CloudMovement() to TestType.REF,
        CheckingParser2() to TestType.MUTANT_AND_REF,
        CloudStuckAndNextActionCheck() to TestType.MUTANT_AND_REF,
        CheckDissipateParser() to TestType.MUTANT_AND_REF, // check parser
        CheckingParser1() to TestType.MUTANT_AND_REF,
        MachineActions1() to TestType.MUTANT_AND_REF,
        MachineActions2() to TestType.MUTANT_AND_REF,
        CloudDuration() to TestType.MUTANT_AND_REF,
        DissipateNowTest() to TestType.MUTANT_AND_REF,
        // PumpkinLifeCycleTest() to TestType.REF,
        // FarmComplexAction() to TestType.REF,
        CheckCloudCreationFullMove() to TestType.MUTANT_AND_REF,
        // LateSowingPlanPenalty() to TestType.REF,
        StuckPotatoHarvesterTest() to TestType.MUTANT_AND_REF,

        PlantationDue() to TestType.MUTANT_AND_REF,
        MachineReturnToDIFFShed() to TestType.MUTANT_AND_REF,
        MachineReturnToDIFFShed2() to TestType.MUTANT_AND_REF,
        MachineReturnToDIFFShed3() to TestType.MUTANT_AND_REF,

        // Incidents specific tests - Valid
        BrokenMachineTest() to TestType.MUTANT_AND_REF,
        TwoCities() to TestType.MUTANT_AND_REF,

        // cloud tests
        // CloudMovement() to TestType.REF,

        // MapParser specific tests - Valid
        Small1() to TestType.MUTANT_AND_REF,
        Small2() to TestType.MUTANT_AND_REF,
        Small3() to TestType.MUTANT_AND_REF,
        Small4() to TestType.MUTANT_AND_REF,
        Small5() to TestType.MUTANT_AND_REF,
        MapOf50Tiles() to TestType.MUTANT_AND_REF,
        MapOf17Tiles() to TestType.MUTANT_AND_REF,
        MapOf17TilesAllRoad() to TestType.MUTANT_AND_REF,
        MapMedium() to TestType.MUTANT_AND_REF,
        MapBig() to TestType.MUTANT_AND_REF,
        MapOf3TilesAirflowTrue() to TestType.MUTANT_AND_REF,
        SoilMoistureMap() to TestType.MUTANT_AND_REF,
        BadCompany() to TestType.MUTANT_AND_REF,

        // MapParser specific tests - Invalid
        Tiles17CheckingWrongCases() to TestType.MUTANT_AND_REF,
        VillageAdjoinForest() to TestType.MUTANT_AND_REF,
        Small6() to TestType.MUTANT_AND_REF,
        Small7() to TestType.MUTANT_AND_REF,
        Small8() to TestType.MUTANT_AND_REF,
        Small9() to TestType.MUTANT_AND_REF,
        Small10() to TestType.MUTANT_AND_REF,
        Small11() to TestType.MUTANT_AND_REF,
        Small12() to TestType.MUTANT_AND_REF,
        Small13() to TestType.MUTANT_AND_REF,
        Small14() to TestType.MUTANT_AND_REF,
        Small15() to TestType.MUTANT_AND_REF,
        Small16() to TestType.MUTANT_AND_REF,
        Small17() to TestType.MUTANT_AND_REF,
        Small18() to TestType.MUTANT_AND_REF,
        Small19() to TestType.MUTANT_AND_REF,

        // FarmParser specific tests - Valid
        FarmsMapBig() to TestType.MUTANT_AND_REF,
        FarmsMapMedium() to TestType.MUTANT_AND_REF,
        FarmsMapOf3TilesAirflowTrue() to TestType.MUTANT_AND_REF,
        FarmsMapOf17Tiles() to TestType.MUTANT_AND_REF,
        MutantsCheck() to TestType.MUTANT_AND_REF,
        InvalidOneFarmstedinFarm() to TestType.MUTANT_AND_REF,

        // FarmParser specific tests - Invalid
        FarmsMapOf17TilesAllRoad() to TestType.MUTANT_AND_REF,
        FarmsMapOf50Tiles() to TestType.MUTANT_AND_REF,

        // These have passed server tests previously
        SameTileIdTest() to TestType.MUTANT_AND_REF,
        NegativeIdTest() to TestType.MUTANT_AND_REF,
        ValidMapFarmTest() to TestType.MUTANT_AND_REF,
        SimpleSimulation() to TestType.MUTANT_AND_REF,
        FarmsMapOf17TilesAllRoad() to TestType.MUTANT_AND_REF,
        CitiesDontHaveDroughtsTest() to TestType.MUTANT_AND_REF,
        TwoClouds1VillageScenarioTest() to TestType.MUTANT_AND_REF,
        TwoClouds1WouldbeVillage() to TestType.MUTANT_AND_REF,

        // Test for Mutant Simulation
        SimpleSimulation() to TestType.MUTANT_SIM,
        ValidScenario() to TestType.MUTANT_SIM,
        // ValidCloudMove() to TestType.MUTANT_SIM,
        ValidCloudMove() to TestType.MUTANT_AND_REF,
        CloudTillDissipation() to TestType.MUTANT_SIM,
        CloudTillSunLight() to TestType.MUTANT_SIM,
        MoistureReduction2() to TestType.MUTANT_SIM,
        MoistureReduction() to TestType.MUTANT_SIM,
        CloudMovementTest() to TestType.MUTANT_SIM,
        FarmActionsTest() to TestType.MUTANT_SIM,
        PumpkinLifeCycleTest() to TestType.MUTANT_SIM,
        FarmComplexAction() to TestType.MUTANT_SIM,
        LateSowingPlanPenalty() to TestType.MUTANT_AND_REF,
        // StuckPotatoHarvesterTest() to TestType.MUTANT_SIM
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
        testSuite.registerTests(TestType.MUTANT_AND_REF)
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
        MUTANT_AND_REF,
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
        } else if (type == TestType.MUTANT_AND_REF) {
            supposedToRun.filter { it.value == TestType.MUTANT_SIM || it.value == TestType.MUTANT_AND_REF }
                .forEach { this.registerTest(it.key) }
        } else {
            supposedToRun.forEach { this.registerTest(it.key) }
        }
    }

    suspend fun SystemTest.assertEventually(vararg expected: String) {
        if (expected.isEmpty()) return
        var line: String?
        do {
            line = getNextLine()
                ?: throw SystemTestAssertionError("Expected '${expected[0]}' but reached end of input.")
        } while (line != expected[0])

        assertCurrentLine(expected[0])

        for (i in 1 until expected.size) {
            val nextLine = getNextLine()
                ?: throw SystemTestAssertionError("Expected '${expected[i]}' but reached end of input.")
            if (nextLine != expected[i]) {
                throw SystemTestAssertionError("Expected '${expected[i]}' but got '$nextLine'")
            }
            assertCurrentLine(expected[i])
        }
    }

    suspend fun SystemTest.skipUntilString(startString: String): String {
        val line: String = getNextLine()
            ?: throw SystemTestAssertionError("End of log reached when there should be more.")
        return if (line.startsWith(startString)) {
            line
        } else {
            skipUntilString(startString)
        }
    }

    private fun testList(vararg test: ExampleSystemTestExtension): List<ExampleSystemTestExtension> {
        return test.toList()
    }
}
