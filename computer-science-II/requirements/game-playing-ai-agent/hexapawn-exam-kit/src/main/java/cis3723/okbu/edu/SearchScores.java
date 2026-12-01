package cis3723.okbu.edu;

/**
 * The score scale shared by every search (Week 7 search conventions and the
 * Week 9 scoring rules). All scores are from Player 1's (X's) point of view.
 *
 * <ul>
 * <li>A finished game scores {@code getResult(state) * (WIN_SCORE + depthLeft)}.
 * The extra {@code depthLeft} makes a win found sooner score higher than the
 * same win found later, and a loss found later score better than one found
 * sooner. A draw scores 0.</li>
 * <li>An unfinished state at the depth limit scores the heuristic's value,
 * which must be from {@code -MAX_HEURISTIC} to {@code +MAX_HEURISTIC}. So every
 * win and loss outranks every heuristic score.</li>
 * </ul>
 */
public final class SearchScores {
    /** Score of a win found at the depth limit (more if found sooner). */
    public static final int WIN_SCORE = 1_000_000;

    /** Largest score, in either direction, a heuristic may return. */
    public static final int MAX_HEURISTIC = 100_000;

    private SearchScores() {
    }

    /** Scores a finished game with {@code depthLeft} levels of search unused. */
    public static int terminalScore(int result, int depthLeft) {
        return result * (WIN_SCORE + depthLeft);
    }

    /**
     * Scores an unfinished state at the depth limit.
     *
     * @throws IllegalStateException if the heuristic leaves the allowed range
     */
    public static <S> int depthLimitScore(Heuristic<S> heuristic, S state) {
        int score = heuristic.evaluate(state);
        if (score > MAX_HEURISTIC || score < -MAX_HEURISTIC) {
            throw new IllegalStateException("Heuristic '" + heuristic.name() + "' returned " + score
                    + ", outside the allowed range of -" + MAX_HEURISTIC + " to +" + MAX_HEURISTIC);
        }
        return score;
    }

    /** Player 1 (result +1) maximizes; Player 2 (result -1) minimizes. */
    public static boolean isMaximizing(Player player) {
        return player.getResult() > 0;
    }

    /**
     * Checks a search's {@code maximizingPlayer} argument against the player to
     * move. Finished states are not checked, because no one moves in them.
     *
     * @throws IllegalArgumentException if they disagree
     */
    static <S, M> void checkMaximizingPlayer(Game<S, M> game, S state, boolean maximizingPlayer) {
        if (!game.isTerminal(state)
                && maximizingPlayer != isMaximizing(game.getCurrentPlayer(state))) {
            throw new IllegalArgumentException("maximizingPlayer must be " + !maximizingPlayer
                    + " when " + game.getCurrentPlayer(state) + " is to move");
        }
    }
}
