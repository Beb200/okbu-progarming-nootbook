package cis3723.okbu.edu;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * F8.4/F8.5: counts the states visited by plain Minimax, alpha-beta without
 * move ordering, and alpha-beta with move ordering, at each depth from 1 to
 * {@link #MAX_DEPTH}. Every search starts from the same state and uses the same
 * heuristic. The benchmark uses no randomness, so running it twice gives the
 * same results.
 *
 * @param <S> game-state type
 * @param <M> move type
 */
public class Benchmark<S, M> {
    public static final String DEFAULT_FILE = "benchmark_results.csv";
    public static final int MAX_DEPTH = 8;
    static final String HEADER = "depth,minimax_nodes,alphabeta_nodes,alphabeta_ordered_nodes,percent_reduction";

    /** One depth's results. {@code score} is the value all three searches agreed on. */
    public record Row(int depth, long minimaxNodes, long alphaBetaNodes, long orderedNodes, int score) {
        /** (minimax_nodes - alphabeta_ordered_nodes) / minimax_nodes * 100. */
        public double percentReduction() {
            return (minimaxNodes - orderedNodes) * 100.0 / minimaxNodes;
        }
    }

    private final Game<S, M> game;
    private final Heuristic<S> heuristic;

    public Benchmark(Game<S, M> game, Heuristic<S> heuristic) {
        if (game == null || heuristic == null) {
            throw new IllegalArgumentException("Game and heuristic are required");
        }
        this.game = game;
        this.heuristic = heuristic;
    }

    /**
     * F8.4: searches from the start state to every depth from 1 to
     * {@code maxDepth}.
     *
     * @throws IllegalStateException if the three searches disagree on a score,
     *                               which would mean a search is wrong
     */
    public List<Row> run(S start, int maxDepth) {
        if (start == null || game.isTerminal(start)) {
            throw new IllegalArgumentException("The benchmark needs an unfinished starting state");
        }
        if (maxDepth < 1) {
            throw new IllegalArgumentException("Depth must be at least 1");
        }
        boolean maximizing = SearchScores.isMaximizing(game.getCurrentPlayer(start));
        List<Row> rows = new ArrayList<>();
        for (int depth = 1; depth <= maxDepth; depth++) {
            MinimaxAi<S, M> minimax = new MinimaxAi<>(game, depth, heuristic);
            int minimaxScore = minimax.minimax(start, depth, maximizing);

            AlphaBetaAi<S, M> unordered = new AlphaBetaAi<>(game, depth, heuristic, false);
            int unorderedScore = unordered.minimaxAb(start, depth, Integer.MIN_VALUE, Integer.MAX_VALUE, maximizing);

            AlphaBetaAi<S, M> ordered = new AlphaBetaAi<>(game, depth, heuristic, true);
            int orderedScore = ordered.minimaxAb(start, depth, Integer.MIN_VALUE, Integer.MAX_VALUE, maximizing);

            if (minimaxScore != unorderedScore || minimaxScore != orderedScore) {
                throw new IllegalStateException("Searches disagree at depth " + depth + ": minimax "
                        + minimaxScore + ", alpha-beta " + unorderedScore + ", ordered " + orderedScore);
            }
            rows.add(new Row(depth, minimax.getLastNodesExplored(), unordered.getLastNodesExplored(),
                    ordered.getLastNodesExplored(), minimaxScore));
        }
        return rows;
    }

    /** F8.5: writes the results, replacing any earlier file. */
    public static void writeCsv(Path file, List<Row> rows) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(file)) {
            writer.write(HEADER);
            writer.newLine();
            for (Row row : rows) {
                writer.write(String.format(Locale.ROOT, "%d,%d,%d,%d,%.1f", row.depth(), row.minimaxNodes(),
                        row.alphaBetaNodes(), row.orderedNodes(), row.percentReduction()));
                writer.newLine();
            }
        }
    }

    /** F8.5: prints the game, the starting player, the heuristic, and a summary table. */
    public void printSummary(String gameName, S start, List<Row> rows) {
        System.out.println("Benchmark: " + gameName + ", from the starting state with "
                + game.getCurrentPlayer(start) + " to move");
        System.out.println("Evaluation at the depth limit: " + heuristic.name());
        System.out.println();
        System.out.printf("%5s %14s %14s %14s %10s%n", "Depth", "Minimax", "Alpha-beta", "Ordered", "Reduction");
        for (Row row : rows) {
            System.out.printf(Locale.ROOT, "%5d %,14d %,14d %,14d %9.1f%%%n", row.depth(), row.minimaxNodes(),
                    row.alphaBetaNodes(), row.orderedNodes(), row.percentReduction());
        }
    }
}
