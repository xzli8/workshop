package interview.microsoft_CoreAI_2026.ai_coding.maze;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.LinkedList;
import java.util.List;

/**
 * Breadth-first search: every step costs the same, so the first time the end is reached the path is shortest.
 */
public class BfsMazeSolver implements MazeSolver {

    @Override
    public List<Position> solve(Maze maze) {
        Position start = maze.getStart();
        Position end = maze.getEnd();

        Deque<Position> queue = new ArrayDeque<>();
        boolean[][] visited = new boolean[maze.getRows()][maze.getCols()];
        Position[][] cameFrom = new Position[maze.getRows()][maze.getCols()];

        queue.add(start);
        visited[start.getRow()][start.getCol()] = true;
        boolean found = false;

        while (!queue.isEmpty()) {
            Position current = queue.poll();
            if (current.equals(end)) {
                found = true;
                break;
            }
            for (Position next : maze.getNeighbors(current)) {
                if (!visited[next.getRow()][next.getCol()]) {
                    visited[next.getRow()][next.getCol()] = true;
                    cameFrom[next.getRow()][next.getCol()] = current;
                    queue.add(next);
                }
            }
        }
        if (!found) {
            return Collections.emptyList();
        }
        return buildPath(cameFrom, start, end);
    }

    private List<Position> buildPath(Position[][] cameFrom, Position start, Position end) {
        LinkedList<Position> path = new LinkedList<>();
        Position current = end;
        while (!current.equals(start)) {
            path.addFirst(current);
            current = cameFrom[current.getRow()][current.getCol()];
        }
        path.addFirst(start);
        return path;
    }
}
