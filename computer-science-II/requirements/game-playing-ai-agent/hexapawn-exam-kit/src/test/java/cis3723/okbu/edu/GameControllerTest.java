package cis3723.okbu.edu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import cis3723.okbu.edu.LineGame.LineState;

/** Uses a line of 5 cells, so whole games fit in a few lines of input. */
class GameControllerTest {
    private final LineGame game = new LineGame(5);
    private final ByteArrayOutputStream output = new ByteArrayOutputStream();
    private PrintStream originalOut;

    @TempDir
    Path folder;

    @BeforeEach
    void captureOutput() {
        originalOut = System.out;
        System.setOut(new PrintStream(output));
    }

    @AfterEach
    void restoreOutput() {
        System.setOut(originalOut);
    }

    @Test
    void twoHumansPlayToAWinAndSeeTheMoveHistory() {
        GameController<LineState, Integer> controller = controllerWithInput("1", "4", "2", "5", "3");
        controller.newGame(game.start());

        assertTrue(controller.play());

        String text = output.toString();
        assertTrue(text.contains("Player X wins!"), text);
        assertTrue(text.contains("  1. X plays 1"), text);
        assertTrue(text.contains("  4. O plays 5"), text);
        assertTrue(text.contains("  5. X plays 3"), text);
        assertEquals(List.of(0, 3, 1, 4, 2), controller.getMoves());
        assertTrue(controller.getHistory().containsGame(List.of(0, 3, 1, 4, 2)));
    }

    @Test
    void announcesDraw() {
        GameController<LineState, Integer> controller = controllerWithInput("1", "2", "3", "4", "5");
        controller.newGame(game.start());

        assertTrue(controller.play());

        assertTrue(output.toString().contains("Draw!"));
    }

    @Test
    void rejectsBadInputAndRepromptsWithoutChangingTheBoard() {
        GameController<LineState, Integer> controller =
                controllerWithInput("abc", "10", "", "3", "3", "1", "quit");
        controller.newGame(game.start());

        assertFalse(controller.play());

        String text = output.toString();
        assertTrue(text.contains("'abc' is not a move"), text);
        assertTrue(text.contains("'10' is not a move"), text);
        assertTrue(text.contains("Please type a move."), text);
        assertTrue(text.contains("Move 3 is not available. Legal moves: 1, 2, 4, 5."), text);
        assertEquals(List.of(2, 0), controller.getMoves());
    }

    @Test
    void runningOutOfInputStopsTheGame() {
        GameController<LineState, Integer> controller = controllerWithInput("3");
        controller.newGame(game.start());

        assertFalse(controller.play());
        assertEquals(0, controller.getHistory().size());
    }

    @Test
    void humanAgainstRandomAiFinishesAndLogsEachAiMove() throws IOException {
        Path log = folder.resolve("performance_log.csv");
        // Enough "next free cell" guesses that the human always has a legal move to offer.
        GameController<LineState, Integer> controller = controllerWithInput(
                "1", "2", "3", "4", "5", "1", "2", "3", "4", "5", "1", "2", "3", "4", "5");
        controller.setAiPlayer(Player.O, new RandomAi<>(game, 3723));
        controller.setPerformanceLog(new PerformanceLog(log));
        controller.newGame(game.start());

        assertTrue(controller.play());

        int aiMoves = controller.getMoves().size() / 2;
        List<String> lines = Files.readAllLines(log);
        assertEquals(1 + aiMoves, lines.size());
        assertTrue(lines.get(1).contains(",2,O,"), lines.get(1));
        assertTrue(output.toString().contains("Random AI (O) plays"));
    }

    @Test
    void twoRandomAisPlayAWholeGameWithoutInput() {
        GameController<LineState, Integer> controller = controllerWithInput();
        controller.setAiPlayer(Player.X, new RandomAi<>(game, 1));
        controller.setAiPlayer(Player.O, new RandomAi<>(game, 2));
        controller.newGame(game.start());

        assertTrue(controller.play());
        assertTrue(game.isTerminal(controller.getState()));
    }

