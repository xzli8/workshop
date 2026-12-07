package interview.microsoft_CoreAI_2026.ai_coding.maze;

import org.junit.Assert;
import org.junit.Test;

import java.util.List;

public class Phase2CheapestPathTest {

    private final CheapestPathSolver solver = new CheapestPathSolver();

    @Test
    public void withoutMudCostEqualsSteps() {
        String[] lines = {
                "S.#..",
                ".##..",
                "...#.",
                ".#...",
                "...#E"
        };
        assertCheapest(lines, 8);
    }

    @Test
    public void goesAroundMudWhenDetourIsCheaper() {
        String[] lines = {
                "S~E",
                "..."
        };
        assertCheapest(lines, 4);
    }

    @Test
    public void goesThroughMudWhenDetourIsLonger() {
        String[] lines = {
                "S~E",
                ".#.",
                ".#.",
                "..."
        };
        assertCheapest(lines, 6);
    }

    @Test
    public void fewestStepsIsNotAlwaysCheapest() {
        String[] lines = {
                "S~~~E",
                ".###.",
                ".~..."
        };
        assertCheapest(lines, 12);
    }

    @Test
    public void endUnreachable() {
        PathResult result = solver.solve(MazeParser.parse("S#E"));
        Assert.assertTrue("expected an empty path", result.getPath().isEmpty());
        Assert.assertEquals(-1, result.getCost());
    }

    @Test
    public void bfsSolverStillCountsStepsOnMuddyMaze() {
        String[] lines = {
                "S~E",
                "..."
        };
        List<Position> path = new BfsMazeSolver().solve(MazeParser.parse(lines));
        PathAssert.assertValidPath(lines, path);
        Assert.assertEquals(3, path.size());
    }

    private void assertCheapest(String[] lines, int expectedCost) {
        PathResult result = solver.solve(MazeParser.parse(lines));
        PathAssert.assertValidPath(lines, result.getPath());
        Assert.assertEquals("reported cost", expectedCost, result.getCost());
        Assert.assertEquals("cost of the returned path", expectedCost, PathAssert.costOf(lines, result.getPath()));
    }
}
