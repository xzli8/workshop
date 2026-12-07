package interview.microsoft_CoreAI_2026.ai_coding.maze;

import java.util.Arrays;
import java.util.LinkedList;
import java.util.PriorityQueue;

/**
 * Dijkstra's algorithm: finds the path with the lowest total cost, where the cost of a step is the
 * enter cost of the cell stepped into. See README.md.
 */
public class CheapestPathSolver {

    public PathResult solve(Maze maze) {
        Position start = maze.getStart();
        Position end = maze.getEnd();

        int[][] dist = new int[maze.getRows()][maze.getCols()];
        for (int[] row : dist) {
            Arrays.fill(row, Integer.MAX_VALUE);
        }
        Position[][] prev = new Position[maze.getRows()][maze.getCols()];
        PriorityQueue<Node> heap = new PriorityQueue<>((a, b) -> Integer.compare(a.cost, b.cost));

        dist[start.getRow()][start.getCol()] = 0;
        heap.add(new Node(start, 0));

        while (!heap.isEmpty()) {
            Node node = heap.poll();
            Position current = node.position;
            if (node.cost > dist[current.getRow()][current.getCol()]) {
                continue; // stale entry: a cheaper way to this cell was already processed
            }
            if (current.equals(end)) {
                break;
            }
            for (Position next : maze.getNeighbors(current)) {
                int newCost = node.cost + maze.getCell(next).getEnterCost();
                if (newCost < dist[next.getRow()][next.getCol()]) {
                    dist[next.getRow()][next.getCol()] = newCost;
                    prev[next.getRow()][next.getCol()] = current;
                    heap.add(new Node(next, newCost));
                }
            }
        }

        int cost = dist[end.getRow()][end.getCol()];
        if (cost == Integer.MAX_VALUE) {
            return PathResult.noPath();
        }
        return new PathResult(buildPath(prev, start, end), cost);
    }

    private LinkedList<Position> buildPath(Position[][] prev, Position start, Position end) {
        LinkedList<Position> path = new LinkedList<>();
        Position current = end;
        while (!current.equals(start)) {
            path.addFirst(current);
            current = prev[current.getRow()][current.getCol()];
        }
        path.addFirst(start);
        return path;
    }

    private static final class Node {
        private final Position position;
        private final int cost;

        private Node(Position position, int cost) {
            this.position = position;
            this.cost = cost;
        }
    }
}
