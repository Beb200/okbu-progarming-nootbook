# CIS 3723 Final Exam: Today's Rule Change

You have **75 minutes**. The clock starts once everyone's fresh copy of the kit builds with `mvn package`.

Today's game is Hexapawn from your starter kit, with **two rule changes**. Everything in the kit's README still applies unless this page changes it. In particular, the README's "There are no draws" and "There are no two-square first moves" **no longer apply today**. En passant and promotion are still not part of the game.

## Step 1: Set the variant (do this first)

In `HexapawnState.java`, change:

```java
public static final String VARIANT = "BASE";
```

to:

```java
public static final String VARIANT = "BC";
```

Don't change `ROWS` or `COLUMNS`. The board is still 4 × 4.

## Step 2: The rule changes

### Change 1: a blocked player draws

If the player to move **still has at least one pawn but has no legal move**, the game ends in a **draw** instead of a loss.

- `isTerminal` returns `true`.
- `getResult` returns `0`.
- A player with **no pawns** still loses. That isn't a draw.

The order of the checks is now:

1. A pawn is on its far row: that pawn's owner wins.
2. The player to move has no pawns: the other player wins.
3. **The player to move has pawns but no legal move: the game is a draw.**
4. Otherwise the game is not over.

The first check that applies decides the game. You don't need to handle a position where both players already have a pawn on their far row. That can't happen in play, and no test or oral question uses it.

### Change 2: a pawn's first move may be two squares

A pawn that is still on **its own starting row** may move **two squares straight forward**, in addition to its usual moves. This applies to both players:

- X pawns on row 1 may move to row 3 (for example `b1-b3`).
- O pawns on row 4 may move to row 2 (for example `c4-c2`).

The two-square move is legal only if **both** squares in front of the pawn are empty:

- It never captures.
- It can't jump over a pawn, either yours or your opponent's.
- A pawn that has left its starting row can't use it.

All the other rules are unchanged: one square straight forward onto an empty square, and one square diagonally forward to capture.

## Examples

Positions are written as in the kit: row 1 first, `a` to `d` within each row, then a colon and the player to move.

| Position | Who moves | What's true under today's rules |
|---|---|---|
| `XXXX........OOOO:X` (the start) | X | **8 legal moves:** `a1-a2`, `a1-a3`, `b1-b2`, `b1-b3`, `c1-c2`, `c1-c3`, `d1-d2`, `d1-d3` |
| `.X...........O..:X` | X | `b1-b2` and `b1-b3` are both legal |
| `.X.......O......:X` | X | `b1-b2` is legal, but `b1-b3` isn't, because b3 is occupied (no capturing straight ahead) |
| `.X...O..........:X` | X | Neither `b1-b2` nor `b1-b3` is legal (no jumping). X has no legal move but still has a pawn, so the game is a **draw** |
| `.....X.....O....:X` | X | Only `b2-b3`. The pawn on b2 has left its starting row, so `b2-b4` isn't legal |
| `....X...O.......:X` | X | X's pawn on a2 is blocked by O's pawn on a3 and has nothing to capture: **draw**, `getResult` = 0 |
| `........O.......:X` | X | X has no pawns: **O wins**, `getResult` = −1 |

## Step 3: Update the tests

Some tests in `HexapawnGameTest` were written for the old rules. When one fails because the rules changed, change only the expected moves or results that today's rules affect. Keep every test and every assertion, and don't disable or skip any test. Updating them is part of the exam.

The hidden tests used for grading check today's rules, including the examples above.

## Suggested timeline

| Minutes | What to do |
|---|---|
| 0–3 | Set `VARIANT = "BC"` |
| 3–38 | `getLegalMoves`, `applyMove`, `isTerminal`, `getResult`, `getCurrentPlayer`; get the student tests passing under today's rules |
| 38–52 | `rankMoves` and your heuristic |
| 52–65 | Debugging buffer |
| 65–70 | Register the game in `App.gameSetup()`; run `--mode benchmark` |
| 70–75 | Commit and push |

## Hand in

Commit and push:

- your code, with `HexapawnState.VARIANT = "BC"`, and
- `benchmark_results.csv`, from `--mode benchmark`.

If your push fails, tell your instructor right away. Your project will be collected as a zip file instead.

Unfinished code still earns credit for every hidden test it passes, so **commit something that compiles**, and commit often.

## Reminders

- You may use your notes, the internet and AI tools. In the oral exam you'll explain your code and how you handled these two rule changes, so make sure you understand everything you hand in.
- Check `isTerminal` before reading `getResult`. Today a 0 can mean either a draw or an unfinished game.
- `getLegalMoves` returns an empty list exactly when `isTerminal` is true, and that includes a draw.
- Heuristic scores must stay from −100,000 to +100,000, from X's point of view.
