package general

import de.unisaarland.cs.se.selab.tile.Coordinates
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CoordinatesTest {

    @Test
    fun `radius zero returns empty list`() {
        val coord = Coordinates(0, 0)
        val result = coord.getAdjacents(0)
        assertTrue(result.isEmpty(), "Radius 0 should return no adjacents")
    }

    @Test
    fun `negative radius throws exception`() {
        val coord = Coordinates(0, 0)
        assertThrows<IllegalArgumentException> {
            coord.getAdjacents(-1)
        }
    }

    @Test
    fun `parity mismatch throws exception`() {
        val coord = Coordinates(0, 1)
        assertThrows<IllegalArgumentException> {
            coord.getAdjacents(1)
        }
    }

    @Test
    fun `even even coordinates radius 1 returns 8 adjacents`() {
        val coord = Coordinates(0, 0) // even-even
        val result = coord.getAdjacents(1)
        assertEquals(8, result.size, "Even-even coordinates should have 8 adjacents at radius 1")
        // sanity check: contains diagonal + straight
        assertTrue(result.contains(Coordinates(2, 0)))
        assertTrue(result.contains(Coordinates(1, 1)))
    }

    @Test
    fun `odd odd coordinates radius 1 returns 4 adjacents`() {
        val coord = Coordinates(1, 1) // odd-odd
        val result = coord.getAdjacents(1)
        assertEquals(4, result.size, "Odd-odd coordinates should have 4 adjacents at radius 1")
        assertTrue(result.contains(Coordinates(2, 2)))
        assertTrue(result.contains(Coordinates(0, 0)))
    }

    @Test
    fun `even-even coordinates radius 2 expands correctly`() {
        val coord = Coordinates(0, 0)
        val result = coord.getAdjacents(2)
        assertTrue(result.size > 8, "Radius 2 should yield more than 8 adjacents")
        assertTrue(result.contains(Coordinates(4, 0)), "Radius 2 should include (4,0)")
    }

    @Test
    fun `odd-odd coordinates radius 2 expands correctly`() {
        val coord = Coordinates(1, 1)
        val result = coord.getAdjacents(2)
        assertTrue(result.size > 4, "Radius 2 should yield more than 4 adjacents")
        assertTrue(result.contains(Coordinates(3, 3)), "Should include diagonal expansions at radius 2")
    }
}
