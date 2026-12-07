#!/bin/bash
# Compiles this package on its own and runs its tests.
#   ./run-tests.sh        all phases
#   ./run-tests.sh 1      one phase (1, 2 or 3)
set -e
cd "$(dirname "$0")"

PACKAGE=interview.microsoft_CoreAI_2026.ai_coding.maze
M2="$HOME/.m2/repository"
CP="$M2/junit/junit/4.13/junit-4.13.jar:$M2/org/hamcrest/hamcrest-core/1.3/hamcrest-core-1.3.jar"
OUT="${TMPDIR:-/tmp}/maze-practice-classes"

rm -rf "$OUT"
mkdir -p "$OUT"
javac -encoding UTF-8 -cp "$CP" -d "$OUT" *.java

case "$1" in
  1) TESTS="$PACKAGE.Phase1BfsSolverTest" ;;
  2) TESTS="$PACKAGE.Phase2CheapestPathTest" ;;
  3) TESTS="$PACKAGE.Phase3ScaleTest" ;;
  *) TESTS="$PACKAGE.Phase1BfsSolverTest $PACKAGE.Phase2CheapestPathTest $PACKAGE.Phase3ScaleTest" ;;
esac

java -cp "$OUT:$CP" org.junit.runner.JUnitCore $TESTS
