package cis3723.okbu.edu;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * F9.8/F9.9: plays two heuristics against each other. Both sides use
 * {@link AlphaBetaAi} with move ordering at the same depth.
 *
 * <ul>
 * <li>The first move alternates: heuristic A moves first in odd-numbered
 * games, heuristic B in even-numbered games.</li>
 * <li>The search has no randomness, so the first {@link #RANDOM_OPENING_MOVES}
 * moves of each game (one per player) are chosen at random from a generator
 * created from the seed. Otherwise every game with the same first player
 * would be identical.</li>
 * <li>The same heuristics, number of games, depth, and seed always give the
 * same results (NF6).</li>
 * </ul>
 *
 * @param <S> game-state type
 * @param <M> move type
 */
public class Tournament<S, M> {
    public static final String DEFAULT_FILE = "tournament_results.csv";
    public static final int RANDOM_OPENING_MOVES = 2;
    public static final String DRAW = "draw";
    static final String HEADER = "game_number,first_player_heuristic,winner_heuristic,num_moves";

    /** One game's result. {@code winnerHeuristic} is {@link #DRAW} for a draw. */
    public record GameRecord(int gameNumber, String firstPlayerHeuristic, String winnerHeuristic, int numMoves) {
    }

    /** One heuristic's totals over a tournament. */
    public record Totals(String heuristic, int wins, int losses, int draws) {
    }

    private final Game<S, M> game;
    private final S initialState;

    public Tournament(Game<S, M> game, S initialState) {
        if (game == null || initialState == null) {
            throw new IllegalArgumentException("Game and initial state are required");
        }
        this.game = game;
        this.initialState = initialState;
    }

    /**
     * F9.8: plays {@code numGames} games between the two heuristics.
     *
     * @throws IllegalArgumentException if the heuristics share a name, so the
     *                                  results could not tell them apart
     */
    public List<GameRecord> run(Heuristic<S> heuristicA, Heuristic<S> heuristicB, int numGames, int depth,
            long seed) {
        if (heuristicA == null || heuristicB == null) {
            throw new IllegalArgumentException("Two heuristics are required");
        }
        if (heuristicA.name().equals(heuristicB.name())) {
            throw new IllegalArgumentException("The heuristics need different names: " + heuristicA.name());
        }
        if (heuristicA.name().equals(DRAW) || heuristicB.name().equals(DRAW)) {
            throw new IllegalArgumentException("'" + DRAW + "' is reserved for drawn games");
        }
        if (numGames < 1) {
            throw new IllegalArgumentException("Play at least one game");
        }

        AlphaBetaAi<S, M> aiA = new AlphaBetaAi<>(game, depth, heuristicA, true);
        AlphaBetaAi<S, M> aiB = new AlphaBetaAi<>(game, depth, heuristicB, true);
        Random random = new Random(seed);

        List<GameRecord> records = new ArrayList<>();
        for (int gameNumber = 1; gameNumber <= numGames; gameNumber++) {
            boolean aMovesFirst = gameNumber % 2 == 1;
            AlphaBetaAi<S, M> first = aMovesFirst ? aiA : aiB;
            AlphaBetaAi<S, M> second = aMovesFirst ? aiB : aiA;
            records.add(playOne(gameNumber, first, second, random));
        }
        return records;
    }

    private GameRecord playOne(int gameNumber, AlphaBetaAi<S, M> first, AlphaBetaAi<S, M> second, Random random) {
        Player firstPlayer = game.getCurrentPlayer(initialState);
        S state = initialState;
        int moves = 0;
        while (!game.isTerminal(state)) {
            M move;
            if (moves < RANDOM_OPENING_MOVES) {
                List<M> legal = game.getLegalMoves(state);
                move = legal.get(random.nextInt(legal.size()));
            } else {
                AlphaBetaAi<S, M> mover = game.getCurrentPlayer(state) == firstPlayer ? first : second;
                move = mover.chooseMove(state);
            }
            state = game.applyMove(state, move);
            moves++;
        }

        int result = game.getResult(state);
        String winner;
        if (result == 0) {
            winner = DRAW;
        } else {
            winner = result == firstPlayer.getResult() ? first.getHeuristic().name() : second.getHeuristic().name();
        }
        return new GameRecord(gameNumber, first.getHeuristic().name(), winner, moves);
    }

    /** F9.9: each heuristic's wins, losses, and draws, in the order given. */
    public static List<Totals> totals(List<GameRecord> records, String... heuristics) {
        List<Totals> totals = new ArrayList<>();
        for (String name : heuristics) {
            int wins = 0;
            int losses = 0;
            int draws = 0;
            for (GameRecord record : records) {
                if (record.winnerHeuristic().equals(DRAW)) {
                    draws++;
                } else if (record.winnerHeuristic().equals(name)) {
                    wins++;
                } else {
                    losses++;
                }
            }
            totals.add(new Totals(name, wins, losses, draws));
        }
        return totals;
    }

    /** F9.9: writes one row per game, replacing any earlier file. */
    public static void writeCsv(Path file, List<GameRecord> records) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(file)) {
            writer.write(HEADER);
            writer.newLine();
            for (GameRecord record : records) {
                writer.write(record.gameNumber() + "," + record.firstPlayerHeuristic() + ","
                        + record.winnerHeuristic() + "," + record.numMoves());
                writer.newLine();
            }
        }
    }

    /** F9.9: prints the settings and each heuristic's wins, losses, and draws. */
    public static void printSummary(String gameName, List<GameRecord> records, int depth, long seed,
            String heuristicA, String heuristicB) {
        System.out.println("Tournament: " + gameName + ", " + records.size() + " games, depth " + depth
                + ", seed " + seed);
        System.out.println("First " + RANDOM_OPENING_MOVES + " moves of each game are random; "
                + "the first player alternates, starting with " + heuristicA + ".");
        System.out.println();
        System.out.printf("%-12s %5s %7s %6s%n", "Heuristic", "Wins", "Losses", "Draws");
        for (Totals totals : totals(records, heuristicA, heuristicB)) {
            System.out.printf("%-12s %5d %7d %6d%n", totals.heuristic(), totals.wins(), totals.losses(),
                    totals.draws());
        }
    }
}
