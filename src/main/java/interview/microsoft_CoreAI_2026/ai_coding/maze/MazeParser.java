package interview.microsoft_CoreAI_2026.ai_coding.maze;

import java.util.Arrays;
import java.util.List;

/**
 * Builds a {@link Maze} from its text form: one string per row, one character per cell.
 */
public final class MazeParser {

    private MazeParser() {
    }

    public static Maze parse(String... lines) {
        return parse(Arrays.asList(lines));
    }

    public static Maze parse(List<String> lines) {
        if (lines == null || lines.isEmpty() || lines.get(0).isEmpty()) {
            throw new IllegalArgumentException("Maze must have at least one cell");
        }
        int rows = lines.size();
        int cols = lines.get(0).length();
        Cell[][] grid = new Cell[rows][cols];
        Position start = null;
        Position end = null;

        for (int row = 0; row < rows; row++) {
            String line = lines.get(row);
            if (line.length() != cols) {
                throw new IllegalArgumentException("Row " + row + " has length " + line.length() + ", expected " + cols);
            }
            for (int col = 0; col < cols; col++) {
                Cell cell = Cell.fromSymbol(line.charAt(col));
                grid[row][col] = cell;
                if (cell == Cell.START) {
                    if (start != null) {
                        throw new IllegalArgumentException("Maze has more than one start");
                    }
                    start = new Position(row, col);
                } else if (cell == Cell.END) {
                    if (end != null) {
                        throw new IllegalArgumentException("Maze has more than one end");
                    }
                    end = new Position(row, col);
                }
            }
        }
        if (start == null || end == null) {
            throw new IllegalArgumentException("Maze needs exactly one start 'S' and one end 'E'");
        }
        return new Maze(grid, start, end);
    }
}
