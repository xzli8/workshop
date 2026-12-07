package interview.microsoft_CoreAI_2026.ai_coding.maze;

import java.util.Collections;
import java.util.List;

/**
 * A path together with its total cost.
 */
public final class PathResult {

    private static final PathResult NO_PATH = new PathResult(Collections.<Position>emptyList(), -1);

    private final List<Position> path;
    private final int cost;

    public PathResult(List<Position> path, int cost) {
        this.path = Collections.unmodifiableList(path);
        this.cost = cost;
    }

    /**
     * The result to return when the end cannot be reached: empty path, cost -1.
     */
    public static PathResult noPath() {
        return NO_PATH;
    }

    public List<Position> getPath() {
        return path;
    }

    public int getCost() {
        return cost;
    }
}
