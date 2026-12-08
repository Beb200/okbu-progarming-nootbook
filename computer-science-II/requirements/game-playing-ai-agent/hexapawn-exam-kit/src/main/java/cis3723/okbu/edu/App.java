package cis3723.okbu.edu;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

/**
 * Command-line entry point (F10.1). {@link #gameSetup()} is the only place
 * that names a specific game; everything it hands the game to is generic.
 *
 * <ul>
 * <li>{@code --mode human} (the default): the interactive menu, where a person
 * plays against another person, the alpha-beta AI, or the random AI.</li>
 * <li>{@code --mode benchmark}: F8.4/F8.5.</li>
 * <li>{@code --mode tournament}: F9.8/F9.9.</li>
 * </ul>
 * See {@link CommandLineOptions} for every option.
 *
 * @param <S> game-state type
 * @param <M> move type
 */
public class App<S, M> {
    private static final int TREE_DEMO_DEPTH = 2;

    // =====================================================================
    // EXAM: register your game and heuristic here. This is the only part of
    // App you change. Replace the throw with something like:
    //
    //     return new GameSetup<>("Hexapawn", new HexapawnGame(), HexapawnState::new,
    //             HexapawnState.MAX_DEPTH, List.of(HexapawnHeuristics.heuristic()));
    //
    // The "zero" heuristic is added for you, after yours.
    // =====================================================================
    static GameSetup<?, ?> gameSetup() {
        //throw new UnsupportedOperationException("Register your game in App.gameSetup()");
        return new GameSetup<>("Hexapawn", new HexapawnGame(), HexapawnState::new,
                 HexapawnState.MAX_DEPTH, List.of(HexapawnHeuristics.heuristic()));
    }
    // ======================== end of the EXAM block ========================

    private final GameSetup<S, M> setup;
    private final Game<S, M> game;
    private final Scanner input;
    private final Heuristic<S> heuristic;
    private final GameController<S, M> controller;

    public App(GameSetup<S, M> setup, Scanner input, Heuristic<S> heuristic) {
        this.setup = setup;
        this.game = setup.game();
        this.input = input;
        this.heuristic = heuristic;
        this.controller = new GameController<>(game, input);
        controller.setPerformanceLog(new PerformanceLog(Path.of(PerformanceLog.DEFAULT_FILE)));
    }

    public static void main(String[] args) {
        start(gameSetup(), args);
    }

    private static <S, M> void start(GameSetup<S, M> setup, String[] args) {
        CommandLineOptions options;
        try {
            options = CommandLineOptions.parse(setup, args);
        } catch (IllegalArgumentException e) {
            System.err.println(SafeText.printable(e.getMessage()));
            System.err.println(CommandLineOptions.usage(setup));
            System.exit(2);
            return;
        }

        try {
            switch (options.mode()) {
                case CommandLineOptions.BENCHMARK -> runBenchmark(setup, options, Path.of(Benchmark.DEFAULT_FILE));
                case CommandLineOptions.TOURNAMENT ->
                        runTournament(setup, options, Path.of(Tournament.DEFAULT_FILE));
                default -> new App<>(setup, new Scanner(System.in), setup.heuristic(options.heuristic())).run();
            }
        } catch (IOException e) {
            System.err.println("Could not write results: " + e.getMessage());
            System.exit(1);
        }
    }

    /**
     * F8.4/F8.5: runs the benchmark from the starting state, at depths 1 to
     * {@link Benchmark#MAX_DEPTH} (or the game's maximum depth, if smaller),
     * and saves the results.
     */
    static <S, M> void runBenchmark(GameSetup<S, M> setup, CommandLineOptions options, Path file)
            throws IOException {
        Benchmark<S, M> benchmark = new Benchmark<>(setup.game(), setup.heuristic(options.heuristic()));
        S start = setup.newInitialState();
        List<Benchmark.Row> rows = benchmark.run(start, Math.min(Benchmark.MAX_DEPTH, setup.maxDepth()));
        benchmark.printSummary(setup.name(), start, rows);
        Benchmark.writeCsv(file, rows);
        System.out.println();
        System.out.println("Saved " + file + ".");
    }

    /** F9.8/F9.9: runs the tournament and saves the results. */
    static <S, M> void runTournament(GameSetup<S, M> setup, CommandLineOptions options, Path file)
            throws IOException {
        Tournament<S, M> tournament = new Tournament<>(setup.game(), setup.newInitialState());
        List<Tournament.GameRecord> records = tournament.run(
                setup.heuristic(options.heuristicA()), setup.heuristic(options.heuristicB()),
                options.games(), options.depth(), options.seed());
        Tournament.printSummary(setup.name(), records, options.depth(), options.seed(), options.heuristicA(),
                options.heuristicB());
        Tournament.writeCsv(file, records);
        System.out.println();
        System.out.println("Saved " + file + ".");
    }

