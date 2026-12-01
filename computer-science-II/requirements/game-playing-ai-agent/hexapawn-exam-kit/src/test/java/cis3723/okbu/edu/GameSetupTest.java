package cis3723.okbu.edu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;
import java.util.Scanner;

import org.junit.jupiter.api.Test;

import cis3723.okbu.edu.LineGame.LineState;

class GameSetupTest {
    private final LineGame game = new LineGame();

    @Test
    void addsTheZeroHeuristicAfterTheGamesOwn() {
        GameSetup<LineState, Integer> setup = game.setup();

        assertEquals(List.of("threat", "positional", "zero"), setup.heuristicNames());
        assertEquals("threat", setup.defaultHeuristic());
        assertEquals("positional", setup.heuristic("positional").name());
    }

    @Test
    void doesNotAddZeroTwice() {
        GameSetup<LineState, Integer> setup = new GameSetup<>("Line", game, game::start, 7,
                List.of(Heuristic.zero(), game.threat()));

        assertEquals(List.of("zero", "threat"), setup.heuristicNames());
    }

    @Test
    void makesAFreshStartingStateEachTime() {
        GameSetup<LineState, Integer> setup = new GameSetup<>("Line", game, () -> new LineState("-------",
                Player.X), 7, List.of());

        assertEquals(setup.newInitialState(), setup.newInitialState());
        assertNotSame(setup.newInitialState(), setup.newInitialState());
        assertSame(game, setup.game());
    }

    @Test
    void rejectsBadSetups() {
        assertThrows(IllegalArgumentException.class,
                () -> new GameSetup<>(" ", game, game::start, 7, List.of()));
        assertThrows(IllegalArgumentException.class,
                () -> new GameSetup<>("Line", null, game::start, 7, List.of()));
        assertThrows(IllegalArgumentException.class,
                () -> new GameSetup<>("Line", game, game::start, 0, List.of()));
        assertThrows(IllegalArgumentException.class,
                () -> new GameSetup<>("Line", game, game::start, 7, List.of(game.threat(), game.threat())));
        assertThrows(IllegalArgumentException.class, () -> game.setup().heuristic("mobility"));
    }

    @Test
    void appExploresTheTreeAndQuitsWithAnyGame() {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));
        try {
            GameSetup<LineState, Integer> setup = game.setup();
            new App<>(setup, new Scanner("2\nn\n3\n"), setup.heuristic("threat")).run();
        } finally {
            System.setOut(originalOut);
        }

        String text = output.toString();
        assertTrue(text.startsWith("Three in a Row"), text);
        assertTrue(text.contains("Nodes to depth 4: 1100"), text);
        assertTrue(text.contains("States after 2 moves: 42"), text);
    }
}
