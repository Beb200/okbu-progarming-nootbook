package cis3723.okbu.edu;

import java.util.List;

/**
 * F7.1-F7.4: chooses moves with a full Minimax search to a fixed depth, using
 * only the {@link Game} interface. Player 1 (result +1) maximizes and player 2
 * (result -1) minimizes. Each position's player to move decides which, so
 * games where a move can give the same player another turn are searched
 * correctly too.
 *
 * <p>Scores follow {@link SearchScores}: a finished game scores
 * {@code getResult * (WIN_SCORE + depth left)}, and an unfinished state at the
 * depth limit scores the heuristic's value (0 with {@link Heuristic#zero()}).
 * The game is checked for a finished state before the depth limit.
 *
 * <p>Since Week 8 the game loop uses {@link AlphaBetaAi}. This class stays as
 * the plain-Minimax baseline for the benchmark (F8.4).
 *
 * @param <S> game-state type
 * @param <M> move type
 */
public class MinimaxAi<S, M> implements AiPlayer<S, M> {
    public static final int DEFAULT_DEPTH = 4;

    private final Game<S, M> game;
    private final GameTree<S, M> tree;
    private final int depth;
    private final Heuristic<S> heuristic;
    private long nodesExplored;

    public MinimaxAi(Game<S, M> game) {
        this(game, DEFAULT_DEPTH);
    }

    public MinimaxAi(Game<S, M> game, int depth) {
        this(game, depth, Heuristic.zero());
    }

    public MinimaxAi(Game<S, M> game, int depth, Heuristic<S> heuristic) {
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
        this.tree = new GameTree<>(game);
        this.depth = depth;
        this.heuristic = heuristic;
    }

    public int getDepth() {
        return depth;
    }

    /**
     * Searches every move from the state and returns the best one. Ties go to
     * the move that comes first in {@link Game#getLegalMoves}.
     *
     * <p>Each move is applied here, so a move and the position it leads to
     * always come from the same call. Below the root, the search recurses
     * through {@link GameTree#generateChildren} (F7.2), where only scores are
     * needed.
     */
    @Override
    public M chooseMove(S state) {
        if (game.isTerminal(state)) {
            throw new IllegalStateException("No legal moves to choose from");
        }
        List<M> moves = game.getLegalMoves(state);
        if (moves.isEmpty()) {
            throw new IllegalStateException("Unfinished state has no legal moves");
        }
        nodesExplored = 1;
        boolean maximizing = SearchScores.isMaximizing(game.getCurrentPlayer(state));

        M bestMove = null;
        int bestScore = 0;
        for (M move : moves) {
            int score = minimax(new TreeNode<>(game.applyMove(state, move)), depth - 1);
            if (bestMove == null || (maximizing ? score > bestScore : score < bestScore)) {
                bestMove = move;
                bestScore = score;
            }
        }
        return bestMove;
    }

    /**
     * F7.1: the Minimax value of a state searched {@code depth} more moves.
     * Resets the node count, so {@link #getLastNodesExplored} reports this call.
     *
     * @param maximizingPlayer must be true when Player 1 is to move in an
     *                         unfinished state (the Week 7 convention)
     * @throws IllegalArgumentException if {@code maximizingPlayer} does not
     *                                  match the player to move
     */
    public int minimax(S state, int depth, boolean maximizingPlayer) {
        if (depth < 0) {
            throw new IllegalArgumentException("Depth cannot be negative");
        }
        SearchScores.checkMaximizingPlayer(game, state, maximizingPlayer);
        nodesExplored = 0;
        return minimax(new TreeNode<>(state), depth);
    }

    /**
     * F7.2: recursive Minimax over the game tree. Every call counts as one
     * node. The player to move at each node decides whether it maximizes.
     */
    private int minimax(TreeNode<S> node, int depth) {
        nodesExplored++;
        S state = node.getValue();
        if (game.isTerminal(state)) {
            return SearchScores.terminalScore(game.getResult(state), depth);
        }
        if (depth == 0) {
            return SearchScores.depthLimitScore(heuristic, state);
        }

        List<TreeNode<S>> children = tree.generateChildren(node);
        if (children.isEmpty()) {
            throw new IllegalStateException("Unfinished state has no legal moves");
        }
        boolean maximizingPlayer = SearchScores.isMaximizing(game.getCurrentPlayer(state));
        int best = maximizingPlayer ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        for (TreeNode<S> child : children) {
            int score = minimax(child, depth - 1);
            best = maximizingPlayer ? Math.max(best, score) : Math.min(best, score);
        }
        return best;
    }

    /** F7.5: nodes visited by the last search, counting the starting state. */
    @Override
    public long getLastNodesExplored() {
        return nodesExplored;
    }

    @Override
    public String getName() {
        if (heuristic.name().equals(Heuristic.zero().name())) {
            return "Minimax AI (depth " + depth + ")";
        }
        return "Minimax AI (depth " + depth + ", " + heuristic.name() + ")";
    }
}
