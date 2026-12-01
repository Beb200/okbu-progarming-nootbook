package cis3723.okbu.edu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import cis3723.okbu.edu.LineGame.LineState;

class MinimaxAiTest {
    private final LineGame game = new LineGame();

    @Test
    void takesAnImmediateWin() {
        // X wins at cell 4 (move 3) or cell 7 (move 6). The first legal move, 0, only blocks.
        MinimaxAi<LineState, Integer> ai = new MinimaxAi<>(game);

        assertEquals(3, ai.chooseMove(game.deserializeState("-OO-XX-:X")));
    }

    @Test
    void blocksTheOpponentsWin() {
        // X threatens cell 5 (move 4) only; the first legal move, 0, does not block it.
        MinimaxAi<LineState, Integer> ai = new MinimaxAi<>(game);

        assertEquals(4, ai.chooseMove(game.deserializeState("-OXX---:O")));
    }

    @Test
    void terminalScoreUsesResultAndRemainingDepth() {
        MinimaxAi<LineState, Integer> ai = new MinimaxAi<>(game);
        LineState xWon = game.deserializeState("XXXOO--:O");
        LineState oWon = game.deserializeState("OOOXX-X:X");

        assertEquals(SearchScores.WIN_SCORE + 3, ai.minimax(xWon, 3, false));
        assertEquals(-SearchScores.WIN_SCORE, ai.minimax(oWon, 0, true));
        assertEquals(1, ai.getLastNodesExplored());
    }

    @Test
    void depthLimitOnAnUnfinishedGameScoresZero() {
        MinimaxAi<LineState, Integer> ai = new MinimaxAi<>(game);

        assertEquals(0, ai.minimax(game.start(), 0, true));
        assertEquals(1, ai.getLastNodesExplored());
    }

    @Test
    void fullSearchFromTheStartIsADrawAndVisitsTheWholeTree() {
        MinimaxAi<LineState, Integer> ai = new MinimaxAi<>(game, 7);

        assertEquals(0, ai.minimax(game.start(), 7, true));
        assertEquals(new GameTree<>(game).countNodes(new TreeNode<>(game.start()), 7), ai.getLastNodesExplored());
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3, 4, 5})
    void exploresEveryNodeOfTheTreeToItsDepth(int depth) {
        MinimaxAi<LineState, Integer> ai = new MinimaxAi<>(game, depth);
        LineState start = game.start();

        ai.chooseMove(start);

        long expected = new GameTree<>(game).countNodes(new TreeNode<>(start), depth);
        assertEquals(expected, ai.getLastNodesExplored());
    }

    @Test
    void neverLosesAtFullDepthAgainstAnyOpponent() {
        MinimaxAi<LineState, Integer> ai = new MinimaxAi<>(game, 7);
        for (Player aiPlayer : Player.values()) {
            SearchTestSupport.assertNeverLoses(game, aiPlayer, game.start(), ai);
        }
    }

    @Test
    void atDefaultDepthNeverMissesAWinOrABlock() {
        MinimaxAi<LineState, Integer> ai = new MinimaxAi<>(game);
        for (Player aiPlayer : Player.values()) {
            SearchTestSupport.assertTakesWinsAndBlocks(game, aiPlayer, game.start(), ai);
        }
    }

    @Test
    void twoPerfectPlayersDraw() {
        MinimaxAi<LineState, Integer> ai = new MinimaxAi<>(game, 7);
        LineState state = game.start();
        while (!game.isTerminal(state)) {
            state = game.applyMove(state, ai.chooseMove(state));
        }

        assertEquals(0, game.getResult(state));
    }

    @Test
    void rejectsBadDepthAndFinishedGames() {
        assertThrows(IllegalArgumentException.class, () -> new MinimaxAi<>(game, 0));
        MinimaxAi<LineState, Integer> ai = new MinimaxAi<>(game);
        assertThrows(IllegalStateException.class, () -> ai.chooseMove(game.deserializeState("XXXOO--:O")));
        assertThrows(IllegalArgumentException.class, () -> ai.minimax(game.start(), -1, true));
    }

    @Test
    void nameShowsDepthAndAnyHeuristic() {
        assertEquals("Minimax AI (depth 3)", new MinimaxAi<>(game, 3).getName());
        assertEquals("Minimax AI (depth 2, threat)", new MinimaxAi<>(game, 2, game.threat()).getName());
    }
}
