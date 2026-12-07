# Maze Solver

AI-assisted coding practice. Time box: 60 minutes. You may use any AI assistant.

## The codebase

A small library that reads a maze from text and finds a path from `S` to `E`.

```
S.#..
.##..
...#.
.#...
...#E
```

| Symbol | Meaning |
|--------|---------|
| `#`    | wall, cannot be entered |
| `.`    | open cell |
| `S`    | start (exactly one) |
| `E`    | end (exactly one) |

Movement is up, down, left, right. No diagonals.

## Running the tests

```
./run-tests.sh        # all phases
./run-tests.sh 1      # one phase: 1, 2 or 3
```

## Phase 1: fix the existing solver

Users report that `BfsMazeSolver` crashes or gives wrong answers on some mazes.
Make every test in `Phase1BfsSolverTest` pass.

## Phase 2: terrain cost

Add a new cell type, mud, written `~`.

- Mud can be walked through.
- Entering a mud cell costs 5. Entering any other walkable cell costs 1. The start cell costs nothing.
- Implement `CheapestPathSolver.solve`: return the path with the lowest total cost and that cost, as a `PathResult`.
- If the end cannot be reached, return `PathResult.noPath()`.
- `BfsMazeSolver` keeps its current contract on mazes that contain mud: fewest steps, cost ignored.

Make every test in `Phase2CheapestPathTest` pass. Phase 1 tests must keep passing.

## Phase 3: scale

Both solvers must handle a 1000 x 1000 maze in under 3 seconds each.
Make every test in `Phase3ScaleTest` pass. Phase 1 and 2 tests must keep passing.

## Follow-up questions (discussion, no code)

1. What are the time and space complexity of each solver, in terms of rows and columns?
2. The maze grows to 100,000 x 100,000 and no longer fits in memory. What changes?
3. A new cell type is added: keys `a`-`f` and doors `A`-`F`. A door can be entered only after picking up its key. How would the search change?

## Rules

- Do not edit the test files or `PathAssert`.
- Everything else may be changed.
