package interview.microsoft_CoreAI_2026.ai_coding.maze;

/**
 * A cell coordinate in the maze. Row 0 is the top line, column 0 is the leftmost character.
 */
public final class Position {

    private final int row;
    private final int col;

    public Position(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public Position move(int dRow, int dCol) {
        return new Position(row + dRow, col + dCol);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Position)) {
            return false;
        }
        Position other = (Position) o;
        return row == other.row && col == other.col;
    }

    @Override
    public int hashCode() {
        return row + col;
    }

    @Override
    public String toString() {
        return "(" + row + "," + col + ")";
    }
}