    public void run() {
        System.out.println(setup.name());
        while (true) {
            System.out.println();
            System.out.println("1. Play a game");
            System.out.println("2. Explore the game tree");
            System.out.println("3. Quit");
            String choice = ask("Choose 1-3: ");
            if (choice == null || choice.equals("3")) {
                return;
            } else if (choice.equals("1")) {
                playGames();
            } else if (choice.equals("2")) {
                exploreTree();
            } else {
                System.out.println("Please enter 1, 2, or 3.");
            }
        }
    }

    private void playGames() {
        if (!chooseOpponent() || !startOrLoad()) {
            return;
        }
        while (controller.play()) {
            String again = ask("Play again with the same players? (y/n): ");
            if (again == null || !again.equalsIgnoreCase("y")) {
                return;
            }
            controller.newGame(setup.newInitialState());
        }
    }

    private boolean chooseOpponent() {
        while (true) {
            String choice = ask("Opponent: 1 = another human, 2 = alpha-beta AI (" + heuristic.name()
                    + " heuristic), 3 = random AI: ");
            if (choice == null) {
                return false;
            }
            if (choice.equals("1")) {
                controller.setAiPlayer(Player.X, null);
                controller.setAiPlayer(Player.O, null);
                return true;
            }
            if (choice.equals("2")) {
                Integer depth = chooseDepth();
                return depth != null && chooseSide(new AlphaBetaAi<>(game, depth, heuristic));
            }
            if (choice.equals("3")) {
                // Print the seed so a surprising game can be replayed (NF6).
                long seed = System.currentTimeMillis();
                System.out.println("Random AI seed: " + seed);
                return chooseSide(new RandomAi<>(game, seed));
            }
            System.out.println("Please enter 1, 2, or 3.");
        }
    }

    private Integer chooseDepth() {
        int defaultDepth = Math.min(AlphaBetaAi.DEFAULT_DEPTH, setup.maxDepth());
        while (true) {
            String text = ask("Search depth (press Enter for " + defaultDepth + "): ");
            if (text == null) {
                return null;
            }
            if (text.isEmpty()) {
                return defaultDepth;
            }
            try {
                int depth = Integer.parseInt(text);
                if (depth >= 1 && depth <= setup.maxDepth()) {
                    return depth;
                }
            } catch (NumberFormatException e) {
                // Fall through to the message below.
            }
            System.out.println("Please enter a whole number from 1 to " + setup.maxDepth() + ".");
        }
    }

    private boolean chooseSide(AiPlayer<S, M> ai) {
        while (true) {
            String side = ask("Play as X (moves first) or O? ");
            if (side == null) {
                return false;
            }
            if (side.equalsIgnoreCase("X") || side.equalsIgnoreCase("O")) {
                Player human = Player.valueOf(side.toUpperCase());
                controller.setAiPlayer(human, null);
                controller.setAiPlayer(human.other(), ai);
                return true;
            }
            System.out.println("Please enter X or O.");
        }
    }

    private boolean startOrLoad() {
        while (true) {
            String file = ask("Saved game file to resume (press Enter for a new game): ");
            if (file == null) {
                return false;
            }
            if (file.isEmpty()) {
                controller.newGame(setup.newInitialState());
                return true;
            }
            try {
                controller.loadGame(Path.of(file));
                System.out.println(SafeText.printable("Loaded " + file + "."));
                return true;
            } catch (IOException | IllegalArgumentException e) {
                System.out.println(SafeText.printable("Could not load " + file + ": " + e.getMessage()));
            }
        }
    }

    private void exploreTree() {
        GameTree<S, M> tree = new GameTree<>(game);
        for (int depth = 0; depth <= 4; depth++) {
            System.out.println("Nodes to depth " + depth + ": "
                    + tree.countNodes(new TreeNode<>(setup.newInitialState()), depth));
        }

        TreeNode<S> root = new TreeNode<>(setup.newInitialState());
        System.out.println();
        System.out.println("States after " + TREE_DEMO_DEPTH + " moves: "
                + tree.statesAtDepth(root, TREE_DEMO_DEPTH).size());
        String show = ask("Print all of them? (y/n): ");
        if (show != null && show.equalsIgnoreCase("y")) {
            tree.printStatesAtDepth(root, TREE_DEMO_DEPTH);
        }

        System.out.println();
        tree.printFirstTerminal(root);
    }

    private String ask(String prompt) {
        System.out.print(prompt);
        if (!input.hasNextLine()) {
            System.out.println();
            return null;
        }
        return input.nextLine().trim();
    }
}
