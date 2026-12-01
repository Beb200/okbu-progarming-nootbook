package cis3723.okbu.edu;

import java.util.List;
import java.util.Random;

/**
 * F5.1: picks a uniformly random legal move. Give it a seed to make a run
 * repeatable.
 *
 * @param <S> game-state type
 * @param <M> move type
 */
public class RandomAi<S, M> implements AiPlayer<S, M> {
    private final Game<S, M> game;
    private final Random random;

    public RandomAi(Game<S, M> game, long seed) {
        if (game == null) {
            throw new IllegalArgumentException("Game is required");
        }
        this.game = game;
        this.random = new Random(seed);
    }

    @Override
    public M chooseMove(S state) {
        List<M> moves = game.getLegalMoves(state);
        if (moves.isEmpty()) {
            throw new IllegalStateException("No legal moves to choose from");
        }
        return moves.get(random.nextInt(moves.size()));
    }

    @Override
    public String getName() {
        return "Random AI";
    }
}
