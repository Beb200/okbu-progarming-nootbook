package cis3723.okbu.edu;

import java.util.List;

/**
 * F10.1: the command-line options. Which heuristic names and depths are
 * allowed comes from the game's {@link GameSetup}.
 *
 * <pre>
 * --mode human|benchmark|tournament   default: human
 * --heuristic NAME                    human and benchmark modes; default: the game's first heuristic
 * --heuristic-a NAME, --heuristic-b NAME
 *                                     tournament mode; defaults: the game's first and second heuristics
 * --games N                           tournament mode; default: 20
 * --depth N                           tournament mode; default: 2
 * --seed N                            tournament mode; default: 3723
 * </pre>
 *
 * @param mode       "human", "benchmark", or "tournament"
 * @param heuristic  the heuristic for human and benchmark modes
 * @param heuristicA the first tournament heuristic (moves first in game 1)
 * @param heuristicB the second tournament heuristic
 * @param games      number of tournament games
 * @param depth      search depth for both tournament players
 * @param seed       seed for the tournament's random opening moves
 */
public record CommandLineOptions(String mode, String heuristic, String heuristicA, String heuristicB, int games,
        int depth, long seed) {
    public static final String HUMAN = "human";
    public static final String BENCHMARK = "benchmark";
    public static final String TOURNAMENT = "tournament";

    public static final int DEFAULT_GAMES = 20;
    public static final int DEFAULT_TOURNAMENT_DEPTH = 2;
    public static final long DEFAULT_SEED = 3723;

    /** The usage text for a game. */
    public static String usage(GameSetup<?, ?> setup) {
        List<String> names = setup.heuristicNames();
        return String.join(System.lineSeparator(),
                "Usage: java -cp target/classes cis3723.okbu.edu.App [options]",
                "  --mode human|benchmark|tournament   (default: human)",
                "  --heuristic NAME                    human and benchmark modes (default: " + names.get(0) + ")",
                "  --heuristic-a NAME --heuristic-b NAME",
                "                                      tournament heuristics (default: " + names.get(0) + ", "
                        + secondOrFirst(names) + ")",
                "  --games N                           tournament games (default: " + DEFAULT_GAMES + ")",
                "  --depth N                           tournament search depth, 1-" + setup.maxDepth()
                        + " (default: " + DEFAULT_TOURNAMENT_DEPTH + ")",
                "  --seed N                            tournament random seed (default: " + DEFAULT_SEED + ")",
                "Heuristics: " + String.join(", ", names));
    }

    /**
     * Reads the arguments.
     *
     * @throws IllegalArgumentException if an option is unknown, is missing its
     *                                  value, or has a value that is not allowed
     */
    public static CommandLineOptions parse(GameSetup<?, ?> setup, String... args) {
        List<String> names = setup.heuristicNames();
        String mode = HUMAN;
        String heuristic = names.get(0);
        String heuristicA = names.get(0);
        String heuristicB = secondOrFirst(names);
        int games = DEFAULT_GAMES;
        int depth = DEFAULT_TOURNAMENT_DEPTH;
        long seed = DEFAULT_SEED;

        for (int i = 0; i < args.length; i += 2) {
            String option = args[i];
            if (i + 1 >= args.length) {
                throw new IllegalArgumentException("Option " + option + " needs a value");
            }
            String value = args[i + 1];
            switch (option) {
                case "--mode" -> mode = value;
                case "--heuristic" -> heuristic = value;
                case "--heuristic-a" -> heuristicA = value;
                case "--heuristic-b" -> heuristicB = value;
                case "--games" -> games = parseInt(option, value);
                case "--depth" -> depth = parseInt(option, value);
                case "--seed" -> seed = parseLong(option, value);
                default -> throw new IllegalArgumentException("Unknown option " + option);
            }
        }

        if (!mode.equals(HUMAN) && !mode.equals(BENCHMARK) && !mode.equals(TOURNAMENT)) {
            throw new IllegalArgumentException("Unknown mode '" + mode + "'");
        }
        for (String name : new String[] {heuristic, heuristicA, heuristicB}) {
            if (!names.contains(name)) {
                throw new IllegalArgumentException("Unknown heuristic '" + name + "'. Choose one of " + names);
            }
        }
        if (mode.equals(TOURNAMENT) && heuristicA.equals(heuristicB)) {
            throw new IllegalArgumentException("--heuristic-a and --heuristic-b must differ");
        }
        if (games < 1) {
            throw new IllegalArgumentException("--games must be at least 1");
        }
        if (depth < 1 || depth > setup.maxDepth()) {
            throw new IllegalArgumentException("--depth must be from 1 to " + setup.maxDepth());
        }
        return new CommandLineOptions(mode, heuristic, heuristicA, heuristicB, games, depth, seed);
    }

    private static String secondOrFirst(List<String> names) {
        return names.size() > 1 ? names.get(1) : names.get(0);
    }

    private static int parseInt(String option, String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(option + " needs a whole number, not '" + value + "'");
        }
    }

    private static long parseLong(String option, String value) {
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(option + " needs a whole number, not '" + value + "'");
        }
    }
}
