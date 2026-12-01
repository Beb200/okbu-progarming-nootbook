package cis3723.okbu.edu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import cis3723.okbu.edu.LineGame.LineState;

class CommandLineOptionsTest {
    private final GameSetup<LineState, Integer> setup = new LineGame().setup();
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
    void noArgumentsMeansHumanModeWithTheGamesDefaults() {
        CommandLineOptions options = CommandLineOptions.parse(setup);

        assertEquals("human", options.mode());
        assertEquals("threat", options.heuristic());
        assertEquals("threat", options.heuristicA());
        assertEquals("positional", options.heuristicB());
        assertEquals(20, options.games());
        assertEquals(2, options.depth());
        assertEquals(3723, options.seed());
    }

    @Test
    void readsEveryOption() {
        CommandLineOptions options = CommandLineOptions.parse(setup, "--mode", "tournament", "--heuristic", "zero",
                "--heuristic-a", "zero", "--heuristic-b", "threat", "--games", "30", "--depth", "3", "--seed", "12");

        assertEquals(new CommandLineOptions("tournament", "zero", "zero", "threat", 30, 3, 12), options);
    }

    @Test
    void rejectsBadOptions() {
        assertThrows(IllegalArgumentException.class, () -> CommandLineOptions.parse(setup, "--mode", "replay"));
        assertThrows(IllegalArgumentException.class, () -> CommandLineOptions.parse(setup, "--heuristic", "mobility"));
        assertThrows(IllegalArgumentException.class, () -> CommandLineOptions.parse(setup, "--mode"));
        assertThrows(IllegalArgumentException.class, () -> CommandLineOptions.parse(setup, "--colour", "red"));
        assertThrows(IllegalArgumentException.class, () -> CommandLineOptions.parse(setup, "--games", "many"));
        assertThrows(IllegalArgumentException.class, () -> CommandLineOptions.parse(setup, "--games", "0"));
        // The line game lasts at most 7 moves.
        assertThrows(IllegalArgumentException.class, () -> CommandLineOptions.parse(setup, "--depth", "8"));
        assertThrows(IllegalArgumentException.class, () -> CommandLineOptions.parse(setup,
                "--mode", "tournament", "--heuristic-a", "threat", "--heuristic-b", "threat"));
    }

    @Test
    void aGameWithOnlyTheZeroHeuristicStillParses() {
        GameSetup<LineState, Integer> zeroOnly = new GameSetup<>("Three in a Row", new LineGame(),
                new LineGame()::start, 7, List.of());

        CommandLineOptions options = CommandLineOptions.parse(zeroOnly);

        assertEquals("zero", options.heuristic());
        assertThrows(IllegalArgumentException.class, () -> CommandLineOptions.parse(zeroOnly, "--mode", "tournament"));
    }

    @Test
    void usageListsTheGamesHeuristicsAndDepthLimit() {
        String usage = CommandLineOptions.usage(setup);

        assertTrue(usage.contains("Heuristics: threat, positional, zero"), usage);
        assertTrue(usage.contains("1-7"), usage);
    }

    @Test
    void benchmarkModeWritesTheResultsFile() throws IOException {
        Path file = folder.resolve("benchmark_results.csv");

        App.runBenchmark(setup, CommandLineOptions.parse(setup, "--mode", "benchmark", "--heuristic", "positional"),
                file);

        // Depths 1 to 7: the benchmark stops at the game's maximum depth.
        List<String> lines = Files.readAllLines(file);
        assertEquals(Benchmark.HEADER, lines.get(0));
        assertEquals(8, lines.size());
        String text = output.toString();
        assertTrue(text.contains("Benchmark: Three in a Row"), text);
        assertTrue(text.contains("Evaluation at the depth limit: positional"), text);
        assertTrue(text.contains("with X to move"), text);
    }

    @Test
    void tournamentModeWritesTheResultsFile() throws IOException {
        Path file = folder.resolve("tournament_results.csv");

        App.runTournament(setup, CommandLineOptions.parse(setup, "--mode", "tournament", "--games", "6", "--seed",
                "4"), file);

        List<String> lines = Files.readAllLines(file);
        assertEquals(Tournament.HEADER, lines.get(0));
        assertEquals(7, lines.size());
        String text = output.toString();
        assertTrue(text.contains("6 games, depth 2, seed 4"), text);
        assertTrue(text.contains("threat"), text);
    }
}
