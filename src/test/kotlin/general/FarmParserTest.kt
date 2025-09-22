package general

import de.unisaarland.cs.se.selab.parser.FarmParser
import de.unisaarland.cs.se.selab.parser.SimulationData
import org.junit.jupiter.api.Test
import kotlin.test.assertTrue

class FarmParserTest {
    private val validFarmJson = """
    {
        "farms": [
            {
                "machines": [
                    {
                    }
                ],
        ]
            }
        ]
    }
    """.trimIndent()

    @Test
        val simulationData = SimulationData()
    }
}
