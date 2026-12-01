package cis3723.okbu.edu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import cis3723.okbu.edu.LineGame.LineState;

class RandomAiTest {
    private final LineGame game = new LineGame();

    @Test
    void alwaysChoosesLegalMovesUntilGameEnds() {
        RandomAi<LineState, Integer> ai = new RandomAi<>(game, 42);
        for (int trial = 0; trial < 100; trial++) {
            LineState state = game.start();
            while (!game.isTerminal(state)) {
                Integer move = ai.chooseMove(state);
                assertTrue(game.getLegalMoves(state).contains(move));
                state = game.applyMove(state, move);
            }
        }
    }

    @Test
    void sameSeedGivesSameMoves() {
        assertEquals(playOut(7), playOut(7));
    }

    @Test
    void refusesTerminalState() {
        RandomAi<LineState, Integer> ai = new RandomAi<>(game, 1);

        assertThrows(IllegalStateException.class, () -> ai.chooseMove(game.deserializeState("XXXOO--:O")));
    }

    private List<Integer> playOut(long seed) {
        RandomAi<LineState, Integer> ai = new RandomAi<>(game, seed);
        List<Integer> moves = new ArrayList<>();
        LineState state = game.start();
        while (!game.isTerminal(state)) {
            Integer move = ai.chooseMove(state);
            moves.add(move);
            state = game.applyMove(state, move);
        }
        return moves;
    }
}
