package cis3723.okbu.edu;

import java.util.List;

/**
 * Contract used by the search engine and the game controller to interact
 * with a game. Nothing outside the game-specific classes may look inside a
 * state; everything goes through these methods.
 *
 * @param <S> game-state type
 * @param <M> move type
 */
public interface Game<S, M> {
    // ---- F1.1-F1.6: the core contract used by the search ----

    /**
     * Returns every legal move from the state, or an empty list if the game is
     * over. Every unfinished state must have at least one legal move: a player
     * who must pass gets a "pass" move, and a player whose having no move ends
     * the game makes {@link #isTerminal} true.
     */
    List<M> getLegalMoves(S state);

    /** Returns a new state after the move; the given state is not changed. */
    S applyMove(S state, M move);

    /** Returns true when the game is won or drawn. */
    boolean isTerminal(S state);

    /** Returns +1 if player 1 has won, -1 if player 2 has won, and 0 otherwise. */
    int getResult(S state);

    /**
     * Returns the player who moves next. Players need not alternate: a move
     * may give the same player another turn, and the searches handle that.
     */
    Player getCurrentPlayer(S state);

    /** Prints a human-readable board with position labels. */
    void display(S state);

    // ---- F4.2: translating between moves and what a person types ----

    /**
     * Converts user input to a move.
     *
     * @throws IllegalArgumentException if the text does not name a move
     */
    M parseMove(String text);

    /** Converts a move to the label a person would type for it. */
    String formatMove(M move);

    // ---- F5.5: game-specific move priority ----

    /** Returns the legal moves, most promising first. */
    List<M> rankMoves(S state);

    // ---- F6.1-F6.2: serialization ----

    /** Returns a compact string that uniquely identifies the state. */
    String serializeState(S state);

    /**
     * Rebuilds a state from {@link #serializeState}.
     *
     * @throws IllegalArgumentException if the text is not a valid state
     */
    S deserializeState(String text);
}
