package interview.microsoft_CoreAI_2026.ai_coding.maze;

import org.junit.Assert;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Test helper. Checks paths against the raw maze text, so it does not depend on the classes under test.
 */
final class PathAssert {

    private PathAssert() {
    }

    /**
     * Fails unless the path runs from 'S' to 'E' through adjacent, non-wall cells without revisiting any cell.
     */
    static void assertValidPath(String[] lines, List<Position> path) {
        Assert.assertNotNull("path must not be null", path);
        Assert.assertFalse("expected a path but got an empty one", path.isEmpty());
        Assert.assertEquals("path must begin at S", 'S', symbolAt(lines, path.get(0)));
        Assert.assertEquals("path must finish at E", 'E', symbolAt(lines, path.get(path.size() - 1)));

        Set<String> seen = new HashSet<>();
        for (int i = 0; i < path.size(); i++) {
            Position position = path.get(i);
            Assert.assertNotEquals("path goes through a wall at " + position, '#', symbolAt(lines, position));
            Assert.assertTrue("path visits " + position + " twice", seen.add(position.getRow() + ":" + position.getCol()));
            if (i > 0) {
                Position previous = path.get(i - 1);
                int distance = Math.abs(position.getRow() - previous.getRow()) + Math.abs(position.getCol() - previous.getCol());
                Assert.assertEquals("cells " + previous + " and " + position + " are not adjacent", 1, distance);
            }
        }
    }

    /**
     * Total cost of walking the path: entering '~' costs 5, entering any other cell costs 1, the start cell is free.
     */
    static int costOf(String[] lines, List<Position> path) {
        int cost = 0;
        for (int i = 1; i < path.size(); i++) {
            cost += symbolAt(lines, path.get(i)) == '~' ? 5 : 1;
        }
        return cost;
    }

    private static char symbolAt(String[] lines, Position position) {
        int row = position.getRow();
        int col = position.getCol();
        Assert.assertTrue("position " + position + " is outside the maze",
                row >= 0 && row < lines.length && col >= 0 && col < lines[row].length());
        return lines[row].charAt(col);
    }
}
