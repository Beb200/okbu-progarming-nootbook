package cis3723.okbu.edu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import cis3723.okbu.edu.LineGame.LineState;

class AlphaBetaAiTest {
    private final LineGame game = new LineGame();
    private final Heuristic<LineState> positional = game.positional();
    private final Heuristic<LineState> threat = game.threat();
    private final List<LineState> unfinished =
            ReachableStates.unfinished(game, ReachableStates.all(game, game.start()));

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void takesAnImmediateWin(boolean ordered) {
        AlphaBetaAi<LineState, Integer> ai = new AlphaBetaAi<>(game, 4, positional, ordered);

        LineState after = game.applyMove(game.deserializeState("-OO-XX-:X"),
                ai.chooseMove(game.deserializeState("-OO-XX-:X")));
        assertEquals(Player.X.getResult(), game.getResult(after));
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void blocksTheOpponentsWin(boolean ordered) {
        AlphaBetaAi<LineState, Integer> ai = new AlphaBetaAi<>(game, 4, positional, ordered);

        assertEquals(4, ai.chooseMove(game.deserializeState("-OXX---:O")));
    }

    @Test
    void sameScoreAsMinimaxFromEveryUnfinishedPosition() {
        // F8.1 acceptance: same state and depth, same score.
        for (Heuristic<LineState> heuristic : List.of(Heuristic.<LineState>zero(), positional)) {
            for (int depth = 1; depth <= 4; depth++) {
                MinimaxAi<LineState, Integer> minimax = new MinimaxAi<>(game, depth, heuristic);
                AlphaBetaAi<LineState, Integer> plain = new AlphaBetaAi<>(game, depth, heuristic, false);
                AlphaBetaAi<LineState, Integer> ordered = new AlphaBetaAi<>(game, depth, heuristic, true);
                for (LineState state : unfinished) {
                    boolean maximizing = SearchScores.isMaximizing(game.getCurrentPlayer(state));
                    int expected = minimax.minimax(state, depth, maximizing);
                    String where = heuristic.name() + " depth " + depth + " at " + game.serializeState(state);
                    assertEquals(expected, plain.minimaxAb(state, depth, Integer.MIN_VALUE, Integer.MAX_VALUE,
                            maximizing), where);
                    assertEquals(expected, ordered.minimaxAb(state, depth, Integer.MIN_VALUE, Integer.MAX_VALUE,
                            maximizing), where);
                }
            }
        }
    }

    @Test
    void chosenMoveAlwaysHasTheBestScore() {
        // The move may differ from Minimax's when moves tie, but it must be one
        // of the moves with the best score.
        int depth = 3;
        MinimaxAi<LineState, Integer> minimax = new MinimaxAi<>(game, depth, positional);
        AlphaBetaAi<LineState, Integer> ordered = new AlphaBetaAi<>(game, depth, positional, true);
        for (LineState state : unfinished) {
            boolean maximizing = SearchScores.isMaximizing(game.getCurrentPlayer(state));
            int best = minimax.minimax(state, depth, maximizing);
            LineState after = game.applyMove(state, ordered.chooseMove(state));
            assertEquals(best, minimax.minimax(after, depth - 1, !maximizing), game.serializeState(state));
        }
    }

    @Test
    void fullSearchFromTheStartIsADrawAndVisitsFarFewerStates() {
        AlphaBetaAi<LineState, Integer> ai = new AlphaBetaAi<>(game, 7, Heuristic.zero(), true);
        long wholeTree = new GameTree<>(game).countNodes(new TreeNode<>(game.start()), 7);

        assertEquals(0, ai.minimaxAb(game.start(), 7, Integer.MIN_VALUE, Integer.MAX_VALUE, true));
        assertTrue(ai.getLastNodesExplored() < wholeTree / 10, "visited " + ai.getLastNodesExplored());
    }

    @Test
    void neverVisitsMoreStatesThanMinimaxAndFewerFromDepthTwo() {
        for (Heuristic<LineState> heuristic : List.of(Heuristic.<LineState>zero(), positional)) {
            for (int depth = 1; depth <= 7; depth++) {
                MinimaxAi<LineState, Integer> minimax = new MinimaxAi<>(game, depth, heuristic);
                minimax.minimax(game.start(), depth, true);
                for (boolean ordered : new boolean[] {false, true}) {
                    AlphaBetaAi<LineState, Integer> ab = new AlphaBetaAi<>(game, depth, heuristic, ordered);
                    ab.minimaxAb(game.start(), depth, Integer.MIN_VALUE, Integer.MAX_VALUE, true);
                    String where = heuristic.name() + " depth " + depth + (ordered ? " ordered" : "");
                    assertTrue(ab.getLastNodesExplored() <= minimax.getLastNodesExplored(), where);
                    if (depth >= 2) {
                        assertTrue(ab.getLastNodesExplored() < minimax.getLastNodesExplored(), where);
                    }
                }
            }
        }
    }

    @Test
    void depthLimitScoresTheHeuristic() {
        // F9.2: an unfinished state at depth 0 is scored by evaluate(state).
        AlphaBetaAi<LineState, Integer> ai = new AlphaBetaAi<>(game, 1, new Heuristic<>("seventy-seven", s -> 77));

        assertEquals(77, ai.minimaxAb(game.start(), 0, Integer.MIN_VALUE, Integer.MAX_VALUE, true));
        assertEquals(1, ai.getLastNodesExplored());
    }

    @Test
    void finishedGameAtTheDepthLimitIsScoredAsFinished() {
        // Check for a finished game before the depth limit.
        AlphaBetaAi<LineState, Integer> ai = new AlphaBetaAi<>(game, 1, new Heuristic<>("seventy-seven", s -> 77));

        assertEquals(SearchScores.WIN_SCORE, ai.minimaxAb(game.deserializeState("XXXOO--:O"), 0,
                Integer.MIN_VALUE, Integer.MAX_VALUE, false));
        assertEquals(0, ai.minimaxAb(game.deserializeState("XOXOXOX:O"), 0,
                Integer.MIN_VALUE, Integer.MAX_VALUE, false));
    }

    @Test
    void heuristicOutsideTheAllowedRangeIsRejected() {
        AlphaBetaAi<LineState, Integer> ai = new AlphaBetaAi<>(game, 1,
                new Heuristic<>("too-big", s -> SearchScores.MAX_HEURISTIC + 1));

        assertThrows(IllegalStateException.class, () -> ai.chooseMove(game.start()));
    }

    @ParameterizedTest
    @ValueSource(ints = {2, 4})
    void withEitherHeuristicTakesWinsAndBlocksAtTheDepthLimit(int depth) {
        for (Heuristic<LineState> heuristic : List.of(threat, positional)) {
            AlphaBetaAi<LineState, Integer> ai = new AlphaBetaAi<>(game, depth, heuristic);
            for (Player aiPlayer : Player.values()) {
                SearchTestSupport.assertTakesWinsAndBlocks(game, aiPlayer, game.start(), ai);
            }
        }
    }

    @Test
    void neverLosesAtFullDepthAgainstAnyOpponent() {
        AlphaBetaAi<LineState, Integer> ai = new AlphaBetaAi<>(game, 7, positional);
        for (Player aiPlayer : Player.values()) {
            SearchTestSupport.assertNeverLoses(game, aiPlayer, game.start(), ai);
        }
    }

    @Test
    void tiesGoToTheFirstMoveSearched() {
        // At depth 1 with the zero heuristic every first move scores 0. With
        // ordering, the tie goes to rankMoves' first choice, the center (move 3);
        // without it, to the first legal move (move 0).
        assertEquals(3, new AlphaBetaAi<>(game, 1, Heuristic.zero(), true).chooseMove(game.start()));
        assertEquals(0, new AlphaBetaAi<>(game, 1, Heuristic.zero(), false).chooseMove(game.start()));
    }

    @Test
    void rejectsBadSettingsAndFinishedGames() {
        assertThrows(IllegalArgumentException.class, () -> new AlphaBetaAi<>(game, 0));
        assertThrows(IllegalArgumentException.class, () -> new AlphaBetaAi<>(game, 2, null));
        AlphaBetaAi<LineState, Integer> ai = new AlphaBetaAi<>(game);
        assertThrows(IllegalArgumentException.class,
                () -> ai.minimaxAb(game.start(), -1, Integer.MIN_VALUE, Integer.MAX_VALUE, true));
        assertThrows(IllegalStateException.class, () -> ai.chooseMove(game.deserializeState("XXXOO--:O")));
    }

    @Test
    void nameShowsDepthHeuristicAndOrdering() {
        assertEquals("Alpha-beta AI (depth 4, positional)", new AlphaBetaAi<>(game, 4, positional).getName());
        assertEquals("Alpha-beta AI (depth 2, threat, unordered)", new AlphaBetaAi<>(game, 2, threat, false).getName());
    }
}
