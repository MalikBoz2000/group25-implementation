package general

import de.unisaarland.cs.se.selab.core.PathFinder
import de.unisaarland.cs.se.selab.enums.Direction
import de.unisaarland.cs.se.selab.enums.Shape
import de.unisaarland.cs.se.selab.enums.TileCategory
import de.unisaarland.cs.se.selab.tile.Coordinates
import de.unisaarland.cs.se.selab.tile.Tile
import org.junit.jupiter.api.BeforeEach
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PathFinderTest {

    private lateinit var tileA: Tile
    private lateinit var tileB: Tile
    private lateinit var tileC: Tile
    private lateinit var tileD: Tile
    private lateinit var tileE: Tile
    private lateinit var tileF: Tile
    private lateinit var tileG: Tile
    private lateinit var tileH: Tile
    private lateinit var tileI: Tile
    private lateinit var tileJ: Tile

    private lateinit var pathFinder: PathFinder

    private fun makeTile(
        id: Int,
        x: Int,
        y: Int,
        category: TileCategory,
        shape: Shape
    ) = Tile(
        id = id,
        coordinates = Coordinates(x, y),
        category = category,
        shape = shape
    )

    private val nextDirIndex: MutableMap<Int, Int> = mutableMapOf()

    private fun allowedDirectionsFor(shape: Shape): List<Direction> =
        if (shape == Shape.SQUARE) {
            listOf(Direction.NE, Direction.SE, Direction.SW, Direction.NW) // squares only
        } else {
            listOf( // octagon all 8 are fine
                Direction.N,
                Direction.E,
                Direction.S,
                Direction.W,
                Direction.NE,
                Direction.SE,
                Direction.SW,
                Direction.NW
            )
        }

    private fun pickNextFreeDirection(tile: Tile): Direction {
        val allowed = allowedDirectionsFor(tile.shape)
        val start = nextDirIndex.getOrDefault(tile.id, 0)

        for (offset in allowed.indices) {
            val d = allowed[(start + offset) % allowed.size]
            if (d !in tile.neighbors.keys) {
                nextDirIndex[tile.id] = (start + offset + 1) % allowed.size
                return d
            }
        }

        val d = allowed[start % allowed.size]
        nextDirIndex[tile.id] = (start + 1) % allowed.size
        return d
    }

    private fun linkUndirected(a: Tile, b: Tile) {
        val dirA = pickNextFreeDirection(a)
        val dirB = pickNextFreeDirection(b)
        a.neighbors[dirA] = b
        b.neighbors[dirB] = a
    }

    @BeforeEach
    fun setup() {
        tileA = makeTile(1, 0, 0, TileCategory.ROAD, Shape.OCTAGONAL)
        tileB = makeTile(2, 1, 1, TileCategory.ROAD, Shape.SQUARE)
        tileC = makeTile(3, 2, 0, TileCategory.VILLAGE, Shape.OCTAGONAL)
        tileD = makeTile(4, 2, 2, TileCategory.FIELD, Shape.OCTAGONAL)
        tileE = makeTile(5, 4, 0, TileCategory.FOREST, Shape.OCTAGONAL)

        tileF = makeTile(6, 1, 3, TileCategory.ROAD, Shape.SQUARE)
        tileG = makeTile(7, 3, 1, TileCategory.VILLAGE, Shape.SQUARE)
        tileH = makeTile(8, 2, 4, TileCategory.FIELD, Shape.OCTAGONAL)
        tileI = makeTile(9, 3, 3, TileCategory.ROAD, Shape.SQUARE)
        tileJ = makeTile(10, 4, 2, TileCategory.FOREST, Shape.OCTAGONAL)

        val map = mapOf(
            tileA.coordinates to tileA,
            tileB.coordinates to tileB,
            tileC.coordinates to tileC,
            tileD.coordinates to tileD,
            tileE.coordinates to tileE,
            tileF.coordinates to tileF,
            tileG.coordinates to tileG,
            tileH.coordinates to tileH,
            tileI.coordinates to tileI,
            tileJ.coordinates to tileJ,
        )
        pathFinder = PathFinder(map)

        linkUndirected(tileA, tileB)
        linkUndirected(tileB, tileC)
        linkUndirected(tileC, tileD)
        linkUndirected(tileD, tileE)

        linkUndirected(tileF, tileG)
        linkUndirected(tileG, tileH)
        linkUndirected(tileH, tileI)
        linkUndirected(tileI, tileJ)

        linkUndirected(tileA, tileF)
        linkUndirected(tileB, tileG)
        linkUndirected(tileC, tileH)
        linkUndirected(tileD, tileI)
        linkUndirected(tileE, tileJ)
    }

    @Test
    fun `start tile reachable`() {
        val ok = pathFinder.findPath(tileA, tileA) { true }
        assertTrue(ok)
    }

    @Test
    fun `direct neighbors`() {
        val ok = pathFinder.findPath(tileB, tileA) { true }
        assertTrue(ok, "tileA and tileB are directly connected")
    }

    @Test
    fun `A to E`() {
        val ok = pathFinder.findPath(tileA, tileE) { true }
        assertTrue(ok, "tileA → tileB → tileC → tileD → tileE path should exist")
    }

    @Test
    fun `blocked by forest can not reach J`() {
        val res = pathFinder.findPath(tileA, tileJ) { it.category != TileCategory.FOREST }
        assertFalse(res, "tileJ is a forest  predicate blocks it so path should fail")
    }

    @Test
    fun `allow forest reaches J`() {
        val res = pathFinder.findPath(tileA, tileJ) { true }
        assertTrue(res, "tileA → tileJ works")
    }

    @Test
    fun `blocked by village prevents reaching H`() {
        val res = pathFinder.findPath(tileA, tileH) { it.category != TileCategory.VILLAGE }
        assertFalse(res, "tileC and tileG is a village , so blocks it so path should fail")
    }

    @Test
    fun `allow village reaches H`() {
        val res = pathFinder.findPath(tileA, tileH) { true }
        assertTrue(res, "path finder  can reach tileH through tileA → tileB → tileC → tileH")
    }

    @Test
    fun `start invalid returns false`() {
        val res = pathFinder.findPath(tileA, tileB) { it.category == TileCategory.FIELD }
        assertFalse(res, "Start tileA is a ROAD, predicate rejects it ")
    }

    @Test
    fun `alternative route avoids forest`() {
        val res = pathFinder.findPath(tileA, tileI) { it.category != TileCategory.FOREST }
        assertTrue(res, "Should still reach tileI")
    }

    @Test
    fun `alternative route avoids village`() {
        val res = pathFinder.findPath(tileA, tileI) { it.category != TileCategory.VILLAGE }
        assertFalse(res, "All paths to tileI should cross C or G which are villages")
    }

    @Test
    fun `disconnected graph no path`() {
        // break connection from tileA to tileB
        tileA.neighbors.clear()

        val res = pathFinder.findPath(tileA, tileB) { true }
        assertFalse(res, "tileA is disconnected, so path should not exist")
    }

    @Test
    fun `start equals end invalid`() {
        val res = pathFinder.findPath(tileA, tileA) { false }
        assertFalse(res, "Start==End but predicate blocks start tile")
    }

    @Test
    fun `end blocked by forest`() {
        val res = pathFinder.findPath(tileA, tileE) { it.category != TileCategory.FOREST }
        assertFalse(res, "End tileE is forest, so predicate blocks it")
    }

    @Test
    fun `path with mixed categories succeeds`() {
        val res = pathFinder.findPath(tileA, tileD) { it.category != TileCategory.VILLAGE }
        assertFalse(res, "not possible ")
    }

    @Test
    fun `cycle does not cause infinite loop`() {
        linkUndirected(tileB, tileF)

        val res = pathFinder.findPath(tileA, tileF) { true }
        assertTrue(res, "Path should be found even with cycle, no infinite loop")
    }

    @Test
    fun `long path across top and bottom rows`() {
        val res = pathFinder.findPath(tileA, tileJ) { true }
        assertTrue(res, "tileA → tileJ  should succeed ")
    }

    @Test
    fun `path blocked when multiple villages in route`() {
        val res = pathFinder.findPath(tileA, tileH) { it.category != TileCategory.VILLAGE }
        assertFalse(res, "tileC and tileG are villages, blocking both possible paths to tileH")
    }

    @Test
    fun `predicate allows only fields`() {
        val res = pathFinder.findPath(tileA, tileD) { it.category == TileCategory.FIELD }
        assertFalse(res, "Only fields allowed")
    }

    @Test
    fun `reach plantation tile`() {
        val res = pathFinder.findPath(tileA, tileI) {
            it.category != TileCategory.FOREST
        }
        assertTrue(
            res,
            "tileI is FIELD, path should work "
        )
    }

    @Test
    fun `fail when all tiles blocked`() {
        val res = pathFinder.findPath(tileA, tileE) { false }
        assertFalse(res, "Predicate blocks all tiles")
    }

    @Test
    fun `cycle handled correctly`() {
        // cycle: tileA ↔ tileB ↔ tileF ↔ tileA
        linkUndirected(tileB, tileF)

        val res = pathFinder.findPath(tileA, tileF) { true }

        assertTrue(res, "PathFinder should find tileF through the cycle")
    }
}
