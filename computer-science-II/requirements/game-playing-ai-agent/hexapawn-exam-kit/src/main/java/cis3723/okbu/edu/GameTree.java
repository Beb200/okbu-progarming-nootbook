package cis3723.okbu.edu;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

/**
 * Builds and walks game trees using only the {@link Game} interface.
 *
 * @param <S> game-state type
 * @param <M> move type
 */
public class GameTree<S, M> {
    private final Game<S, M> game;

    public GameTree(Game<S, M> game) {
        if (game == null) {
            throw new IllegalArgumentException("Game is required");
        }
        this.game = game;
    }

    /**
     * F2.1: adds one child per legal move to the node and returns the children.
     * Children are in the same order as {@link Game#getLegalMoves}. Terminal
     * states have no children, and a node that is already expanded is not
     * expanded again.
     */
    public List<TreeNode<S>> generateChildren(TreeNode<S> node) {
        if (!node.getChildren().isEmpty() || game.isTerminal(node.getValue())) {
            return node.getChildren();
        }
        for (M move : game.getLegalMoves(node.getValue())) {
            node.addChild(new TreeNode<>(game.applyMove(node.getValue(), move), node));
        }
        return node.getChildren();
    }

    /**
     * F2.2: counts the node and every descendant down to the given depth.
     * Depth 0 counts just the node itself.
     */
    public long countNodes(TreeNode<S> node, int depth) {
        if (depth < 0) {
            throw new IllegalArgumentException("Depth cannot be negative");
        }
        long count = 1;
        if (depth == 0) {
            return count;
        }
        for (TreeNode<S> child : generateChildren(node)) {
            count += countNodes(child, depth - 1);
        }
        return count;
    }

    /**
     * F2.3: breadth-first search that collects every state exactly {@code depth}
     * moves below the root, in left-to-right order.
     */
    public List<S> statesAtDepth(TreeNode<S> root, int depth) {
        if (depth < 0) {
            throw new IllegalArgumentException("Depth cannot be negative");
        }
        Queue<TreeNode<S>> level = new ArrayDeque<>();
        level.add(root);
        for (int current = 0; current < depth; current++) {
            int levelSize = level.size();
            for (int i = 0; i < levelSize; i++) {
                level.addAll(generateChildren(level.remove()));
            }
        }

        List<S> states = new ArrayList<>();
        for (TreeNode<S> node : level) {
            states.add(node.getValue());
        }
        return states;
    }

    /** F2.3: prints every state at the given depth. */
    public void printStatesAtDepth(TreeNode<S> root, int depth) {
        List<S> states = statesAtDepth(root, depth);
        for (int i = 0; i < states.size(); i++) {
            System.out.println("State " + (i + 1) + " of " + states.size() + ":");
            game.display(states.get(i));
            System.out.println();
        }
    }

    /**
     * F2.4: depth-first search for the first terminal state, trying moves in
     * the order {@link Game#getLegalMoves} returns them. Follow the parent links
     * of the returned node to see the moves that led there.
     *
     * @return the terminal node, or null if none is reachable
     */
    public TreeNode<S> findFirstTerminal(TreeNode<S> node) {
        if (game.isTerminal(node.getValue())) {
            return node;
        }
        for (TreeNode<S> child : generateChildren(node)) {
            TreeNode<S> terminal = findFirstTerminal(child);
            if (terminal != null) {
                return terminal;
            }
        }
        return null;
    }

    /** F2.4: prints the first terminal state reachable from the node. */
    public void printFirstTerminal(TreeNode<S> node) {
        TreeNode<S> terminal = findFirstTerminal(node);
        if (terminal == null) {
            System.out.println("No terminal state is reachable.");
            return;
        }
        System.out.println("First terminal state found by DFS (" + depthOf(terminal)
                + " moves, result " + game.getResult(terminal.getValue()) + "):");
        game.display(terminal.getValue());
    }

    private int depthOf(TreeNode<S> node) {
        int depth = 0;
        for (TreeNode<S> current = node.getParent(); current != null; current = current.getParent()) {
            depth++;
        }
        return depth;
    }
}
