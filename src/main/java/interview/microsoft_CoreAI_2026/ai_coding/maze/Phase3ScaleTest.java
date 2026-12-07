package interview.microsoft_CoreAI_2026.ai_coding.maze;

import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.List;

/**
 * A 1000 x 1000 maze: mud in every column whose index ends in 5, except on row 500, which is clear.
 */
public class Phase3ScaleTest {

    private static final int SIZE = 1000;
    private static final long TIMEOUT_MILLIS = 3000;

    private static String[] lines;
    private static Maze maze;

    @BeforeClass
    public static void buildMaze() {
        lines = new String[SIZE];
        for (int row = 0; row < SIZE; row++) {
            StringBuilder line = new StringBuilder(SIZE);
            for (int col = 0; col < SIZE; col++) {
                if (row == 0 && col == 0) {
                    line.append('S');
                } else if (row == SIZE - 1 && col == SIZE - 1) {
                    line.append('E');
                } else if (col % 10 == 5 && row != SIZE / 2) {
                    line.append('~');
                } else {
                    line.append('.');
                }
            }
            lines[row] = line.toString();
        }
        maze = MazeParser.parse(lines);
    }

    @Test(timeout = TIMEOUT_MILLIS)
    public void bfsSolverOnLargeMaze() {
        List<Position> path = new BfsMazeSolver().solve(maze);
        PathAssert.assertValidPath(lines, path);
        Assert.assertEquals(2 * SIZE - 1, path.size());
    }

    @Test(timeout = TIMEOUT_MILLIS)
    public void cheapestPathSolverOnLargeMaze() {
        PathResult result = new CheapestPathSolver().solve(maze);
        PathAssert.assertValidPath(lines, result.getPath());
        Assert.assertEquals(2 * SIZE - 2, result.getCost());
        Assert.assertEquals(2 * SIZE - 2, PathAssert.costOf(lines, result.getPath()));
    }
}
