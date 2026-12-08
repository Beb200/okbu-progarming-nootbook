package cis3723.okbu.edu;

/**
 * Your Hexapawn heuristic: the {@code evaluate(state)} the search calls on an
 * unfinished state at the depth limit.
 *
 * <p>YOU WRITE: {@link #evaluate}. Give it a short {@link #NAME} that says
 * what it measures (for example "material" or "advancement").
 *
 * <p>The rules (see README.md):
 * <ul>
 * <li>Score from X's point of view: positive is good for X, negative is good
 * for O, whoever is to move.</li>
 * <li>Return a value from {@code -SearchScores.MAX_HEURISTIC} to
 * {@code +SearchScores.MAX_HEURISTIC} (-100,000 to +100,000). The search
 * stops with an error if you go outside that range.</li>
 * <li>Do not change the state.</li>
 * </ul>
 */
public final class HexapawnHeuristics {
    /** EXAM: the name shown in menus, command-line options and results files. */
    public static final String NAME = "mine";

    private HexapawnHeuristics() {
    }

    /** EXAM: your heuristic. */
    public static int evaluate(HexapawnState state) {
        //throw new UnsupportedOperationException("Write HexapawnHeuristics.evaluate");
        if (state == null){
            throw new IllegalArgumentException("State is required");
        }

        // Using long while summing so the total does not overflow an int.
        long score = 0;
        
        // Examine each square using the board-size constants.
        for (int row = 0; row < HexapawnState.ROWS; row++){
            for(int column = 0; column < HexapawnState.COLUMNS; column++){
                char piece = state.getPiece(row,column);

                // Reward each X pawn and reward it more as it advances.
                if (piece == HexapawnState.X) {
                    score += 100 + 10L * row;
                } else if (piece == HexapawnState.O){ // Penalize each O pawn and increase the penalty as it advances.
                    score -= 100 + 10L * (HexapawnState.ROWS - 1 - row);
                }
            }
        }

        // Keep the result inside the range the search engine allows.
        long limit = SearchScores.MAX_HEURISTIC;

        // Return the bounded score as the required int.
        return  (int) Math.max(-limit,Math.min(limit, score));
    }

    /** PROVIDED: wraps {@link #evaluate} for the search and the app. */
    public static Heuristic<HexapawnState> heuristic() {
        return new Heuristic<>(NAME, HexapawnHeuristics::evaluate);
    }
}
