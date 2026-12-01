package cis3723.okbu.edu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class MoveHistoryTest {
    @Test
    void storesAndFindsWholeGames() {
        MoveHistory<Integer> history = new MoveHistory<>();
        history.addGame(List.of(4, 0, 8, 2, 1));

        assertTrue(history.containsGame(List.of(4, 0, 8, 2, 1)));
        assertFalse(history.containsGame(List.of(4, 0, 8)));
        assertFalse(history.containsGame(List.of(4, 0, 8, 2, 1, 7)));
    }

    @Test
    void gamesThatOpenTheSameWayShareAPrefix() {
        MoveHistory<Integer> history = new MoveHistory<>();
        history.addGame(List.of(4, 0, 8));
        history.addGame(List.of(4, 0, 2));
        history.addGame(List.of(0, 4));

        assertEquals(3, history.size());
        assertEquals(2, history.countGamesStartingWith(List.of(4)));
        assertEquals(2, history.countGamesStartingWith(List.of(4, 0)));
        assertEquals(0, history.countGamesStartingWith(List.of(8)));
        assertEquals(List.of(8, 2), history.nextMoves(List.of(4, 0)));
        assertEquals(List.of(), history.nextMoves(List.of(7)));
    }

    @Test
    void listsDistinctGamesDepthFirst() {
        MoveHistory<Integer> history = new MoveHistory<>();
        history.addGame(List.of(4, 0, 8));
        history.addGame(List.of(0, 4));
        history.addGame(List.of(4, 0, 2));
        history.addGame(List.of(4, 0, 8));

        assertEquals(List.of(List.of(4, 0, 8), List.of(4, 0, 2), List.of(0, 4)), history.getGames());
        assertEquals(4, history.size());
    }
}
