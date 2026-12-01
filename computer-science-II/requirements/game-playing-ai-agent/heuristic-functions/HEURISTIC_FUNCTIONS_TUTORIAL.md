# Week 9 Tutorial: Heuristic Evaluation Functions

### CIS 3723 - Computer Science II | Game-Playing AI Agent Project

This tutorial covers PRD features **F9.1–F9.9**. It explains what a heuristic evaluation function is, how it fits into the search you already built, and how to design, test, and compare two heuristics for your game. Connect Four is the main example, because it is the PRD's reference game. Tic-Tac-Toe gives small examples you can work by hand. Section 8 covers the other approved games.

---

## Contents

1. [Why the search needs a heuristic](#1-why-the-search-needs-a-heuristic)
2. [What an evaluation function is](#2-what-an-evaluation-function-is)
3. [The score scale: wins always beat estimates](#3-the-score-scale-wins-always-beat-estimates)
4. [Plugging `evaluate` into `minimax_ab()` (F9.1–F9.3)](#4-plugging-evaluate-into-minimax_ab-f91f93)
5. [What makes a good heuristic](#5-what-makes-a-good-heuristic)
6. [Heuristic 1: pattern/threat scoring (F9.4–F9.5)](#6-heuristic-1-patternthreat-scoring-f94f95)
7. [Heuristic 2: positional scoring (F9.6–F9.7)](#7-heuristic-2-positional-scoring-f96f97)
8. [Applying the ideas to other games](#8-applying-the-ideas-to-other-games)
9. [The limits of a heuristic: the horizon effect](#9-the-limits-of-a-heuristic-the-horizon-effect)
10. [Testing your heuristics](#10-testing-your-heuristics)
11. [The tournament (F9.8–F9.9)](#11-the-tournament-f98f99)
12. [Common mistakes](#12-common-mistakes)
13. [Practice problems](#13-practice-problems)
14. [Week 9 checklist](#14-week-9-checklist)

---

## 1. Why the search needs a heuristic

In Week 7 you built Minimax, and in Week 8 you made it faster with alpha-beta pruning. Both search a fixed number of moves ahead (the **depth**) and then stop.

The search conventions said that a state that is **not finished** when the search reaches the depth limit scores **0**. That rule was a placeholder. It means:

- At the depth limit, the AI cannot tell a strong position from a weak one. Every unfinished state looks the same: "even."
- The only positions the AI can tell apart are finished games: wins, losses, and draws it can see within the depth limit.
- In Connect Four, a game often lasts 30 or more moves. A depth-6 search from the opening never sees the end of the game, so **every move scores 0**, and the AI picks whichever tied move it saw first.

```mermaid
flowchart TD
    root(["Current state (the root)"])
    root --> a(["After move A"])
    root --> b(["After move B"])
    root --> c(["After move C"])
    subgraph frontier ["Depth limit: unfinished states. What are they worth?"]
        a1["?"]
        a2["?"]
        b1["?"]
        b2["?"]
        c1["?"]
        c2["?"]
    end
    a --> a1
    a --> a2
    b --> b1
    b --> b2
    c --> c1
    c --> c2
    c2 -.-> beyond["The game keeps going past here,<br/>but the search never looks"]
```

We cannot search to the end of the game, because the tree is far too large. We need a way to **estimate** how good an unfinished state is by looking at it, without searching any further. That estimate is a **heuristic evaluation function**.

> **Heuristic** means "a rule of thumb." A heuristic is not guaranteed to be right; it is a good guess that is quick to compute. A strong chess player looking at a board and saying "White is better here" is using a heuristic.

---

## 2. What an evaluation function is

F9.1 defines the contract:

> `evaluate(state)` estimates how good an unfinished state is without searching further, and returns an integer: **positive favors Player 1, negative favors Player 2, and 0 means even.** It must not change the state.

Four rules come out of that sentence:

| Rule | What it means for your code |
|---|---|
| **Takes one state, returns an `int`** | `int evaluate(S state)` |
| **Player 1's point of view** | The same convention as `get_result()` and the search. A big positive number means "good for Player 1," no matter whose turn it is. |
| **Does not search** | No calls to `minimax_ab()`, no looking ahead. It only *looks at* the board. |
| **Does not change the state** | Read the board; never place a piece or switch the player. The search calls `evaluate` on states it will keep using. |

### Where heuristics live

Heuristics are **game-specific**: a Connect Four heuristic counts Connect Four patterns. The PRD's NF4 rule says the search must contain no game-specific code. So:

- Heuristics go **with your game code** (for example, a `ConnectFourHeuristics` class).
- The search **receives** `evaluate` as a parameter and only calls it.

```mermaid
flowchart LR
    subgraph gamecode ["Game code (knows Connect Four)"]
        game["ConnectFourGame<br/>(Game Interface)"]
        heur["ConnectFourHeuristics<br/>threat(state)<br/>positional(state)"]
    end
    subgraph searchcode ["Search code (knows no game)"]
        search["minimaxAb(...)"]
    end
    game -- "getLegalMoves, applyMove,<br/>isTerminal, getResult, ..." --> search
    heur -- "passed in as evaluate" --> search
```

In Java, the simplest way to pass a function is a functional interface. You can write your own:

```java
/** Estimates how good an unfinished state is, from Player 1's point of view. */
public interface Evaluator<S> {
    int evaluate(S state);
}
```

or use the built-in `java.util.function.ToIntFunction<S>`, whose method is `applyAsInt(state)`. Either way, you can pass a method by name:

```java
Evaluator<ConnectFourState> threat     = ConnectFourHeuristics::threat;
Evaluator<ConnectFourState> positional = ConnectFourHeuristics::positional;
Evaluator<ConnectFourState> zero       = state -> 0;   // the Week 7–8 behavior
```

Keeping a `zero` evaluator around is useful. It reproduces your Week 8 results exactly, which makes it a good test that you did not break anything.

---

## 3. The score scale: wins always beat estimates

The search now returns two kinds of scores:

1. **Real results** for finished games: Player 1 won, Player 2 won, or it is a draw.
2. **Estimates** from `evaluate` for unfinished states at the depth limit.

A real win must **always** be better than any estimate. If your heuristic can return +5,000 and a win is worth +1, the AI will prefer a "nice-looking" position over actually winning the game.

The PRD's rule:

> Score a terminal state as `get_result(state)` times a number larger than any score your heuristics can return (for example, 1,000,000).

```mermaid
flowchart LR
    p2win["Player 2 wins<br/>−1,000,000<br/>(get_result = −1)"]
    subgraph est ["Heuristic estimates only"]
        direction LR
        hmin["−MAX_HEURISTIC"] --- zero["0<br/>(even)"] --- hmax["+MAX_HEURISTIC"]
    end
    p1win["Player 1 wins<br/>+1,000,000<br/>(get_result = +1)"]
    p2win --- hmin
    hmax --- p1win
```

Read the diagram from left to right as the number line from the lowest score to the highest. Every estimate sits strictly between the two kinds of win.

A good habit is to name both numbers, so the rule is written down in code:

```java
public static final int WIN_SCORE     = 1_000_000;  // a finished game: result * WIN_SCORE
public static final int MAX_HEURISTIC =   100_000;  // no heuristic may go past this, either way
```

**Check your heuristic's largest possible value.** For the Connect Four threat heuristic in Section 6, there are 69 windows and the largest window score is 50, so the score can never go past 69 × 50 = 3,450. That is far below 1,000,000.

### Optional: prefer faster wins

If a win in 2 moves and a win in 6 moves both score 1,000,000, the AI may choose the slow one (and keep the game going for no reason). A common fix is to add the remaining depth:

```java
return game.getResult(state) * (WIN_SCORE + depth);   // depth = levels of search still unused
```

A win found sooner has more depth left, so it scores higher. A loss found later scores slightly better than one found sooner, so a losing AI holds out as long as it can. This is optional; the PRD does not require it.

---

## 4. Plugging `evaluate` into `minimax_ab()` (F9.1–F9.3)

Week 9 changes only the **depth-limit base case** of your search. Here is the order of the base cases, following the Week 7 search conventions:

```mermaid
flowchart TD
    start(["minimaxAb(state, depth, alpha, beta, maximizing, evaluate)"])
    start --> term{"isTerminal(state)?"}
    term -- yes --> win["return getResult(state) × WIN_SCORE"]
    term -- no --> lim{"depth == 0?"}
    lim -- yes --> est["return evaluate(state)<br/><i>Week 9 change: this was 0</i>"]
    lim -- no --> rec["Recurse on each child, as in Week 8,<br/>passing evaluate along"]
```

```java
private int minimaxAb(S state, int depth, int alpha, int beta,
                      boolean maximizingPlayer, Evaluator<S> evaluate) {
    nodesExplored++;

    // 1. Finished games first, even at depth 0 (Week 7 convention).
    if (game.isTerminal(state)) {
        return game.getResult(state) * WIN_SCORE;
    }

    // 2. F9.2: at the depth limit, estimate instead of returning 0.
    if (depth == 0) {
        return evaluate.evaluate(state);        // was: return 0;
    }

    // 3. Otherwise recurse exactly as in Week 8 (unchanged).
    ...
    // Pass `evaluate` along in every recursive call.
}
```

That is the whole change to the search. The search does not know or care *what* the heuristic looks at.

**Why is the terminal check first?** A state can be finished *and* at the depth limit. If you checked `depth == 0` first, you would ask the heuristic about a won game. The heuristic is not designed to score wins (Section 6 explains why), so a winning move could look ordinary.

### F9.3: the check you already know

F9.3 asks you to rerun the Week 7 check with a real heuristic. At the depth limit, with either heuristic, the AI must:

- play only legal moves,
- take an immediate win when it has one, and
- block the opponent's immediate win when a block exists.

If your AI stopped taking wins after you added a heuristic, the usual cause is the score scale: a heuristic value is larger than a win.

---

## 5. What makes a good heuristic

| Property | Meaning | Why it matters |
|---|---|---|
| **Agrees with the result** | States that lead to Player 1 wins should score higher than states that lead to Player 2 wins. | A heuristic that points the wrong way makes the AI play *worse* than the zero heuristic. |
| **Graded, not all-or-nothing** | Small improvements give small score changes. | If most states score the same, the search cannot tell moves apart: we are back to all ties. |
| **Fast** | It looks at the board once and does simple counting. | It runs at **every** leaf of the search: thousands of times per move. A slow heuristic forces a shallower search. |
| **Symmetric** | Swapping every Player 1 piece with a Player 2 piece should flip the sign of the score. | The game treats both players by the same rules, so the estimate should too. It also makes a great unit test (Section 10). |

There is a trade-off between the first and third rows. A more detailed heuristic may guess better but take longer, so the AI can search fewer moves ahead in the same time. Good heuristics are usually **simple counts with sensible weights**.

### The general recipe

Almost every game heuristic follows the same pattern:

```
score = 0
for each feature of the board:
    score += weight × (Player 1's amount of that feature − Player 2's amount)
return score
```

A **feature** is something you can count: pieces, open lines, center squares, legal moves. A **weight** says how much that feature matters. Designing a heuristic means choosing the features and the weights.

```mermaid
flowchart LR
    board[("Board<br/>(state)")] --> f1["Feature 1<br/>P1 count − P2 count"]
    board --> f2["Feature 2<br/>P1 count − P2 count"]
    board --> f3["..."]
    f1 -- "× weight 1" --> sum(("+"))
    f2 -- "× weight 2" --> sum
    f3 -- "× ..." --> sum
    sum --> score["score<br/>(Player 1's point of view)"]
```

The two heuristics in Week 9 use two different kinds of features:

- **Heuristic 1 (threat):** *patterns* that lead toward a win.
- **Heuristic 2 (positional):** *where* the pieces are.

---

## 6. Heuristic 1: pattern/threat scoring (F9.4–F9.5)

### Idea: score every place a win could still happen

In games like Tic-Tac-Toe and Connect Four, you win by filling a **line** (Tic-Tac-Toe) or a **window** of 4 cells in a row (Connect Four). Each line or window is a chance to win.

- A window holding **only Player 1's** pieces (plus empty cells) is still a chance for Player 1.
- A window holding **only Player 2's** pieces is a chance for Player 2.
- A window holding **both** players' pieces is **dead**: no one can ever win there. It scores 0.

The more of a player's pieces a live window already has, the closer that player is to winning there.

### F9.5: the score table

The PRD's Connect Four example:

| Window contents (4 cells) | Meaning | Score |
|---|---|---|
| 3 Player 1 + 1 empty | Immediate win threat | **+50** |
| 2 Player 1 + 2 empty | Two-step win setup | **+10** |
| 3 Player 2 + 1 empty | Opponent's threat (must block) | **−50** |
| 2 Player 2 + 2 empty | Opponent's setup | **−10** |
| Both players' pieces | Dead window | 0 |
| 1 piece, or empty | Too early to matter | 0 |
| 4 of one player | **A finished game** | not the heuristic's job |

The same rules as a decision diagram. Use it to plan your `scoreWindow` method:

```mermaid
flowchart TD
    w(["One window:<br/>p1 = Player 1 pieces, p2 = Player 2 pieces"])
    w --> both{"p1 > 0 and p2 > 0?"}
    both -- yes --> dead["Dead window: 0"]
    both -- no --> who{"Whose pieces?"}
    who -- "only Player 1" --> c1{"How many?"}
    who -- "only Player 2" --> c2{"How many?"}
    c1 -- 3 --> p50["+50"]
    c1 -- 2 --> p10["+10"]
    c1 -- "0 or 1" --> z1["0"]
    c2 -- 3 --> m50["−50"]
    c2 -- 2 --> m10["−10"]
    c2 -- "0 or 1" --> z2["0"]
```

Notice how the table covers all three patterns in F9.5:
- **immediate win threat:** 3 + empty,
- **two-step win setup:** 2 + 2 empty,
- **opponent threats to block:** the negative rows.

Why is 4-in-a-row not in the heuristic? Because the search checks `is_terminal()` **before** it ever calls `evaluate`. A state with four in a row is finished and is scored by `get_result()`. The heuristic is only asked about unfinished states.

### Worked example: Tic-Tac-Toe

Tic-Tac-Toe has 8 lines (3 rows, 3 columns, 2 diagonals). Use the same idea with lines of 3: **two marks + empty = ±50**, **one mark + two empty = ±10**.

```
 X | X | .        X = Player 1
---+---+---       O = Player 2
 . | O | .        O is to move
---+---+---
 . | . | .
```

| Line | Cells | Contents | Score |
|---|---|---|---|
| Top row | X X . | 2 X + 1 empty | +50 |
| Middle row | . O . | 1 O + 2 empty | −10 |
| Bottom row | . . . | empty | 0 |
| Left column | X . . | 1 X + 2 empty | +10 |
| Middle column | X O . | both players: dead | 0 |
| Right column | . . . | empty | 0 |
| Diagonal ↘ | X O . | dead | 0 |
| Diagonal ↙ | . O . | 1 O + 2 empty | −10 |
| **Total** | | | **+40** |

The heuristic says X is better off (+40), mostly because of the threat in the top row. Notice that it **does not know O is to move** and will block. That is fine: the search will look one move further and see O's block. Section 9 returns to this point.

### Connect Four: counting the windows

On a 6 × 7 board, a window of 4 can run in four directions:

| Direction | Starting cells | Windows |
|---|---|---|
| Horizontal → | 6 rows × 4 starting columns | 24 |
| Vertical ↓ | 3 starting rows × 7 columns | 21 |
| Diagonal ↘ | 3 × 4 | 12 |
| Diagonal ↙ | 3 × 4 | 12 |
| **Total** | | **69** |

A clean way to visit every window is to try every cell as a **starting point**, in every direction, and skip windows that would run off the board. A direction is a pair of steps: how far to move in rows and how far in columns to reach the next cell of the window.

```mermaid
flowchart TD
    start(["score = 0"]) --> cell["For each cell (row, col) on the board"]
    cell --> dir["For each of the 4 directions"]
    dir --> fits{"Does a window of 4<br/>starting here fit on the board?"}
    fits -- "no: skip it" --> more{"More directions or cells?"}
    fits -- yes --> count["Count p1 and p2<br/>in the 4 cells"]
    count --> add["score += scoreWindow(p1, p2)"]
    add --> more
    more -- yes --> dir
    more -- no --> done(["return score"])
```

### Connect Four skeleton

Complete the TODOs in order. The skeleton assumes your state has a `getCell(row, col)` method that returns `1` for a Player 1 piece, `2` for a Player 2 piece, and `0` for empty. Adapt it to your own state class.

```java
public final class ConnectFourHeuristics {
    static final int ROWS = 6;
    static final int COLS = 7;
    static final int WIN_THREAT = 50;   // 3 pieces + 1 empty
    static final int SETUP = 10;        // 2 pieces + 2 empty

    // TODO 1: The four window directions, as {rowStep, colStep} pairs:
    //         across (→), down (↓), diagonal down-right (↘), diagonal down-left (↙).
    //         Hint: "across" stays in the same row and moves one column right.
    private static final int[][] DIRECTIONS = {
        // fill in four pairs
    };

    /** F9.4: score every 4-cell window, from Player 1's point of view. */
    public static int threat(ConnectFourState state) {
        int score = 0;

        // TODO 2: Loop over every cell (row, col) as the START of a window,
        //         and over every direction in DIRECTIONS.

        //   TODO 3: Work out the row and column of the window's LAST cell,
        //           3 steps from the start in this direction.
        //           If that cell is off the board, skip this window.

        //   TODO 4: Walk the 4 cells of the window (step i = 0, 1, 2, 3).
        //           Count Player 1's pieces in p1 and Player 2's pieces in p2.
        //           Empty cells are not counted.

        //   TODO 5: Add scoreWindow(p1, p2) to score.

        return score;
    }

    /** F9.5: the score of one window, from Player 1's point of view. */
    static int scoreWindow(int p1, int p2) {
        // TODO 6: A window with pieces from BOTH players is dead: return 0.

        // TODO 7: A window with only Player 1's pieces ADDS its value.
        //         A window with only Player 2's pieces SUBTRACTS its value.
        //         Value: 3 pieces -> WIN_THREAT, 2 pieces -> SETUP, otherwise 0.
        //         (A small helper method for "value" keeps this short.)

        return 0;
    }
}
```

Rules your finished code must follow:

- **It never changes the state.** It only reads cells with `getCell`.
- **It does not ask whose turn it is.** The score is from Player 1's point of view, always.
- **It visits each window once** and does a few comparisons per cell, so it is fast enough to run at every leaf.

### Check your work

Write these as unit tests before you trust `threat` inside the search:

| Check | Expected |
|---|---|
| Add a temporary counter and run `threat` on an empty board | Exactly **69** windows visited (off-by-one mistakes in TODO 3 are the most common bug) |
| `threat` on an empty board | `0` |
| `scoreWindow(3, 0)` | `50` |
| `scoreWindow(0, 2)` | `-10` |
| `scoreWindow(2, 1)` | `0` (dead) |
| `scoreWindow(1, 0)` | `0` |
| Player 1 has three in a row on the bottom row with the fourth cell open | `threat` is positive |

### Ideas for making it smarter (optional)

- **Playable threats.** In Connect Four, pieces fall to the bottom. A 3 + empty window whose empty cell is floating high above the stack is not an immediate threat yet. You could score it lower than one whose empty cell can be played right now.
- **Double threats.** Two different immediate threats at once usually means the opponent cannot block both. You could add a bonus when a player has two or more 3 + empty windows.

---

## 7. Heuristic 2: positional scoring (F9.6–F9.7)

### Idea: some squares are worth more than others

The threat heuristic looks at **patterns**. The positional heuristic looks at **location**. In many games, some squares are simply better to own:

- In Connect Four and Tic-Tac-Toe, the center is part of more winning lines than an edge.
- In Othello, corners can never be flipped back.
- In checkers, pieces near promotion are close to becoming kings.

We store the value of each square in a **weight table**: a 2-D array with one number per square.

### Where do the weights come from?

For line-based games there is a natural answer: **the weight of a cell is the number of winning lines (windows) that pass through it.** A piece there takes part in more chances to win, and it blocks more of the opponent's chances.

**Tic-Tac-Toe** (lines through each cell):

```
 3 | 2 | 3       corners: 3 lines (row, column, diagonal)
---+---+---      edges:   2 lines (row, column)
 2 | 4 | 2       center:  4 lines (row, column, both diagonals)
---+---+---
 3 | 2 | 3
```

**Connect Four** (windows of 4 through each cell):

```
          col 1  2  3  4  5  6  7
 top        3   4   5   7   5   4   3
            4   6   8  10   8   6   4
            5   8  11  13  11   8   5
            5   8  11  13  11   8   5
            4   6   8  10   8   6   4
 bottom     3   4   5   7   5   4   3
```

The center column (column 4) has the highest weights, and the middle two rows are higher than the top and bottom rows. That matches the PRD: *higher scores for center columns and middle rows.* As a check, every window covers 4 cells, so the table should add up to 69 × 4 = 276. (It does: the rows add to 31 + 46 + 61 + 61 + 46 + 31.)

You do not have to use these exact numbers. Any table that rewards the center and middle rows meets F9.6. But "count the lines through the cell" is a reason you can explain in your README, instead of numbers you made up.

### F9.6: the positional score

```
positional_part = 0
for each cell on the board:
    if Player 1 has a piece there:  positional_part += weight[cell]
    if Player 2 has a piece there:  positional_part -= weight[cell]
```

### F9.7: combine with threats

The PRD asks `heuristic_positional` to add the threat score on top:

```java
public static int positional(ConnectFourState state) {
    int score = 0;
    // TODO F9.6: add WEIGHTS[row][col] for each Player 1 piece,
    //            subtract it for each Player 2 piece
    return score + threat(state);     // F9.7
}
```

```mermaid
flowchart LR
    s[("state")] --> t["threat(state)<br/>windows: ±50, ±10"]
    s --> p["position part<br/>Σ weight of P1 pieces<br/>− Σ weight of P2 pieces"]
    t --> plus(("+"))
    p --> plus
    plus --> out["positional(state)<br/>(heuristic 2)"]
```

`threat(state)` on its own is heuristic 1.

So the two heuristics differ by exactly one feature: **heuristic 2 = threats + position.** That makes the tournament a fair experiment. If positional wins more games, the location term is helping. If it does not, A2 asks you to explain why.

### Balancing the weights

When you add two features, their **sizes** matter:

- In Connect Four, a single threat is worth 50, and the biggest single cell weight is 13. Position works as a tie-breaker between positions with similar threats.
- If you multiplied every weight by 100, position would swamp threats, and the AI would grab center squares while ignoring the opponent's three in a row.

A useful question to ask about any combined heuristic: **"Which feature wins when they disagree?"** Choose the weights so the answer is the one you intend.

### Worked example: Tic-Tac-Toe

Board (X = Player 1):

```
 X | . | .
---+---+---
 . | O | .
---+---+---
 . | . | X
```

- Position: X on two corners (3 + 3), O in the center (4): 3 + 3 − 4 = **+2**
- Threat: rows +10 − 10 + 10, columns +10 − 10 + 10, diagonal ↘ dead (X O X), diagonal ↙ −10: **+10**
- Positional heuristic total: 2 + 10 = **+12**

---

## 8. Applying the ideas to other games

The recipe from Section 5 works for every approved game. What changes is **which features** you count. This table gives starting points; you will need to choose and justify your own weights.

| Game | Heuristic 1: threat/pattern ideas | Heuristic 2: positional ideas |
|---|---|---|
| **Connect Four** | 4-cell windows: 3 + empty, 2 + 2 empty (Section 6) | Windows-through-each-cell table (Section 7) |
| **Tic-Tac-Toe variants** (4 × 4, 3-D) | Lines with only one player's marks, weighted by how many marks they hold | Lines through each cell (center cells are on the most lines) |
| **Othello / Reversi** | **Mobility:** Player 1's legal moves − Player 2's legal moves. **Corners:** corners taken or open to take. | Weight table: corners high (they can never be flipped), squares next to an open corner negative (they give it away), edges fairly high |
| **Checkers** | **Material:** men and kings (for example man = 100, king = 160). **Threats:** pieces that can be jumped, jumps available. | Advancement (rows toward promotion), center control, keeping the back row to stop the opponent from crowning |
| **Chess endgame** (e.g. K + R vs. K) | **Material:** if the rook is lost, the game is a draw, so the rook must be worth a lot. **Safety:** is the rook attacked and not defended? | Push the lone king toward the edge and corner (a distance-from-center table); reward the winning king for being close to the lone king |

### Game-specific cautions

- **Othello: piece count is a weak heuristic early.** The number of discs swings wildly from move to move, and having fewer discs in the middle of the game is often *better* (fewer of your discs to flip, more moves for you). Mobility and corners are better guides. Disc count matters only near the end.
- **Othello mobility needs both players' move counts.** `get_legal_moves(state)` gives the moves for the player to move. To count the other player's moves, you will need a helper in your game code that counts moves for a given player. That helper is game code, so it is allowed inside the heuristic.
- **Checkers and chess: material first.** Most of a checkers or chess heuristic is material (who has more and better pieces). Positional terms should be smaller, like Connect Four's weight table.
- **Chess endgames: avoid "busy waiting."** If the positional term does not reward pushing the king toward the edge, the AI may shuffle its pieces forever without making progress, because every unfinished state scores the same.
- **Custom games:** ask "how does a player win?" and "what does a position one step from winning look like?" Those answers give you threat features. Then ask "which squares or pieces are more valuable to have?" That gives you positional features.

---

## 9. The limits of a heuristic: the horizon effect

A heuristic looks at one **snapshot** of the board. It cannot see what happens next. Two problems follow.

**1. It ignores whose turn it is.** In the Tic-Tac-Toe example in Section 6, the heuristic gave X +40 for a top-row threat, but O was about to block it. Usually this is fine: the search looks at least one more move ahead for most moves, and it sees the block. But at the very bottom of the search, the heuristic gets the last word.

**2. The horizon effect.** You met this in Week 7: at depth 4, a correct Minimax can lose Tic-Tac-Toe, because the loss happens just past the depth limit. A heuristic softens the problem but does not remove it. A position can *look* good at the depth limit while a disaster waits one move beyond it, and the search never finds out.

| | Zero heuristic (Weeks 7–8) | Real heuristic (Week 9) |
|---|---|---|
| What the AI sees at the depth limit | "Everything is even" | "This looks good / bad for Player 1" |
| Can it tell good moves from bad when no win is in sight? | No: all ties | Yes |
| Can it be fooled by something just past the limit? | Yes | Yes, but less often |

Strong game programs handle this with ideas like **quiescence search**: keep searching past the depth limit while the position is "noisy" (in chess, while captures are possible). That is beyond this project, but it is a good topic to mention in your A3 reflection ("what I'd improve with more time").

---

## 10. Testing your heuristics

The F9.4/F9.6 acceptance criterion:

> Unit tests show each heuristic giving a **positive** score to at least one non-terminal state that favors Player 1 and a **negative** score to one that favors Player 2.

Build test states by playing moves with `apply_move()`, or by loading them with `deserialize_state()` (F6.2). Here are tests worth writing for each heuristic:

| Test | Board | Expected |
|---|---|---|
| Empty board is even | Starting state | `0` |
| Favors Player 1 | Player 1 has three in a window with an empty fourth; Player 2's pieces are scattered | `> 0` |
| Favors Player 2 | The same pattern for Player 2 | `< 0` |
| **Symmetry** | Any board, and the same board with every 1 and 2 swapped | Scores are negatives of each other |
| Dead window | A window holding both players' pieces | Contributes 0 |
| Does not change the state | Serialize, evaluate, serialize again | The two strings are equal |
| Stays in range | Many states reached by random play | Every score is between `-MAX_HEURISTIC` and `+MAX_HEURISTIC` |
| F9.3 | A state where the AI has a winning move; one where it must block | The AI wins; the AI blocks |

A JUnit sketch for Connect Four:

```java
@Test
void threatFavorsPlayer1WithThreeInARow() {
    ConnectFourState state = game.initialState();
    // Moves are column indexes 0-6, alternating Player 1, Player 2, ...
    // Player 1 ends with columns 0, 1, 2 on the bottom row; Player 2 stacks on column 6.
    state = play(state, 0, 6, 1, 6, 2);   // helper that applies moves in order
    assertFalse(game.isTerminal(state));
    assertTrue(ConnectFourHeuristics.threat(state) > 0);
}

@Test
void threatIsSymmetric() {
    ConnectFourState state = play(game.initialState(), 3, 2, 3, 4, 2);
    ConnectFourState swapped = swapPlayers(state);  // a test helper you write
    assertEquals(-ConnectFourHeuristics.threat(state),
                  ConnectFourHeuristics.threat(swapped));
}
```

The symmetry test is powerful because you do not have to work out the score by hand. It catches sign mistakes (for example, a Player 2 window that adds instead of subtracts) on any board.

---

## 11. The tournament (F9.8–F9.9)

### Why a tournament?

You will have two heuristics. Which is better? You cannot tell by reading the code; you have to **measure**. The tournament plays your AI against itself, one side using each heuristic, many times, and counts the results. This is an **experiment**, and your A2 analysis reports what it found.

### How it works

```mermaid
flowchart TD
    seed(["random = new Random(seed)<br/>created ONCE"]) --> loop["Game g = 1 .. numGames"]
    loop --> first{"g odd?"}
    first -- yes --> fa["Heuristic A moves first"]
    first -- no --> fb["Heuristic B moves first"]
    fa --> open["Play 2 random opening moves<br/>(one per player) using random"]
    fb --> open
    open --> play["Play the rest with alpha-beta:<br/>same depth, each side uses its own heuristic"]
    play --> rec["Record one row:<br/>g, first player's heuristic, winner or draw, moves"]
    rec --> more{"More games?"}
    more -- yes --> loop
    more -- no --> out(["Write tournament_results.csv<br/>Print wins / losses / draws, seed, depth"])
```

The same steps as pseudocode:

```
tournament(heuristicA, heuristicB, numGames, game, seed):
    random = new Random(seed)              // one generator for the whole tournament
    for g = 1 .. numGames:
        first = (g is odd) ? A : B         // alternate who moves first
        state = starting state
        play the first 2 moves at random   // one per player, from `random`
        play the rest with alpha-beta, same depth for both sides,
              each side using its own heuristic
        record: g, first player's heuristic, winner (or "draw"), number of moves
    write tournament_results.csv; print wins / losses / draws, seed, depth
```

### Why each rule is there

| Rule | Reason |
|---|---|
| **Same depth for both sides** | Only the heuristic should differ. If one side searched deeper, you would be measuring depth, not heuristics. |
| **Alternate the first move** | In many games, moving first is an advantage (Connect Four's first player can always win with perfect play). Alternating cancels it out. |
| **Random first two moves** | The search has no randomness. Without a random opening, every game with the same first player would be the *same game*, and 20 games would really be 2. |
| **Random generator built from a seed** | The same seed gives the same "random" openings, so running the tournament twice gives the same `tournament_results.csv` (NF6). Create the generator **once**, before the first game, and keep using it. Creating a new one with the same seed for each game would give every game the same opening. |

### The results file (F9.9)

```
game_number,first_player_heuristic,winner_heuristic,num_moves
1,threat,positional,23
2,positional,positional,19
3,threat,draw,42
...
```

Then print a summary, for example:

```
Tournament: 20 games, depth 6, seed 42
threat:      7 wins, 11 losses, 2 draws
positional: 11 wins,  7 losses, 2 draws
```

### Reading the results for A2

The PRD says **the heuristics do not have to differ**. Your job in A2 is to explain the results either way:

- **Tic-Tac-Toe:** expect many or all draws. With good play the game is always a draw, and even simple heuristics play it well at depth 6. That is a correct result, and explaining *why* is good analysis.
- **One heuristic wins clearly:** which feature made the difference? Look at a few games in the CSV with few moves: those are the quick wins.
- **Close results:** with 20 games, a 11–9 split could easily be luck. Try more games or a different seed before drawing a conclusion.
- **Results change with depth:** a deeper search can make up for a weaker heuristic. Running the tournament at two depths is a good experiment.

---

## 12. Common mistakes

| Mistake | Symptom | Fix |
|---|---|---|
| Scoring from the current player's point of view | The AI plays well as Player 1 and badly as Player 2 (or the reverse) | Always score for Player 1: positive favors Player 1, regardless of whose turn it is |
| Heuristic values bigger than a win | The AI skips an immediate win for a "nice" position; F9.3 fails | Keep every heuristic value below `WIN_SCORE`; check the largest possible value |
| Checking `depth == 0` before `is_terminal()` | Wins at the depth limit are scored as estimates | Terminal check first, always |
| Heuristic changes the state | Strange illegal-move errors or wrong boards later in the search | Only read the board; test with serialize-before-and-after |
| Forgetting to pass `evaluate` in the recursive call | Only the top level uses the heuristic; or a compile error | Every recursive call passes the same `evaluate` |
| Off-by-one in window bounds | Too many or too few windows; an `ArrayIndexOutOfBoundsException` | Count windows on an empty board: 69 for Connect Four, 8 for Tic-Tac-Toe |
| Counting a window with both players as live | Scores do not match your hand calculation | A window with any piece from both players scores 0 |
| A very slow heuristic | NF1 fails: moves take more than 5 seconds at depth 6 | Keep it to simple loops over the board; do not search inside it |
| New `Random(seed)` for each tournament game | Every game has the same opening | Create the generator once, before the loop |

---

## 13. Practice problems

Try each one before opening the answer.

**1.** In Tic-Tac-Toe, using the threat heuristic (±50 for two marks + empty, ±10 for one mark + two empty), score this board. X is Player 1.

```
 X | . | O
---+---+---
 . | X | .
---+---+---
 . | . | .
```

<details>
<summary>Answer</summary>

| Line | Contents | Score |
|---|---|---|
| Top row | X . O | dead: 0 |
| Middle row | . X . | +10 |
| Bottom row | . . . | 0 |
| Left column | X . . | +10 |
| Middle column | . X . | +10 |
| Right column | O . . | −10 |
| Diagonal ↘ | X X . | +50 |
| Diagonal ↙ | O X . | dead: 0 |

Total: **+70**. X threatens to win on the diagonal.
</details>

**2.** Using the Tic-Tac-Toe weight table (corners 3, edges 2, center 4), what is the positional heuristic's total for the board in problem 1?

<details>
<summary>Answer</summary>

Position: X on a corner (3) and the center (4); O on a corner (3): 3 + 4 − 3 = 4. Add the threat score from problem 1: 4 + 70 = **+74**.
</details>

**3.** A student's Connect Four heuristic returns `+1,500,000` for a position with three separate 3 + empty windows. Their terminal score is `result × 1,000,000`. What will go wrong?

<details>
<summary>Answer</summary>

The heuristic value is bigger than a win. The AI will prefer reaching that position over actually winning, so it may skip an immediate win, which breaks F9.3. The heuristic must stay below the win score (and in fact, with ±50 per window, the threat heuristic cannot go past 69 × 50 = 3,450, so a value like this means a bug).
</details>

**4.** Why does the cell in row 3, column 4 of the Connect Four weight table have the value 13?

<details>
<summary>Answer</summary>

13 different 4-cell windows include that cell: 4 horizontal, 3 vertical, 3 diagonal ↘, and 3 diagonal ↙. A piece there takes part in more possible wins than a piece anywhere else.
</details>

**5.** You run the tournament twice with seed 42 and get two different `tournament_results.csv` files. Name two possible causes.

<details>
<summary>Answer</summary>

Any source of randomness not built from the seed. For example: creating `new Random()` without the seed; using `Math.random()`; iterating over a `HashSet` or `HashMap` whose order can change from run to run when choosing moves; or a time limit that cuts the search off at a different point each run.
</details>

**6.** Your threat heuristic and your positional heuristic draw all 20 tournament games of Tic-Tac-Toe. Is something wrong?

<details>
<summary>Answer</summary>

Not necessarily. Tic-Tac-Toe is a draw with good play, and both heuristics plus a depth-6 search play it well. The PRD says the heuristics do not have to differ. In A2, explain why draws are the expected result, and consider an experiment that could separate them (for example, a lower depth, where the heuristic matters more).
</details>

**7.** Othello: a student uses "number of my discs − number of the opponent's discs" as their only heuristic. Their AI plays poorly in the middle of the game. Suggest a reason and a better feature.

<details>
<summary>Answer</summary>

Disc count changes a lot from move to move, and having many discs in the middle of the game often leaves the player with few moves and gives away corners. Better features are mobility (legal moves for Player 1 − legal moves for Player 2) and corner control, with disc count only near the end of the game.
</details>

---

## 14. Week 9 checklist

| ID | Task | Done |
|---|---|---|
| F9.1 | `minimax_ab()` takes an `evaluate(state)` parameter; returns `int`, Player 1's point of view, does not change the state | [ ] |
| F9.2 | At `depth == 0` on an unfinished state, return `evaluate(state)` instead of 0 | [ ] |
| F9.3 | With each heuristic, the AI plays legally, takes immediate wins, and blocks immediate losses | [ ] |
| F9.4 | `heuristic_threat(state)` scores offensive and defensive patterns | [ ] |
| F9.5 | Scores assigned to immediate threats, two-step setups, and opponent threats | [ ] |
| F9.6 | `heuristic_positional(state)` uses a weight table | [ ] |
| F9.7 | `heuristic_positional` adds the threat score | [ ] |
| F9.8 | `tournament(heuristic_a, heuristic_b, num_games, game, seed)`: same depth, alternating first move, 2 random opening moves from the seeded generator | [ ] |
| F9.9 | `tournament_results.csv` written with the required header; wins/losses/draws, seed, and depth printed | [ ] |
| Tests | Each heuristic: positive for a Player 1–favoring state, negative for a Player 2–favoring state; tournament gives the same file twice with the same seed | [ ] |
| Scale | Terminal scores outrank every heuristic score | [ ] |
| Git | At least one meaningful commit this week (NF7) | [ ] |

**Deliverable D6 (end of Week 9):** F9.1–F9.9 complete, tournament results saved.
