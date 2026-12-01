package cis3723.okbu.edu;

import java.util.function.ToIntFunction;

/**
 * F9.1: a named {@code evaluate(state)} function. It estimates how good an
 * unfinished state is without searching further. Scores are from Player 1's
 * (X's) point of view: positive favors X, negative favors O, and 0 means even.
 * Scores must stay within {@link SearchScores#MAX_HEURISTIC} of 0, and the
 * function must not change the state.
 *
 * <p>Heuristics are game-specific, so they live with the game code (for
 * example {@link HexapawnHeuristics}). The search only receives one and calls
 * it, which keeps the search free of game-specific code (NF4).
 *
 * @param name   short name used in menus, command-line options, and results files
 * @param scorer the scoring function
 * @param <S>    game-state type
 */
public record Heuristic<S>(String name, ToIntFunction<S> scorer) {
    public Heuristic {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Heuristic name is required");
        }
        if (scorer == null) {
            throw new IllegalArgumentException("Scoring function is required");
        }
    }

    /** Returns this heuristic's score for an unfinished state. */
    public int evaluate(S state) {
        return scorer.applyAsInt(state);
    }

    /** The Week 7-8 behavior: every unfinished state at the depth limit scores 0. */
    public static <S> Heuristic<S> zero() {
        return new Heuristic<>("zero", state -> 0);
    }
}
