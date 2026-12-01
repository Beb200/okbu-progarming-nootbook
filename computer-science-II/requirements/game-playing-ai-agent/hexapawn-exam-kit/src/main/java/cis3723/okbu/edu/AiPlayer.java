package cis3723.okbu.edu;

/**
 * A computer player that picks a move for the player whose turn it is.
 *
 * @param <S> game-state type
 * @param <M> move type
 */
public interface AiPlayer<S, M> {
    /** Returns a legal move for the current player in a non-terminal state. */
    M chooseMove(S state);

    /** Returns how many game-tree nodes the last {@link #chooseMove} visited (0 if it does not search). */
    default long getLastNodesExplored() {
        return 0;
    }

    /** Returns a short name shown to the user, such as "Random AI". */
    String getName();
}
