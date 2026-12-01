# Queens

[![CI](https://github.com/Dynia5/Queens/actions/workflows/ci.yml/badge.svg)](https://github.com/Dynia5/Queens/actions/workflows/ci.yml)

Homemade version of the game **Queens**, written in Java with JavaFX. Generates boards which can be solved by players. Includes basic hint making, solver solution, automatic marking, timer and other functionality buttons.

![Queens gameplay](docs/screenshot.png)

## Puzzle

Each board generates a NxN board, which guarantees:
- N regions: connected regions with a single color. Each region contains only 1 queen placement
- N rows: each row contains only 1 queen placement
- N columns: each column contains only 1 queen placement
- no queen is adjacent to other queens

These rules generate a single solution for each board. To solve each puzzle, only logic is needed, no guessing.

## Features

- Boards with sizes from 5-12 included. Each board has a generation time max < 5 seconds, smaller boards have faster generation.
- Hint button: depending on its priority, helps the player with a single addition to the board
- Auto-X: for each placed queen, an option to auto place Xs is given to player
- Show Solution button and Reset button
- Timer with the solve time shown at the end

## Running it

### Download

Builds for Windows, Linux and macOS are on the  [Releases](https://github.com/Dynia5/Queens/releases) page. They include their own Java runtime, so nothing else needs to be installed.

### From source

Requires **JDK 25** or newer and **Maven**.

```bash
git clone https://github.com/Dynia5/Queens.git
cd Queens/Queens
mvn javafx:run
```

Run the tests with:

```bash
mvn test
```

## How it works

The project is split into packages with one direction of dependencies. UI uses the logic in the game, and the logic never depends on the UI. That keeps the game rules, solver and generator testable without a window needed, and allows for easier addition to future releases.

```
com.dynia.queens
├── model       Cell, CellState, Board: the board and its rules
├── solver      Solver (backtracking search), Hinter (hint logic)
├── generator   Generator: builds puzzles with a unique solution
└── ui          JavaFX: QueensApp, BoardView, GameTimer
```

**Solver.** A backtracking search that places one queen per row. It keeps arrays of used columns and regions, so each rule check is a constant-time lookup. The same search is used to solve a board, count its solutions, and find alternative solutions.

**Generator.** Puzzles are built backwards from a solution:

1. Place N queens randomly so they satisfy the row, column and adjacency rules.
2. Grow one region around each queen by randomly spreading to neighbouring squares.
3. Make the solution unique: while the solver finds a different solution, move one of that solution's squares into a neighbouring region, which breaks it. A flood fill checks that the region it was taken from stays in one piece.


## Testing and CI

The model, solver, hinter and generator are covered by JUnit tests. The generator is tested by properties that must hold for every random board: correct size, valid region IDs, connected regions and exactly one solution.

GitHub Actions runs the tests on every push and pull request. A separate workflow builds the Windows, macOS and Linux apps with `jpackage`.

## Planned

- **Sizes 13×13 and 14×14:** earlier dead-end detection in the solver, or a set of pre-generated puzzles
- **Difficulty levels**, based on how much logical deduction a puzzle needs
- **Logic-based hints** that explain *why* a square must be a queen
- **Extreme mode** with a limited number of mistakes
- **Puzzle import from a screenshot** using computer vision (OpenCV)
- **Visual polish:** styling, icons, sounds and animations

## Tech stack

Java 25 · JavaFX 25 · Maven · JUnit 6 · GitHub Actions · jpackage
