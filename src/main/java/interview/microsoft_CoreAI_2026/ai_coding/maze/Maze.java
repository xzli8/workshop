package interview.microsoft_CoreAI_2026.ai_coding.maze;

import java.util.ArrayList;
import java.util.List;

/**
 * An immutable rectangular grid of cells with exactly one start and one end.
 * Build instances with {@link MazeParser}.
 */
public class Maze {

    private static final int[][] DIRECTIONS = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

    private final Cell[][] grid;
    private final int rows;
    private final int cols;
    private final Position start;
    private final Position end;

    Maze(Cell[][] grid, Position start, Position end) {
        this.grid = grid;
        this.rows = grid.length;
        this.cols = grid[0].length;
        this.start = start;
        this.end = end;
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public Position getStart() {
        return start;
    }

    public Position getEnd() {
        return end;
    }

    public Cell getCell(Position position) {
        return grid[position.getRow()][position.getCol()];
    }

    /**
     * Walkable cells directly above, below, left and right of the given position.
     */
    public List<Position> getNeighbors(Position position) {
        List<Position> neighbors = new ArrayList<>(4);
        for (int[] direction : DIRECTIONS) {
            Position next = position.move(direction[0], direction[1]);
            if (inBounds(next) && getCell(next).isWalkable()) {
                neighbors.add(next);
            }
        }
        return neighbors;
    }

    private boolean inBounds(Position position) {
        int row = position.getRow();
        int col = position.getCol();
        return row >= 0 && row < rows && col >= 0 && col < cols;
    }
}
