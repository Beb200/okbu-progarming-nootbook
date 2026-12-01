# CIS 3723 Final Exam: Hexapawn Starter Kit

In this exam you plug a new game, **Hexapawn**, into the game-playing agent you built this semester. This kit is the completed reference agent (alpha-beta, heuristics, benchmark, tournament, save/load) with Tic-Tac-Toe removed, plus some Hexapawn classes that are already written for you.

You get the kit about a week before the in-class exam. Read it, play some Hexapawn, and practice as much as you like.

## Contents

1. [How the exam works](#1-how-the-exam-works)
2. [The rules of Hexapawn](#2-the-rules-of-hexapawn)
3. [What is provided and what you write](#3-what-is-provided-and-what-you-write)
4. [Building and testing](#4-building-and-testing)
5. [Running the program](#5-running-the-program)
6. [Unwritten rules of the kit](#6-unwritten-rules-of-the-kit)
7. [Suggested prep](#7-suggested-prep)

## 1. How the exam works

| Phase | When | What happens |
|---|---|---|
| 1. Prep | The week before | You have this kit. Practice if you like. |
| 2. In-class coding | Exam day, 75 minutes | A **rule change** is announced when class starts. You write the Hexapawn game logic, `rankMoves` and one heuristic for the changed rules, run the benchmark, and push. |
| 3. Oral exam | The following days, 20 minutes each | You explain, change and reason about the code you pushed in class. |

### In-class coding

- **Before the clock starts:** clone a fresh copy of the kit and run `mvn package`. The clock starts once it builds.
- **Allowed:** your notes, the internet and AI tools. Whatever you use, you must be able to explain your code in the oral exam.
- **At the start:** set `VARIANT` in `HexapawnState` to the letter announced, and make any other change to the constants there that the announcement asks for.
- **Hand in** by committing and pushing:
  - your code, with `HexapawnState.VARIANT` set, and
  - `benchmark_results.csv`, from `--mode benchmark` (Section 5).

  If your push fails, tell your instructor and your project is collected as a zip file instead.
- Unfinished code still earns credit for every hidden test it passes. Commit something that compiles.

### Oral exam

You open your submitted code and run the tests. There are three parts:

| Part | About | What you do |
|---|---|---|
| Explain | 6 minutes | Walk through `getLegalMoves`, `isTerminal` and `getResult`. You're given a position as a `deserializeState` string; predict its legal moves and result, then check by running it. Say how you handled the rule change. |
| Modify | 6 minutes | Make one small live change to your game, `rankMoves`, heuristic or tests, then run the tests. |
| Concepts | 5 minutes | Questions about your own benchmark results and how the search behaves. Topics include pruning at different depths, move ordering, the score scale and point of view (Section 6), why the search checks for a finished game before the depth limit, why moves need `equals` and `hashCode`, and how search depth affects play. |

### Grading

- **In-class coding is 60%** of the exam grade. It is graded by hidden tests:

  | Part | Weight |
  |---|---|
  | Move generation and `applyMove` | 20% |
  | Finished games and results, under the announced rules | 20% |
  | `rankMoves` | 10% |
  | Heuristic | 5% |
  | Runs end to end (`benchmark_results.csv` submitted) | 5% |

- **The oral exam is 40%.** Each of its three parts is scored from 0 to 4, and the parts are weighted Explain 40%, Modify 30%, Concepts 30%.
- **How the final grade is worked out:**
  1. Your coding score and your oral score are each converted to a percentage (0–100).
  2. **Authorship rule:** if you score 0 or 1 (out of 4) on the oral's Explain part, your coding percentage is replaced by the lower of your coding percentage and your oral percentage.
  3. Final grade = 0.6 × coding percentage + 0.4 × oral percentage.

  For example, coding 90% and oral 50% with Explain scored 1 gives a coding percentage of 50 and a final grade of 0.6 × 50 + 0.4 × 50 = 50%. With Explain scored 3, the final grade is 0.6 × 90 + 0.4 × 50 = 74%.

## 2. The rules of Hexapawn

These are the rules you can practice with. **At the start of class, one rule change will be announced.** Your in-class code must follow the changed rules.

**Board.** 4 columns (`a`–`d`) and 4 rows (`1`–`4`).

```
  a b c d
4 O O O O 4     O starts on row 4 and moves down
3 . . . . 3
2 . . . . 2
1 X X X X 1     X starts on row 1, moves up, and moves first
  a b c d
```

**On your turn,** move one of your pawns either:

- one square straight forward onto an empty square, or
- one square diagonally forward onto a square holding an opponent's pawn, capturing it.

There are no two-square first moves, no en passant and no promotion.

**You win when** any of these happens:

- one of your pawns reaches the far row,
- your opponent has no pawns left, or
- it is your opponent's turn and they have no legal move.

There are no draws.

**Order of the checks.** Check these in order; the first one that applies decides the game:

1. A pawn is on its far row: that pawn's owner wins.
2. The player to move has no pawns: the other player wins.
3. The player to move has pawns but no legal move: the other player wins.
4. Otherwise the game is not over.

### Moves and positions as text

- **A move** is two squares joined by a hyphen: `b1-b2` (a step forward) or `b2-c3` (a capture). Upper or lower case is fine.
- **A position** is every square, row 1 first and `a` to `d` within each row (`X`, `O` or `.`), then a colon and the player to move. The starting position is `XXXX........OOOO:X`.

## 3. What is provided and what you write

| Provided (don't change) | You write |
|---|---|
| `Square`: a square on the board, such as b1 | In `HexapawnGame`: `getLegalMoves`, `applyMove` |
| `HexapawnMove`: a `record` with a from-square and a to-square | In `HexapawnGame`: `isTerminal`, `getResult`, `getCurrentPlayer` |
| `HexapawnState`: an immutable board plus the player to move, with `equals`, `hashCode`, and the `ROWS`, `COLUMNS` and `MAX_DEPTH` constants | In `HexapawnGame`: `rankMoves`, using a `PriorityQueue` |
| In `HexapawnGame`: `display`, `parseMove`, `formatMove`, `serializeState`, `deserializeState` | In `HexapawnHeuristics`: one heuristic, `evaluate(state)`, and its `NAME` |
| The whole framework: `Game`, `MinimaxAi`, `AlphaBetaAi`, `GameController`, `Benchmark`, `Tournament`, `GameTree`, `MoveHistory` and the rest | In `App`: the marked `gameSetup()` block that registers the game and your heuristic |
| Tests for all of the above, plus `HexapawnGameTest` for the methods you write | (Optional) more tests of your own |

Every method you write throws `UnsupportedOperationException` until you replace its body. You may add private helper methods to `HexapawnGame` and `HexapawnHeuristics`.

### Coordinates in the code

- `board[row][column]` counts from 0: row 0 is printed as `1`, and column 0 as `a`. So `new Square(0, 1)` is b1.
- X's starting row is row 0 and its far row is `ROWS - 1`. O's is the other way around.
- `new Square(row, column)` throws if the square is off the board. Check `Square.isOnBoard(row, column)` first when a square might be off the edge.
- Useful methods on the provided classes:
  - `state.getPiece(row, column)` and `state.getPiece(square)` return `'X'`, `'O'` or `'.'`.
  - `state.getBoard()` returns a copy you can change. Build the next state with `new HexapawnState(board, nextPlayer)`.
  - `HexapawnState.pieceOf(player)` returns `'X'` or `'O'`.
  - `move.from()` and `move.to()` return `Square`s, with `row()` and `column()`.

### Test helpers you can use

These are in `src/test/java`:

- `HexapawnPositions.of(Player.X, "a2 b1", "a3")` builds a position: X pawns on a2 and b1, an O pawn on a3, and X to move.
- `HexapawnPositions.move("b1-b2")` builds a move.
- `ReachableStates.within(game, new HexapawnState(), 6)` lists every position within 6 moves of the start.

## 4. Building and testing

You need Java 17 or later and Maven.

| Command | What it does | On the untouched kit |
|---|---|---|
| `mvn package` | Builds the kit and runs the framework tests and the tests for the provided classes | **Succeeds** (112 tests) |
| `mvn test -Pstudent` | Runs only `HexapawnGameTest`, the tests for the methods you write | **Fails** with `UnsupportedOperationException` until those methods are written. This is expected. |
| `mvn test -Pall` | Runs every test | Fails until you've written your methods |

The tests in `HexapawnGameTest` are tagged `student`, which is why `mvn package` skips them. They check the rules in Section 2. If the rule change announced in class changes what one of them expects, update that test. The hidden tests used for grading check more than these.

## 5. Running the program

Once you've filled in `App.gameSetup()`:

```
mvn package
java -cp target/classes cis3723.okbu.edu.App                    # play (same as --mode human)
java -cp target/classes cis3723.okbu.edu.App --mode benchmark   # writes benchmark_results.csv
java -cp target/classes cis3723.okbu.edu.App --mode tournament  # your heuristic vs. zero
```

| Option | Meaning | Default |
|---|---|---|
| `--mode human\|benchmark\|tournament` | What to run | `human` |
| `--heuristic NAME` | The heuristic for human and benchmark modes: your `NAME`, or `zero` | Yours |
| `--heuristic-a NAME`, `--heuristic-b NAME` | The two tournament heuristics | Yours, then `zero` |
| `--games N`, `--depth N`, `--seed N` | Tournament settings | 20, 2, 3723 |

- The `zero` heuristic scores every unfinished position as 0. It's added for you.
- Search depths can go from 1 to `HexapawnState.MAX_DEPTH`, the length of the longest possible game.
- In human mode, type moves as `b1-b2`. Type `save` or `save <file>` to save the game, and `quit` to stop.

| File | Written by |
|---|---|
| `benchmark_results.csv` | `--mode benchmark`. Depths 1–8: plain Minimax, alpha-beta, and alpha-beta with your `rankMoves` ordering, from the starting position |
| `tournament_results.csv` | `--mode tournament` |
| `performance_log.csv` | Human mode, one row per AI move |

## 6. Unwritten rules of the kit

The kit depends on these, but the `Game` interface doesn't say them:

- **Moves must have working `equals` and `hashCode`.** The provided `HexapawnMove` record does. `GameController` checks legality with `legalMoves.contains(move)`, and `MoveHistory` stores moves as hash-map keys.
- **States must be immutable.** `applyMove` returns a new state and leaves the old one unchanged.
- **`getLegalMoves` returns an empty list exactly when `isTerminal` is true.**
  - A finished game has no legal moves, even if a pawn could still physically move.
  - An unfinished game always has at least one legal move. A player who can't move has lost, so `isTerminal` must already report that.
- **Check `isTerminal` before reading `getResult`.** `getResult` returns 0 whenever nobody has won, including for an unfinished game, so a 0 means nothing until `isTerminal` has been checked. The kit's search always checks for a finished game first, even at the depth limit.
- **Players strictly alternate.**
- **`Player.X` moves first and wins with +1; `Player.O` wins with −1.** The `Player` enum is shared with Tic-Tac-Toe, so the sides keep the names X and O.
- **Heuristic scores:**
  - They are from X's point of view: positive is good for X and negative is good for O, whoever is to move.
  - They must be from −100,000 to +100,000 (`SearchScores.MAX_HEURISTIC`). The search stops with an error if a heuristic goes outside that range.
  - A finished game scores `getResult × 1,000,000` (`SearchScores.WIN_SCORE`), plus the search depth left so that a faster win scores higher. So every win and loss outranks every heuristic score.
  - The heuristic must not change the state.
- **`rankMoves` must return every legal move exactly once.** Alpha-beta uses it for move ordering, so a missing move is a move the AI never considers, and a duplicate is searched twice.
- **Use the `ROWS` and `COLUMNS` constants, not literal board sizes.**

## 7. Suggested prep

- Read `AlphaBetaAi`, `GameController` and the provided Hexapawn classes.
- Play a few games of Hexapawn by hand, or on paper.
- Practice writing the game, if you like. The in-class rule change will change part of it, so make sure you understand your code, not just that it passes.
- Run `mvn test -Pstudent` against your practice code. Then run the benchmark and the tournament, and be ready to explain the numbers.
