package cis3723.okbu.edu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import cis3723.okbu.edu.LineGame.LineState;

class BenchmarkTest {
    private final LineGame game = new LineGame();

    @TempDir
    Path folder;

    @Test
    void reportsEveryDepthWithAgreeingScores() {
        List<Benchmark.Row> rows = new Benchmark<>(game, Heuristic.<LineState>zero())
                .run(game.start(), Benchmark.MAX_DEPTH);

        assertEquals(8, rows.size());
        for (int i = 0; i < rows.size(); i++) {
            Benchmark.Row row = rows.get(i);
            assertEquals(i + 1, row.depth());
            // Perfect play is a draw, so no depth can see a forced win for either side.
            assertEquals(0, row.score(), "depth " + row.depth());
        }
    }

    @Test
    void plainMinimaxVisitsTheWholeTreeToEachDepth() {
        List<Benchmark.Row> rows = new Benchmark<>(game, game.positional()).run(game.start(), Benchmark.MAX_DEPTH);

        GameTree<LineState, Integer> tree = new GameTree<>(game);
        for (Benchmark.Row row : rows) {
            assertEquals(tree.countNodes(new TreeNode<>(game.start()), row.depth()), row.minimaxNodes(),
                    "depth " + row.depth());
        }
    }

    @Test
    void depthOneHasNothingToPrune() {
        Benchmark.Row first = new Benchmark<>(game, game.positional()).run(game.start(), 1).get(0);

        assertEquals(first.minimaxNodes(), first.alphaBetaNodes());
        assertEquals(first.minimaxNodes(), first.orderedNodes());
        assertEquals(0.0, first.percentReduction());
    }

    @Test
    void writesTheSameFileEveryRun() throws IOException {
        Benchmark<LineState, Integer> benchmark = new Benchmark<>(game, game.positional());
        Path first = folder.resolve("first.csv");
        Path second = folder.resolve("second.csv");

        Benchmark.writeCsv(first, benchmark.run(game.start(), Benchmark.MAX_DEPTH));
        Benchmark.writeCsv(second, benchmark.run(game.start(), Benchmark.MAX_DEPTH));

        List<String> lines = Files.readAllLines(first);
        assertEquals(Benchmark.HEADER, lines.get(0));
        assertEquals(9, lines.size());
        assertEquals(lines, Files.readAllLines(second));
    }

    @Test
    void writingReplacesAnOldFile() throws IOException {
        Path file = folder.resolve("benchmark_results.csv");
        Files.writeString(file, "old,contents\n1,2\n3,4\n5,6\n7,8\n9,10\n11,12\n13,14\n15,16\n17,18\n");

        Benchmark.writeCsv(file, new Benchmark<>(game, Heuristic.<LineState>zero()).run(game.start(), 2));

        assertEquals(3, Files.readAllLines(file).size());
    }

    @Test
    void percentReductionComparesOrderedAlphaBetaWithMinimax() {
        Benchmark.Row row = new Benchmark.Row(5, 1_000, 400, 250, 0);

        assertEquals(75.0, row.percentReduction(), 1e-9);
        assertTrue(Benchmark.HEADER.endsWith("percent_reduction"));
    }

    @Test
    void rejectsAFinishedStartingState() {
        Benchmark<LineState, Integer> benchmark = new Benchmark<>(game, Heuristic.<LineState>zero());

        assertThrows(IllegalArgumentException.class, () -> benchmark.run(game.deserializeState("XXXOO--:O"), 3));
    }
}
