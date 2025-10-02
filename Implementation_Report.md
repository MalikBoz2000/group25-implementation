# Implementation Report

## Individual Contributions

The following table summarizes the actual contributions of each group member, including deviations from the planned responsibilities. 
The "implemented components" column should only include major contributions to the respective components (i.e., no bugfixes or small additions to existing components).

| Member | Implemented Components                                                                                                                                                                                                                                          | Testing Contributions                                                                                                                                                                     | Additional Work                                                                                                                                                                    |
|--------|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Anshul | MachineHandler (tickActions(), performAction(), getOtherTasks(), getPrioritizedMachine(), calculateReallyMissedActions()), ActionType, Action, Harvest, Cutting, Weeding, Mowing, Sowing, Irrigating, Simulation (applyPlantationLateHarvestPenaltiesAtStart()) | Environment Handler (updation of Moisture, updation of global sunlight), HarvestHandler (calculateLateSowingDamages()), System Tests for incidents and cloud movement                     | Code Review & Debugging for Farms and Scenario Parser, Debugging of Harvest Handler to log correct values also corrected some issues in farm handler while testing machine handler |
| Afonso | MachineHandler, PathFinder, Main, Config, Simulation, Coordinates, PlantType                                                                                                                                                                                    | FarmParser, ScenarioParser, FarmHandler                                                                                                                                                   | Debugging certain elements and creation of internal QoL tool for testing. And overall code reviews to others.                                                                      |
| Kaif   | Cloud, CloudHandler, Logger, FarmParser (Partial)                                                                                                                                                                                                               | IncidentHandler (Unit), FarmHandler (Unit Partial) and System Tests (Cloud Phase, Farm Actions, Incident Phase, Harvest Computation Phase)                                                | Debugged FarmParser (other part) and IncidentHandler (Cloud Creation)                                                                                                              |
| Li     | Scenario Parser, FarmParser(parse and validate machines and sowingPlans), HarvestHandler                                                                                                                                                                        | Simulation(Unit), System Tests (Harvest Estimate Phase )                                                                                                                                  |                                                                                                                                                                                    |
| Malik  | IncidentHandler, Incident, CityExpansion, AnimalAttack, BeeHappy, BrokenMachine, CloudCreation, Drought                                                                                                                                                         | Parser (Integration) MapParser (Unit + Integration), PathFinder (Unit ), Coordinates(Unit),   System Tests (Soil Moisture phase and sunlight , Cloud phase , Incident Phase, Farm Actions | Helping in writing tests in scenarioParser and farmParser and find edge cases , Help in debugging FarmParser ,MapParser                                                            |
| Sunny  | Parser, MapParser, EnvironmentHandler, MachineHandler (move() , unloadStorage() , returnToHome(), findShedToReturn()), CloudHandler (merge(), canMove()), SowingPlan                                                                                            | CloudHandler (Unit), HarvestHandler(Unit), System Tests (Moisture Reduction Phase, Cloud Phase, Farm Actions, Incident Phase, Harvest Computation Phase)                                  | Help in debugging CloudHandler, HarvestHandler                                                                                                                                     |
| Nahyan | Tile, Farm, FarmHandler, Plant, FieldPlant, PlantationPlant                                                                                                                                                                                                     | ScenarioParser (Unit + Integration), Harvest, Cutting, Weeding, Mowing, Sowing, Irrigating, MachineHandler (unit)                                                                         | Code review of Scenario Parser and Simulation                                                                                                                                      |

---

## Adjustments from the Implementation Plan

- [Describe adjustment here, e.g., which tasks took more time or were reassigned]  
- Nahyan: implemented the full FarmHandler class (before divided between 2 others) and, additionally, helping in testing MachineHandler and ScenarioParser as we wanted to test things simultaneously and in pairs.
- Kaif: Initially i was supposed to test Parser but it was later assigned to Malik.
- Afonso: Implemented all the classes from the plan, but tested FarmParser and ScenarioParser with their respective Bug fixes. I also created a System to help creating JSON strings for parser tests.
- Malik: I did unit testing for Coordinates and Pathfinder , also MachineHandler is reassigned to Nahyan but i wrote system tests for FarmAction(MachineHandler)phase
- Sunny: Implemented EnvironmentHandler previously assigned to Kaif.
- Li: Implemented Scenario Parser and partial FarmParser, implemented HarvestHandler.
- Anshul: I did system testing of some edge case scenarios, harvest handler calculations review and correction, instead of cloud handler testing
---

## Detailed Timeline 

For each student, this section should provide a detailed day-by-day timeline of their activities and progress.


### Anshul

- **Day 1 (18.09.25):** Created skeleton for machineHandler, implemented the actionType, execute of all actions
- **Day 2 (19.09.25):** Refined logic for execute and implemented methods of MachineHandler (tickActions, performAction, getOtherTasks, getPrioritizedMachine)
- **Day 3 (22.09.25):** Removed the priority queues completely and rewrote the tickActions using MutableLists. Distributed the scheduling to two functions.
- **Day 4 (13.09.25):** Created the maps map_small, map_medium and map_large for testing purposes, improved the visualisation tool with more info about tiles, identified the farm parser logging issues.
- **Day 5 (14.09.25):** Helped in debugging the farm parser and the scenario parser by going into each function and finding the invalid checks/ crashes. Wrote unit tests for Environment Handler and integration tests for cloud handler.
- **Day 6 (25.09.25):** Debugged cloudCreation logic, added cloud movement system tests
- **Day 7 (26.09.25):** found bugs in implementation by code review, debugged harvestHandler calculation mistakes in damage calculation
- **Day 8 (29.09.25):** Correction of logic for irrigation of machine, added initial plantation harvest damage calculation, cloudCreation system tests.
- **Day 9 (30.09.25):** corrected periods of actions in plantType and FarmHandler after matching each with specifications, corrected sorting orders after reviewing system tests
- **Day 10 (01.10.25):** Fixed logic of assignment after review in office hour, added more tests to know the behaviour of incidents and farm actions, performed some unit tests, added some passing tests to mutant
- **Day 11 (02.10.25):** Added some more system and unit tests, reviewed the code for FarmHander after office hour

### Afonso

- **Day 1 (18.09.25):** Implemented PathFinder, HarvestHandler, Config, and enums (PlantType, LogLevel). Laid down the foundations for simulation and incident handling.
- **Day 2 (19.09.25):** Finalized PlantType logic, ensured machine compatibility, and fixed detekt issues across the code. Renamed and cleaned classes for compliance.
- **Day 3 (22.09.25):** Improved SowingPlan docs, fixed issues in FarmHandler/MachineHandler, added per-tick logging in Simulation, and wrote/adjusted system tests for Farm/Map handling.
- **Day 4 (23.09.25):** Worked on Logger (new tests, fixes, docs), default values for Incident, Farm, Machine, Tile. Helped with FarmParser test cases and bug fixing.
- **Day 5 (24.09.25):** Heavy ScenarioParser debugging: added lots of system tests and JSONs, created an internal JSON test generator tool, migrated tests to it. Fixed incident radius handling and PlantType restrictions.
- **Day 6 (25.09.25):** Focused on MapParser system tests: created large sets of valid/invalid maps (soil moisture, adjacency, tile count). Added unit tests for soil moisture/environment handler. Improved PathFinder boolean behavior.
- **Day 7 (26.09.25):** Expanded BrokenMachine tests (unit + system). Registered many new system tests (farm/map scenarios). Helped debug MachineHandler pathfinder bug and refined FarmParser system tests.
- **Day 8 (29.09.25):** Switched to machine + incident bugs: wrote system tests for BeeHappy/Drought interactions, machine return behavior, blocked villages. Iterated on FarmParser fixes and adjusted CityExpansion.
- **Day 9 (30.09.25):** Focused on incident system tests: Drought, BeeHappy, and CityExpansion (“Boogalo” scenarios). Debugged ordering issues in HarvestHandler and ScenarioParser. Multiple fixes and test regressions.
- **Day 10 (01.10.25):** Heavy parser + handler day: tuned FarmParser validation (farm IDs, sowing plan checks), fixed Coordinates parity, tested soil moisture fixes in HarvestHandler, and wrote system tests for NoBackyard and TakeOver. Also pushed City Expansion tests.
- **Day 11 (02.10.25):** Focused on NoInitialVillageNearby incident: created multiple variations of tests and resources. Fixed/registered tests in SystemTestRegistration. Risky change in CloudCreation/Handler (switched max→min for move counts). Added final integration coverage and .mailmap setup.

### Kaif

- **Day 1 (18.09.25):** Implemented the skeletons for all the assigned classes, began working on the Logger implementation and completed it by the end of the day.
- **Day 2 (19.09.25):** Started developing the core logic for the FarmParser, addressed and resolved all Detekt-related issues associated with the FarmParser.
- **Day 3 (20.09.25):** Refined and extended the FarmParser by adding additional validation checks and began working on the CloudHandler implementation.
- **Day 4 (21.09.25):** Completed the CloudHandler implementation and fixed all related Detekt issues.
- **Day 5 (22.09.25):** Further improved the logic and fixed bugs in FarmParser and CloudHandler. Fixed inconsistencies in Logger.
- **Day 6 (25.09.25):** Focused on debugging and fixing the CloudHandler to pass all server-side tests.
- **Day 7 (26.09.25):** Continued working on CloudHandler and by the end of the day successfully passed all component tests and the full test on the server.
- **Day 8 (29.09.25):** Shifted attention to debugging FarmParser (the part I had not implemented earlier). Continued fixing issues and also contributed to writing system tests.
- **Day 9 (30.09.25):** Began writing unit tests for FarmHandler and IncidentHandler, while also writing more system tests to catch mutants and strengthen the simulation logic.
- **Day 10 (01.10.25):** Focused heavily on writing full system tests and additional unit tests for IncidentHandler. Also worked on debugging and attempting to fix the CityIncident issue and wrote System Tes for BEE_HAPPY.
- **Day 11 (02.10.25):** Continued writing and extending unit tests for IncidentHandler to improve reliability and catch remaining edge cases and completed them.


### Li

- **Day 1 (18.09.25):** Implemented the skeleton of ScenarioParser
- **Day 2 (19.09.25):** Implemented the rest part of FarmParser and added more validation for ScenarioParser
- **Day 3 (22.09.25):** Added more validation logic for FarmParser and ScenarioParser
- **Day 4 (23.09.25):** Implemented HarvestHandler
- **Day 5 (24.09.25):** Changed the Parser according to the test results
- **Day 6 (25.09.25):** Continued Changing Parser according to feedback of Code Review. (too strictive)
- **Day 7 (26.09.25):** Wrote some simple system tests to see how does it work
- **Day 8 (29.09.25):** Helped others to find bugs and wrote more system tests about harvest estimate
- **Day 9 (30.09.25):** Helped others to find bugs and wrote more system tests about interplay between harvest estimate and incident
- **Day 10 (01.10.25):** Aimed at the mutants results to write more system tests
- **Day 11 (02.10.25):** Passed enough tests and completed Implementation Report


### Malik

- **Day 1 (18.09.25):** Implemented IncidentHandler and its logic and implemented all incidents logic
- **Day 2 (19.09.25):** fixed all detekt issues for my part and Started writing unit and integration tests for MapParser and created some Maps for tiles to help us in testing valid/invalid 
- **Day 3 (22.09.25):**  Wrote some System tests and also continue writing integration tests For MapParser to find where are we failing tests on the server
- **Day 4 (23.09.25):** helped in writing tests and finding edge cases in scenarioParser and FarmParser 
- **Day 5 (24.09.25):** Started writing unit tests for pathfinder and debugging and also started system tests for first Phase of simulation 
- **Day 6 (25.09.25):** Created some Maps ,Farm ,Scenarios to help write more detailed Sys tests about Cloud phase and soil moisture phase
  **Day 7 (26.09.25):** Wrote more detailed sys tests to find some Bugs in the cloud Handler not updating the sunlight in the right way and not having the logs in the write order 
- **Day 8 (29.09.25):** Moving to help in fixing bugs in the next phase by writing sys tests for Machine  phase because found it does not return to shed (and also returning to the lowest id Farmstead ) and also when a village blocking it in case harvest
- **Day 9 (30.09.25):** Writing more sys tests for Incidents cause lots of component tests were not passing specially for Drought and BeeHappy and found some bugs in the order of logging 
- **Day 10 (01.10.25):** Wrote more sys tests for cloud creation and see how the order of logs ,it helped to pass some tests and also wrote more sys tests for Drought to find that we are not handling the soil moisture in the right way in case drought happened to Plantation and wrote also City Expansion for a Village case 
- **Day 11 (02.10.25):** Added a Parser (Integration) to test all the parsers together because no one wrote for this class  
- 
### Sunny

- **Day 1 (18.09.25):** Implemented skeletons for all assigned classes, FarmParser and ScenarioParser. Began developing core logic for Parser and MapParser.
- **Day 2 (19.09.25):** Refined the logic for the MapParser and added additional functions. Completed the core logic for Parser and MapParser, and resolved all associated detekt issues.
- **Day 3 (22.09.25):** Implemented the full logic for EnvironmentHandler, Completed the assigned functions in CloudHandler and began work on the assigned functions in MachineHandler.
- **Day 4 (23.09.25):** Finalized the implementation of MachineHandler. Refined and debugged MapParser with additional conditions and logic based on test results. Refined logging in Parser.
- **Day 5 (24.09.25):** Started writing the unit tests for CloudHandler. Fixed bugs discovered during testing and resolved remaining Detekt-related issues in CloudHandler.
- **Day 6 (25.09.25):** Began writing system tests for CloudHandler and its specific functions. Developed system tests for logging order and moisture reduction.
- **Day 7 (26.09.25):** Expanded system tests for CloudHandler, fixed a bug related to cloud duration edge cases, and initiated tests for mutants.
- **Day 8 (29.09.25):** Continued system tests for mutants, fixed a bug in MachineHandler (findShedToReturn), developed system tests for farm actions, and implemented tests for harvest calculation.
- **Day 9 (30.09.25):** Expanded system tests for machine actions and harvest estimation. Fixed bugs identified during system testing, wrote system tests for the Incident phase, and added some unit tests for HarvestHandler, CloudHandler, and mutants.
- **Day 10 (01.10.25):** Added more unit tests for HarvestHandler, CloudHandler, and mutants. Refined system tests for mutants and components with previously identified bugs.
- **Day 11 (02.10.25):** Validated stability of edge cases, and completed the Implementation Report.
### Nahyan

- **Day 1 (18.09.25):** Implemented all the data classes and abstract classes. Started the logic for FarmHandler (performFarmActions, mergeLists, getSowingPlan and its helpers)
- **Day 2 (19.09.25):** Finished the getFarmActions and all of its helper methods.
- **Day 3 (22.09.25):** Detekt compliance of all logic and going over the code with members implementing MachineHandler. Extra logic in Task class. Started Unit testing Farm actions (sowing, harvesting, ...)
- **Day 4 (23.09.25):** Focused on writing unit and integration tests for ScenarioParser since our parsers were failing validation tests. Documentation of code and classes.
- **Day 5 (24.09.25):** More scenario Parser unit tests and small bug fixes in FarmHandler.
- **Day 6 (25.09.25):** Started unit testing Machine Handler and wrote more ScenarioParser system tests.
- **Day 7 (26.09.25):** bug fixes in FarmHandler from testing. Supported bug fixing. Unfortunately, fell sick so could not work more on other tasks.
- **Day 8 (29.09.25):** Writing system tests to pass OatMilk component test and tests related to Droughts. Some more unit testing on Machine Handler and ScenarioParser since we got told that our parser was too strict.
- **Day 9 (30.09.25):** Started writing tests that might be Mutant related and system tests for incidents. Bug fixes of FarmHandler from Office Hour.
- **Day 10 (01.10.25):** Writing system tests mostly to find Mutants and fixing bugs that were found from the Office Hour.
- **Day 11 (02.10.25):** Finished Unit Testing Machine Handler and Farm Actions (Sowing, Harvesting, Mowing, Irrigating, Cutting, Weeding).
---

## Usage of Generative AI

Choose the correct option that applies to each individual student (if you diverted from your initial statement in the implementation plan, make sure to explicitly state it here):

**Anshul:**

**Option 2:**

Anshul used the following tools in the implementation phase:

ChatGPT: Generated some parts of maps for testing. Also, used it to find syntactic sugar for code. 
Gemini: for searching individual cases in the specification.

**Afonso:**

**Option 2:**

Afonso used the following tools in the implementation phase:

ChatGPT/Gemini: Check specific cases in the specification.
Copilot: Auto-completion, documentation and unit testing (finding cases, etc.)

**Kaif:**

**Option 2:**

Kaif used the following tools in the implementation phase:


ChatGPT: to refine logic and check with the specifications and syntax correction. Also used it for testing purposes and refactoring code to escape detekt issues.
Gemini: to resolve detekt errors, syntax suggestions and corrections. Also used Gemini for unit testing branch coverage suggestions.

**Li:**

**Option 2:**

Li used the following tools in the implementation phase:


ChatGPT/Gemini: Ask for some general Kotlin syntactical suggestions and clarify the usage of some functions.
                Ask for help for how to do unit test properly.

**Malik:** 

**Option 2:**

Malik used the following tools in the implementation phase:


ChatGPT: check some kotlin syntax and also help me in checking some cases from specification ,  Copilot: Auto-completion and also helped in generating some edge cases for Unit testing

**Sunny:** 

**Option 2:**

Sunny used the following tools in the implementation phase:

ChatGPT: checked kotlin syntax, how to use schema validation, help in writing comments to fix detekt error, searching specific conditions mentioned in specification.

Gemini: For writing comments in the files and understanding the purpose of tests based on their hint names.

**Nahyan:**

**Option 2:**

Nahyan used the following tools in the implementation phase:


ChatGPT: checked my code against the specification in case I missed any cases. 
Gemini for Kotlin syntax and syntactic sugar.
Copilot for auto-completion and documentation.


...

In case of option 2, add additional sentences in which you provide more details on which tools you used for which specific tasks and to which extent.

We are aware of the potential dangers of using these tools and take full responsibility for any code, documents and other content produced during the group phase.

## Duplicate Names in Git Commits

(Noted here since the mailmap configuration did not resolve the issue.)

### The names **"Sunny"** and **"Sunny Singh"** both refer to the same contributor.
### The names **"TongS"** and **"Li.Tongshuai"** both refer to the same contributor.
### The names **"Afonso Lucio"** and **"Afonso Felix Lucio"** both refer to the same contributor. 


