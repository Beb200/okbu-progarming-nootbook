package cis3723.okbu.edu;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Everything {@link App} needs to know about one game. The {@link Game}
 * interface has no way to make a starting state, so the setup carries one.
 *
 * <p>The "zero" heuristic ({@link Heuristic#zero()}) is always available. If
 * the list does not include it, it is added at the end. The first heuristic in
 * the list is the default.
 *
 * @param name         the game's name, printed by the app
 * @param game         the game
 * @param initialState makes a new starting state
 * @param maxDepth     the largest search depth the app accepts
 * @param heuristics   the game's heuristics, default first
 * @param <S>          game-state type
 * @param <M>          move type
 */
public record GameSetup<S, M>(String name, Game<S, M> game, Supplier<S> initialState, int maxDepth,
        List<Heuristic<S>> heuristics) {
    public GameSetup {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Game name is required");
        }
        if (game == null || initialState == null) {
            throw new IllegalArgumentException("Game and starting-state supplier are required");
        }
        if (maxDepth < 1) {
            throw new IllegalArgumentException("Maximum depth must be at least 1");
        }
        if (heuristics == null) {
            throw new IllegalArgumentException("Heuristic list is required (it may be empty)");
        }
        List<Heuristic<S>> all = new ArrayList<>(heuristics);
        Set<String> names = new HashSet<>();
        for (Heuristic<S> heuristic : all) {
            if (heuristic == null) {
                throw new IllegalArgumentException("Heuristic list contains null");
            }
            if (!names.add(heuristic.name())) {
                throw new IllegalArgumentException("Two heuristics are named '" + heuristic.name() + "'");
            }
        }
        Heuristic<S> zero = Heuristic.zero();
        if (!names.contains(zero.name())) {
            all.add(zero);
        }
        heuristics = List.copyOf(all);
    }

    /** A new starting state. */
    public S newInitialState() {
        return initialState.get();
    }

    /** The heuristics' names, default first. */
    public List<String> heuristicNames() {
        return heuristics.stream().map(Heuristic::name).toList();
    }

    /** The name of the default heuristic (the first one). */
    public String defaultHeuristic() {
        return heuristics.get(0).name();
    }

    /**
     * Returns the heuristic with the given name.
     *
     * @throws IllegalArgumentException if there is none
     */
    public Heuristic<S> heuristic(String heuristicName) {
        for (Heuristic<S> heuristic : heuristics) {
            if (heuristic.name().equals(heuristicName)) {
                return heuristic;
            }
        }
        throw new IllegalArgumentException("Unknown heuristic '" + heuristicName + "'. Choose one of "
                + heuristicNames());
    }
}
