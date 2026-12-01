package cis3723.okbu.edu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

import cis3723.okbu.edu.LineGame.LineState;

/**
 * Checks the searches against games that stretch the {@link Game} contract:
 * extra turns, move lists whose order changes between calls, and an unfinished
 * state with no legal moves.
 */
class SearchContractTest {

    // ---- Finding 1: a move may give the same player another turn ----

    /**
     * Nim with extra turns. Each turn, take 1 or 2 stones. Taking 1 passes the
     * turn; taking 2 gives the same player another turn. Whoever takes the last
     * stone wins.
     */
    record NimState(int pile, Player toMove, Player winner) {
    }

    static final class ExtraTurnNim implements Game<NimState, Integer> {
        @Override
        public List<Integer> getLegalMoves(NimState state) {
            List<Integer> moves = new ArrayList<>();
            if (state.pile() >= 1) {
                moves.add(1);
            }
            if (state.pile() >= 2) {
                moves.add(2);
            }
            return moves;
        }

        @Override
        public NimState applyMove(NimState state, Integer move) {
            int pile = state.pile() - move;
            Player mover = state.toMove();
            Player next = move == 2 ? mover : mover.other();
            return new NimState(pile, next, pile == 0 ? mover : null);
        }

        @Override
        public boolean isTerminal(NimState state) {
            return state.pile() == 0;
        }

        @Override
        public int getResult(NimState state) {
            return state.winner() == null ? 0 : state.winner().getResult();
        }

        @Override
        public Player getCurrentPlayer(NimState state) {
            return state.toMove();
        }

        @Override
        public void display(NimState state) {
            System.out.println(state);
        }

        @Override
        public Integer parseMove(String text) {
            return Integer.parseInt(text);
        }

        @Override
        public String formatMove(Integer move) {
            return move.toString();
        }

        @Override
        public List<Integer> rankMoves(NimState state) {
            List<Integer> moves = getLegalMoves(state);
            Collections.reverse(moves);
            return moves;
        }

        @Override
        public String serializeState(NimState state) {
            return state.pile() + ":" + state.toMove();
        }

        @Override
        public NimState deserializeState(String text) {
            String[] parts = text.split(":");
            return new NimState(Integer.parseInt(parts[0]), Player.valueOf(parts[1]), null);
        }
    }

    private final ExtraTurnNim nim = new ExtraTurnNim();

    /** Exact game value from X's point of view, worked out independently of the searches. */
    private int solve(NimState state) {
        if (nim.isTerminal(state)) {
            return nim.getResult(state);
        }
        int best = state.toMove() == Player.X ? -1 : 1;
        for (int move : nim.getLegalMoves(state)) {
            int value = solve(nim.applyMove(state, move));
            best = state.toMove() == Player.X ? Math.max(best, value) : Math.min(best, value);
        }
        return best;
    }

    @Test
    void extraTurnsAreSearchedCorrectly() {
        for (int pile = 1; pile <= 12; pile++) {
            for (Player first : Player.values()) {
                NimState start = new NimState(pile, first, null);
                int expected = Integer.signum(solve(start));
                boolean maximizing = SearchScores.isMaximizing(first);
                String where = "pile " + pile + ", " + first + " to move";

                MinimaxAi<NimState, Integer> minimax = new MinimaxAi<>(nim, pile);
                assertEquals(expected, Integer.signum(minimax.minimax(start, pile, maximizing)), where);
                for (boolean ordered : new boolean[] {false, true}) {
                    AlphaBetaAi<NimState, Integer> ab = new AlphaBetaAi<>(nim, pile, Heuristic.zero(), ordered);
                    assertEquals(expected, Integer.signum(ab.minimaxAb(start, pile, Integer.MIN_VALUE,
                            Integer.MAX_VALUE, maximizing)), where);
                }
            }
        }
    }

    @Test
    void extraTurnsLeadToTheWinningMove() {
        // Pile 4, X to move. Taking 2 keeps the turn with 2 left, and X takes
        // both and wins. Taking 1 leaves 3 for O, who takes 2, keeps the turn,
        // and takes the last stone.
        NimState start = new NimState(4, Player.X, null);

        assertEquals(1, solve(start));
        assertEquals(2, new MinimaxAi<>(nim, 4).chooseMove(start));
        assertEquals(2, new AlphaBetaAi<>(nim, 4, Heuristic.zero(), false).chooseMove(start));
        assertEquals(2, new AlphaBetaAi<>(nim, 4, Heuristic.zero(), true).chooseMove(start));
    }

    @Test
    void maximizingPlayerMustMatchThePlayerToMove() {
        NimState xToMove = new NimState(5, Player.X, null);

        assertThrows(IllegalArgumentException.class, () -> new MinimaxAi<>(nim, 3).minimax(xToMove, 3, false));
        assertThrows(IllegalArgumentException.class, () -> new AlphaBetaAi<>(nim, 3)
                .minimaxAb(xToMove, 3, Integer.MIN_VALUE, Integer.MAX_VALUE, false));
    }

    // ---- Finding 2: move lists whose order changes between calls ----

    /** The line game, with legal moves in a different order on every call. */
    static final class ShufflingLineGame extends LineGame {
        private int calls;

        @Override
        public List<Integer> getLegalMoves(LineState state) {
            List<Integer> moves = super.getLegalMoves(state);
            calls++;
            Collections.rotate(moves, calls);
            return moves;
        }
    }

    @Test
    void chosenMoveMatchesThePositionItWasScoredOn() {
        // Every unfinished position: the chosen move must lead to a position
        // with the best score, even though each call to getLegalMoves reorders.
        LineGame plain = new LineGame();
        int depth = 4;
        MinimaxAi<LineState, Integer> judge = new MinimaxAi<>(plain, depth, plain.positional());
        MinimaxAi<LineState, Integer> shuffled = new MinimaxAi<>(new ShufflingLineGame(), depth, plain.positional());
        for (LineState state : ReachableStates.unfinished(plain, ReachableStates.all(plain, plain.start()))) {
            int best = judge.minimax(state, depth, SearchScores.isMaximizing(plain.getCurrentPlayer(state)));
            LineState after = plain.applyMove(state, shuffled.chooseMove(state));
            boolean afterMaximizing = SearchScores.isMaximizing(plain.getCurrentPlayer(after));
            assertEquals(best, judge.minimax(after, depth - 1, afterMaximizing), plain.serializeState(state));
        }
    }

    // ---- Finding 3: an unfinished state with no legal moves ----

    /** The line game, wrongly reporting no moves for an unfinished position. */
    static final class NoMovesLineGame extends LineGame {
        @Override
        public List<Integer> getLegalMoves(LineState state) {
            return new ArrayList<>();
        }

        @Override
        public List<Integer> rankMoves(LineState state) {
            return new ArrayList<>();
        }
    }

    @Test
    void unfinishedRootWithNoMovesIsAnError() {
        NoMovesLineGame broken = new NoMovesLineGame();

        assertThrows(IllegalStateException.class, () -> new MinimaxAi<>(broken, 2).chooseMove(broken.start()));
        assertThrows(IllegalStateException.class, () -> new AlphaBetaAi<>(broken, 2).chooseMove(broken.start()));
        assertThrows(IllegalStateException.class,
                () -> new AlphaBetaAi<>(broken, 2, Heuristic.zero(), false).chooseMove(broken.start()));
    }
}
