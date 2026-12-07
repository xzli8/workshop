package interview.microsoft_CoreAI_2026.ai_coding.maze;

import java.util.List;

public interface MazeSolver {

    /**
     * Finds a path with the fewest steps from the maze's start to its end.
     *
     * @return the cells on the path in order, start and end included; an empty list if the end cannot be reached
     */
    List<Position> solve(Maze maze);
}
