package cis3723.okbu.edu;

import java.util.List;

/**
 * F8.1-F8.3, F9.1-F9.2: Minimax with alpha-beta pruning, using only the
 * {@link Game} interface. It returns the same scores as {@link MinimaxAi} at
 * the same depth with the same heuristic, while visiting fewer states.
 *
 * <ul>
 * <li><b>Who maximizes:</b> each position's player to move decides, so a move
 * that gives the same player another turn is searched correctly.</li>
 * <li><b>Alpha</b> is the best score the maximizing player (X) is already sure
 * of; <b>beta</b> is the best score the minimizing player (O) is already sure
 * of. A node stops searching its remaining children as soon as
 * {@code alpha >= beta}, because the player above it would never let the game
 * reach it.</li>
 * <li><b>Move ordering (F8.3):</b> when ordering is on, children are searched in
 * {@link Game#rankMoves} order, so good moves are tried first and more of the
 * tree is pruned. When it is off, they are searched in
 * {@link Game#getLegalMoves} order.</li>
 * <li><b>Depth limit (F9.2):</b> an unfinished state at depth 0 scores the
 * heuristic's value. A finished state is always scored as finished, even at
 * depth 0.</li>
 * </ul>
 *
 * <p>The PRD's {@code game} and {@code evaluate} parameters are constructor
 * fields here, so the search methods take only the state and search settings.
 *
 * @param <S> game-state type
 * @param <M> move type
 */
public class AlphaBetaAi<S, M> implements AiPlayer<S, M> {
    public static final int DEFAULT_DEPTH = MinimaxAi.DEFAULT_DEPTH;

    private final Game<S, M> game;
    private final int depth;
    private final Heuristic<S> heuristic;
    private final boolean ordered;
    private long nodesExplored;

    public AlphaBetaAi(Game<S, M> game) {
        this(game, DEFAULT_DEPTH);
    }

    public AlphaBetaAi(Game<S, M> game, int depth) {
        this(game, depth, Heuristic.zero());
    }

    public AlphaBetaAi(Game<S, M> game, int depth, Heuristic<S> heuristic) {
        this(game, depth, heuristic, true);
    }

    public AlphaBetaAi(Game<S, M> game, int depth, Heuristic<S> heuristic, boolean ordered) {
        if (game == null) {
            throw new IllegalArgumentException("Game is required");
        }
        if (depth < 1) {
            throw new IllegalArgumentException("Depth must be at least 1");
        }
        if (heuristic == null) {
            throw new IllegalArgumentException("Heuristic is required");
        }
        this.game = game;
        this.depth = depth;
        this.heuristic = heuristic;
        this.ordered = ordered;
    }

    public int getDepth() {
        return depth;
    }

    public Heuristic<S> getHeuristic() {
        return heuristic;
    }

    public boolean isOrdered() {
        return ordered;
    }

    /**
     * F8.2: returns a move with the best score. Ties go to the move searched
     * first, which depends on whether ordering is on.
     */
    @Override
    public M chooseMove(S state) {
        if (game.isTerminal(state)) {
            throw new IllegalStateException("No legal moves to choose from");
        }
        List<M> moves = movesToSearch(state);
        if (moves.isEmpty()) {
            throw new IllegalStateException("Unfinished state has no legal moves");
        }
        nodesExplored = 1;
        boolean maximizing = SearchScores.isMaximizing(game.getCurrentPlayer(state));
        int alpha = Integer.MIN_VALUE;
        int beta = Integer.MAX_VALUE;

        M bestMove = null;
        int bestScore = 0;
        for (M move : moves) {
            int score = search(game.applyMove(state, move), depth - 1, alpha, beta);
            // A move that only ties the best so far keeps the earlier move. A
            // pruned move returns a bound no better than the best so far, so it
            // can never replace it.
            if (bestMove == null || (maximizing ? score > bestScore : score < bestScore)) {
                bestMove = move;
                bestScore = score;
            }
            if (maximizing) {
                alpha = Math.max(alpha, bestScore);
            } else {
                beta = Math.min(beta, bestScore);
            }
        }
        return bestMove;
    }

    /**
     * F8.1: the alpha-beta value of a state searched {@code depth} more moves.
     * Call it with {@code Integer.MIN_VALUE} and {@code Integer.MAX_VALUE} for
     * the exact value. Resets the node count, so
     * {@link #getLastNodesExplored} reports this call.
     *
     * @param maximizingPlayer must be true when Player 1 is to move in an
     *                         unfinished state (the Week 7 convention)
     * @throws IllegalArgumentException if {@code maximizingPlayer} does not
     *                                  match the player to move
     */
    public int minimaxAb(S state, int depth, int alpha, int beta, boolean maximizingPlayer) {
        if (depth < 0) {
            throw new IllegalArgumentException("Depth cannot be negative");
        }
        SearchScores.checkMaximizingPlayer(game, state, maximizingPlayer);
        nodesExplored = 0;
        return search(state, depth, alpha, beta);
    }

    /**
     * Recursive alpha-beta search. Every call counts as one node. The player to
     * move decides whether this node maximizes.
     */
    private int search(S state, int depth, int alpha, int beta) {
        nodesExplored++;
        if (game.isTerminal(state)) {
            return SearchScores.terminalScore(game.getResult(state), depth);
        }
        if (depth == 0) {
            return SearchScores.depthLimitScore(heuristic, state);
        }

        List<M> moves = movesToSearch(state);
        if (moves.isEmpty()) {
            throw new IllegalStateException("Unfinished state has no legal moves");
        }
        if (SearchScores.isMaximizing(game.getCurrentPlayer(state))) {
            int best = Integer.MIN_VALUE;
            for (M move : moves) {
                best = Math.max(best, search(game.applyMove(state, move), depth - 1, alpha, beta));
                alpha = Math.max(alpha, best);
                if (alpha >= beta) {
                    break;
                }
            }
            return best;
        }
        int best = Integer.MAX_VALUE;
        for (M move : moves) {
            best = Math.min(best, search(game.applyMove(state, move), depth - 1, alpha, beta));
            beta = Math.min(beta, best);
            if (alpha >= beta) {
                break;
            }
        }
        return best;
    }

    private List<M> movesToSearch(S state) {
        return ordered ? game.rankMoves(state) : game.getLegalMoves(state);
    }

    /** Nodes visited by the last search, counting the starting state. */
    @Override
    public long getLastNodesExplored() {
        return nodesExplored;
    }

    @Override
    public String getName() {
        return "Alpha-beta AI (depth " + depth + ", " + heuristic.name()
                + (ordered ? "" : ", unordered") + ")";
    }
}