    @Test
    void minimaxAiLogsNodesExploredForEachMove() throws IOException {
        Path log = folder.resolve("performance_log.csv");
        GameController<LineState, Integer> controller = controllerWithInput();
        controller.setAiPlayer(Player.X, new MinimaxAi<>(game, 2));
        controller.setAiPlayer(Player.O, new MinimaxAi<>(game, 2));
        controller.setPerformanceLog(new PerformanceLog(log));
        controller.newGame(game.start());

        assertTrue(controller.play());

        // From the empty line of 5, depth 2 visits 1 + 5 + 5*4 nodes.
        List<String> lines = Files.readAllLines(log);
        assertEquals(1 + controller.getMoves().size(), lines.size());
        assertTrue(lines.get(1).endsWith(",26"), lines.get(1));
        assertTrue(output.toString().contains("Minimax AI (depth 2) (X) plays"));
    }

    @Test
    void savedGameResumesWhereItLeftOff() throws IOException {
        Path file = folder.resolve("game.txt");
        GameController<LineState, Integer> first = controllerWithInput("3", "1", "save " + file, "quit");
        first.newGame(game.start());
        assertFalse(first.play());

        assertEquals(List.of("state=O-X--:X", "moves=X:3,O:1"), Files.readAllLines(file));

        GameController<LineState, Integer> second = controllerWithInput("4", "2", "5");
        second.loadGame(file);
        assertEquals(first.getState(), second.getState());
        assertEquals(List.of(2, 0), second.getMoves());

        assertTrue(second.play());
        String text = output.toString();
        assertTrue(text.contains("Player X wins!"), text);
        assertTrue(text.contains("  1. X plays 3"), text);
        assertTrue(text.contains("  5. X plays 5"), text);
    }

    @Test
    void loadingABadFileLeavesTheCurrentGameAlone() throws IOException {
        Path file = folder.resolve("bad.txt");
        Files.writeString(file, "state=nonsense\nmoves=\n");
        GameController<LineState, Integer> controller = controllerWithInput();
        LineState start = game.applyMove(game.start(), 2);
        controller.newGame(start);

        assertThrows(IllegalArgumentException.class, () -> controller.loadGame(file));
        assertEquals(start, controller.getState());
    }

    @Test
    void errorsFromACraftedSaveFileCannotSendTerminalEscapes() throws IOException {
        // An OSC 52 clipboard write and a color change, hidden in each part of the file.
        String osc = "\u001b]52;c;cHduZWQ=\u0007";
        String color = "\u001b[31m";
        GameController<LineState, Integer> controller = controllerWithInput();
        for (String contents : new String[] {
                "state=-----:X\nmoves=X:1," + osc + "\n",
                "state=-----:X\nmoves=" + color + ":1\n",
                "state=-----:X\nmoves=X:" + osc + "\n",
                "state=" + osc + "\nmoves=\n"}) {
            Path file = folder.resolve("crafted.txt");
            Files.writeString(file, contents);

            IllegalArgumentException error =
                    assertThrows(IllegalArgumentException.class, () -> controller.loadGame(file));

            assertFalse(error.getMessage().contains("\u001b"), error.getMessage());
            assertFalse(error.getMessage().contains("\u0007"), error.getMessage());
        }
    }

    @Test
    void typedInputIsEchoedWithoutControlCharacters() {
        GameController<LineState, Integer> controller = controllerWithInput("a\u001b[2J", "quit");
        controller.newGame(game.start());

        controller.play();

        String text = output.toString();
        assertFalse(text.contains("\u001b"), text);
        assertTrue(text.contains("'a\\u001b[2J' is not a move"), text);
    }

    private GameController<LineState, Integer> controllerWithInput(String... lines) {
        String text = lines.length == 0 ? "" : String.join("\n", lines) + "\n";
        return new GameController<>(game, new Scanner(text));
    }
}
