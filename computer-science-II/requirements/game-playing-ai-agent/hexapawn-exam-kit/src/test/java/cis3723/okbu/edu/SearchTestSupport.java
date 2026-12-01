package cis3723.okbu.edu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Test helper: checks an AI over every game against every possible opponent. */
final class SearchTestSupport {
    private SearchTestSupport() {
    }

    /**
     * Over every game against every opponent: the AI wins when it can win now,
     * and otherwise blocks when some move would stop the opponent winning next.
     */
    static <S, M> void assertTakesWinsAndBlocks(Game<S, M> game, Player aiPlayer, S state, AiPlayer<S, M> ai) {
        if (game.isTerminal(state)) {
            return;
        }
        if (game.getCurrentPlayer(state) != aiPlayer) {
            for (M move : game.getLegalMoves(state)) {
                assertTakesWinsAndBlocks(game, aiPlayer, game.applyMove(state, move), ai);
            }
            return;
        }
        S next = game.applyMove(state, ai.chooseMove(state));
        String where = ai.getName() + " at " + game.serializeState(state);
        if (winningMoveExists(game, state)) {
            assertEquals(aiPlayer.getResult(), game.getResult(next), "Missed a win: " + where);
        } else if (game.getLegalMoves(state).stream()
                .anyMatch(move -> !winningMoveExists(game, game.applyMove(state, move)))) {
            assertTrue(!winningMoveExists(game, next), "Missed a block: " + where);
        }
        assertTakesWinsAndBlocks(game, aiPlayer, next, ai);
    }

    /** True if the player to move can win with one move. */
    static <S, M> boolean winningMoveExists(Game<S, M> game, S state) {
        if (game.isTerminal(state)) {
            return false;
        }
        Player mover = game.getCurrentPlayer(state);
        return game.getLegalMoves(state).stream()
                .anyMatch(move -> {
                    S after = game.applyMove(state, move);
                    return game.isTerminal(after) && game.getResult(after) == mover.getResult();
                });
    }

    /** Tries every possible opponent reply at every turn, so all games are covered. */
    static <S, M> void assertNeverLoses(Game<S, M> game, Player aiPlayer, S state, AiPlayer<S, M> ai) {
        if (game.isTerminal(state)) {
            assertNotEquals(aiPlayer.other().getResult(), game.getResult(state),
                    "AI lost: " + game.serializeState(state));
            return;
        }
        if (game.getCurrentPlayer(state) == aiPlayer) {
            assertNeverLoses(game, aiPlayer, game.applyMove(state, ai.chooseMove(state)), ai);
        } else {
            for (M move : game.getLegalMoves(state)) {
                assertNeverLoses(game, aiPlayer, game.applyMove(state, move), ai);
            }
        }
    }
}
