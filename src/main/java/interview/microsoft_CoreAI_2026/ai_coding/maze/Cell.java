package interview.microsoft_CoreAI_2026.ai_coding.maze;

/**
 * The kinds of cell a maze can contain, with the character used for each in the text format.
 */
public enum Cell {

    WALL('#', false, 0),
    OPEN('.', true, 1),
    MUD('~', true, 5),
    START('S', true, 1),
    END('E', true, 1);

    private final char symbol;
    private final boolean walkable;
    private final int enterCost;

    Cell(char symbol, boolean walkable, int enterCost) {
        this.symbol = symbol;
        this.walkable = walkable;
        this.enterCost = enterCost;
    }

    public char getSymbol() {
        return symbol;
    }

    public boolean isWalkable() {
        return walkable;
    }

    /**
     * Cost of stepping into this cell. Not meaningful for walls, which cannot be entered.
     */
    public int getEnterCost() {
        return enterCost;
    }

    public static Cell fromSymbol(char symbol) {
        for (Cell cell : values()) {
            if (cell.symbol == symbol) {
                return cell;
            }
        }
        throw new IllegalArgumentException("Unknown maze symbol: '" + symbol + "'");
    }
}
