package cis3723.okbu.edu;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;

/**
 * Test helper: the positions reachable from a starting state, for any game.
 * You can use it in your own Hexapawn tests, for example to check your
 * heuristic on every position within a few moves of the start.
 */
final class ReachableStates {
    private ReachableStates() {
    }

    /** Every position reachable from {@code start}, finished or not, in breadth-first order. */
    static <S, M> List<S> all(Game<S, M> game, S start) {
        return within(game, start, Integer.MAX_VALUE);
    }

    /** Every position at most {@code maxMoves} moves from {@code start}, in breadth-first order. */
    static <S, M> List<S> within(Game<S, M> game, S start, int maxMoves) {
        Map<S, Integer> distance = new LinkedHashMap<>();
        Queue<S> queue = new ArrayDeque<>();
        distance.put(start, 0);
        queue.add(start);
        while (!queue.isEmpty()) {
            S state = queue.remove();
            int moves = distance.get(state);
            if (moves == maxMoves || game.isTerminal(state)) {
                continue;
            }
            for (M move : game.getLegalMoves(state)) {
                S next = game.applyMove(state, move);
                if (!distance.containsKey(next)) {
                    distance.put(next, moves + 1);
                    queue.add(next);
                }
            }
        }
        return List.copyOf(distance.keySet());
    }

    /** The positions in {@code states} where the game is not over. */
    static <S, M> List<S> unfinished(Game<S, M> game, List<S> states) {
        List<S> result = new ArrayList<>();
        for (S state : states) {
            if (!game.isTerminal(state)) {
                result.add(state);
            }
        }
        return result;
    }
}
