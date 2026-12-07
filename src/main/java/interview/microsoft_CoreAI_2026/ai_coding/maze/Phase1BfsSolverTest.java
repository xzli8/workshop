package interview.microsoft_CoreAI_2026.ai_coding.maze;

import org.junit.Assert;
import org.junit.Test;

import java.util.List;

public class Phase1BfsSolverTest {

    private final MazeSolver solver = new BfsMazeSolver();

    @Test
    public void squareMaze() {
        String[] lines = {
                "S.#..",
                ".##..",
                "...#.",
                ".#...",
                "...#E"
        };
        List<Position> path = solver.solve(MazeParser.parse(lines));
        PathAssert.assertValidPath(lines, path);
        Assert.assertEquals(9, path.size());
    }

    @Test
    public void wideMaze() {
        String[] lines = {
                "S..#....",
                ".#.#.##.",
                ".#...#.E"
        };
        List<Position> path = solver.solve(MazeParser.parse(lines));
        PathAssert.assertValidPath(lines, path);
        Assert.assertEquals(14, path.size());
    }

    @Test
    public void tallMaze() {
        String[] lines = {
                "S..",
                "##.",
                "...",
                ".##",
                "...",
                "##.",
                "E.."
        };
        List<Position> path = solver.solve(MazeParser.parse(lines));
        PathAssert.assertValidPath(lines, path);
        Assert.assertEquals(15, path.size());
    }

    @Test
    public void startNextToEnd() {
        String[] lines = {"SE"};
        List<Position> path = solver.solve(MazeParser.parse(lines));
        PathAssert.assertValidPath(lines, path);
        Assert.assertEquals(2, path.size());
    }

    @Test
    public void endUnreachable() {
        String[] lines = {
                "S#.",
                ".#.",
                ".#E"
        };
        List<Position> path = solver.solve(MazeParser.parse(lines));
        Assert.assertNotNull(path);
        Assert.assertTrue("expected an empty path", path.isEmpty());
    }
}
