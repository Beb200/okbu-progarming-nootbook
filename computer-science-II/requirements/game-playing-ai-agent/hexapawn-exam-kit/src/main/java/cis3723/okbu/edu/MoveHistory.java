package cis3723.okbu.edu;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * F6.3: a trie of the move sequences from many games. Each edge is one move,
 * so games that open the same way share the same path from the root.
 *
 * @param <M> move type
 */
public class MoveHistory<M> {
    private static class Node<M> {
        private final Map<M, Node<M>> children = new LinkedHashMap<>();
        private int gamesThrough;
        private int gamesEndingHere;
    }

    private final Node<M> root = new Node<>();

    /** Records one game's moves, in the order they were played. */
    public void addGame(List<M> moves) {
        if (moves == null) {
            throw new IllegalArgumentException("Moves are required");
        }
        Node<M> current = root;
        current.gamesThrough++;
        for (M move : moves) {
            current = current.children.computeIfAbsent(move, key -> new Node<>());
            current.gamesThrough++;
        }
        current.gamesEndingHere++;
    }

    /** Returns how many games have been recorded. */
    public int size() {
        return root.gamesThrough;
    }

    /** Returns true if a game with exactly these moves was recorded. */
    public boolean containsGame(List<M> moves) {
        Node<M> node = find(moves);
        return node != null && node.gamesEndingHere > 0;
    }

    /** Returns how many recorded games began with these moves. */
    public int countGamesStartingWith(List<M> prefix) {
        Node<M> node = find(prefix);
        return node == null ? 0 : node.gamesThrough;
    }

    /** Returns the moves that have been played right after this prefix, in first-seen order. */
    public List<M> nextMoves(List<M> prefix) {
        Node<M> node = find(prefix);
        return node == null ? List.of() : new ArrayList<>(node.children.keySet());
    }

    /** Returns every recorded sequence (once per distinct sequence), depth first. */
    public List<List<M>> getGames() {
        List<List<M>> games = new ArrayList<>();
        collect(root, new ArrayList<>(), games);
        return games;
    }

    private Node<M> find(List<M> moves) {
        Node<M> current = root;
        for (M move : moves) {
            current = current.children.get(move);
            if (current == null) {
                return null;
            }
        }
        return current;
    }

    private void collect(Node<M> node, List<M> path, List<List<M>> games) {
        if (node.gamesEndingHere > 0) {
            games.add(List.copyOf(path));
        }
        for (Map.Entry<M, Node<M>> entry : node.children.entrySet()) {
            path.add(entry.getKey());
            collect(entry.getValue(), path, games);
            path.remove(path.size() - 1);
        }
    }
}
