package cis3723.okbu.edu;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.StringJoiner;

/**
 * F4.1: runs a game between humans and/or AI players. It talks to the game
 * only through the {@link Game} interface, so it works for any game.
 *
 * @param <S> game-state type
 * @param <M> move type
 */
public class GameController<S, M> {
    public static final String DEFAULT_SAVE_FILE = "savegame.txt";
    private static final String STATE_KEY = "state=";
    private static final String MOVES_KEY = "moves=";

    private final Game<S, M> game;
    private final Scanner input;
    private final Map<Player, AiPlayer<S, M>> aiPlayers = new EnumMap<>(Player.class);
    private final MoveHistory<M> history = new MoveHistory<>();
    private PerformanceLog performanceLog;

    private S state;
    private final List<M> moves = new ArrayList<>();
    private final List<Player> movers = new ArrayList<>();

    public GameController(Game<S, M> game, Scanner input) {
        if (game == null || input == null) {
            throw new IllegalArgumentException("Game and input are required");
        }
        this.game = game;
        this.input = input;
    }

    /** Makes the player computer-controlled, or human again if {@code ai} is null. */
    public void setAiPlayer(Player player, AiPlayer<S, M> ai) {
        if (ai == null) {
            aiPlayers.remove(player);
        } else {
            aiPlayers.put(player, ai);
        }
    }

    /** Sets where AI move times are logged, or turns logging off if null. */
    public void setPerformanceLog(PerformanceLog performanceLog) {
        this.performanceLog = performanceLog;
    }

    public S getState() {
        return state;
    }

    public List<M> getMoves() {
        return List.copyOf(moves);
    }

    public MoveHistory<M> getHistory() {
        return history;
    }

    /** Starts a new game from the given state. */
    public void newGame(S initialState) {
        if (initialState == null) {
            throw new IllegalArgumentException("Initial state is required");
        }
        state = initialState;
        moves.clear();
        movers.clear();
    }

    /**
     * F4.3: plays until the game ends or a human quits. Shows the board after
     * every move and, when the game ends, announces the result and the moves.
     *
     * @return true if the game finished, false if a human quit
     */
    public boolean play() {
        if (state == null) {
            throw new IllegalStateException("Start or load a game first");
        }
        while (!game.isTerminal(state)) {
            System.out.println();
            game.display(state);
            AiPlayer<S, M> ai = aiPlayers.get(game.getCurrentPlayer(state));
            S next = ai == null ? humanTurn(state) : aiTurn(state, ai);
            if (next == null) {
                System.out.println("Game stopped before it finished.");
                return false;
            }
        }

        System.out.println();
        game.display(state);
        announceResult();
        history.addGame(moves);
        printMoveHistory();
        return true;
    }

    /**
     * F4.2/F4.4: asks the current human for a move until they give a legal one,
     * then applies it. The human may also type "save [file]" or "quit".
     *
     * @return the new state, or null if the human quit or input ran out
     */
    S humanTurn(S current) {
        Player player = game.getCurrentPlayer(current);
        while (true) {
            System.out.print("Player " + player + ", enter your move ('save [file]' or 'quit'): ");
            if (!input.hasNextLine()) {
                System.out.println();
                return null;
            }
            String line = input.nextLine().trim();
            String[] words = line.split("\\s+");

            if (line.equalsIgnoreCase("quit")) {
                return null;
            }
            if (words[0].equalsIgnoreCase("save") && words.length <= 2) {
                Path file = Path.of(words.length == 2 ? words[1] : DEFAULT_SAVE_FILE);
                try {
                    saveGame(file);
                    System.out.println("Game saved to " + file + ".");
                } catch (IOException e) {
                    System.out.println(SafeText.printable("Could not save to " + file + ": " + e.getMessage()));
                }
                continue;
            }
            if (line.isEmpty()) {
                System.out.println("Please type a move.");
                continue;
            }

            M move;
            try {
                move = game.parseMove(line);
            } catch (IllegalArgumentException e) {
                System.out.println("'" + SafeText.printable(line) + "' is not a move. "
                        + SafeText.printable(e.getMessage()) + ".");
                continue;
            }
            List<M> legalMoves = game.getLegalMoves(current);
            if (!legalMoves.contains(move)) {
                System.out.println("Move " + game.formatMove(move) + " is not available. Legal moves: "
                        + formatMoves(legalMoves) + ".");
                continue;
            }
            return makeMove(move);
        }
    }

    /** F5.2-F5.4, F7.5: lets the AI choose a move and logs its time and nodes explored. */
    S aiTurn(S current, AiPlayer<S, M> ai) {
        Player player = game.getCurrentPlayer(current);
        Timer.Result<M> timed = Timer.time(() -> ai.chooseMove(current));
        M move = timed.value();
        if (!game.getLegalMoves(current).contains(move)) {
            throw new IllegalStateException(ai.getName() + " chose an illegal move: " + move);
        }

        String label = game.formatMove(move);
        long nodes = ai.getLastNodesExplored();
        System.out.printf("%s (%s) plays %s  [%.3f ms, %,d nodes]%n", ai.getName(), player, label,
                timed.elapsedMillis(), nodes);
        if (performanceLog != null) {
            performanceLog.logMove(moves.size() + 1, player, label, timed.elapsedMillis(), nodes);
        }
        return makeMove(move);
    }

    /**
     * F6.4: writes the current state and the moves so far. The file has two
     * lines, for example:
     * <pre>
     * state=X---O----:X
     * moves=X:1,O:5
     * </pre>
     */
    public void saveGame(Path file) throws IOException {
        if (state == null) {
            throw new IllegalStateException("There is no game to save");
        }
        StringJoiner moveText = new StringJoiner(",");
        for (int i = 0; i < moves.size(); i++) {
            moveText.add(movers.get(i) + ":" + game.formatMove(moves.get(i)));
        }
        try (BufferedWriter writer = Files.newBufferedWriter(file)) {
            writer.write(STATE_KEY + game.serializeState(state));
            writer.newLine();
            writer.write(MOVES_KEY + moveText);
            writer.newLine();
        }
    }

    /**
     * F6.4: replaces the current game with one written by {@link #saveGame}.
     *
     * @throws IllegalArgumentException if the file is not a saved game
     */
    public void loadGame(Path file) throws IOException {
        String stateLine;
        String movesLine;
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            stateLine = reader.readLine();
            movesLine = reader.readLine();
        }
        if (stateLine == null || !stateLine.startsWith(STATE_KEY)
                || movesLine == null || !movesLine.startsWith(MOVES_KEY)) {
            throw new IllegalArgumentException(SafeText.printable(file + " is not a saved game"));
        }

        // The file is untrusted: error messages from parsing it may contain its
        // text, so they are made printable before anyone can display them.
        S loadedState;
        List<M> loadedMoves = new ArrayList<>();
        List<Player> loadedMovers = new ArrayList<>();
        try {
            loadedState = game.deserializeState(stateLine.substring(STATE_KEY.length()));
            String moveText = movesLine.substring(MOVES_KEY.length());
            if (!moveText.isEmpty()) {
                String[] entries = moveText.split(",");
                for (int i = 0; i < entries.length; i++) {
                    String[] parts = entries[i].split(":", 2);
                    if (parts.length != 2) {
                        throw new IllegalArgumentException("Move entry " + (i + 1) + " has no player");
                    }
                    loadedMovers.add(Player.valueOf(parts[0]));
                    loadedMoves.add(game.parseMove(parts[1]));
                }
            }
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(SafeText.printable(file + " is not a valid saved game: "
                    + e.getMessage()), e);
        }

        // Only replace the current game once everything has been read successfully.
        newGame(loadedState);
        moves.addAll(loadedMoves);
        movers.addAll(loadedMovers);
    }

    /** F4.3: prints who won, or that the game was a draw. */
    void announceResult() {
        int result = game.getResult(state);
        for (Player player : Player.values()) {
            if (result == player.getResult()) {
                System.out.println("Player " + player + " wins!");
                return;
            }
        }
        System.out.println("Draw!");
    }

    /** F6.5: prints the game's moves as a numbered list. */
    void printMoveHistory() {
        System.out.println("Move history:");
        for (int i = 0; i < moves.size(); i++) {
            System.out.printf("%3d. %s plays %s%n", i + 1, movers.get(i), game.formatMove(moves.get(i)));
        }
        if (!moves.isEmpty()) {
            List<M> opening = List.of(moves.get(0));
            System.out.println(history.countGamesStartingWith(opening) + " of " + history.size()
                    + " games this session opened with " + game.formatMove(moves.get(0)) + ".");
        }
    }

    private S makeMove(M move) {
        movers.add(game.getCurrentPlayer(state));
        moves.add(move);
        state = game.applyMove(state, move);
        return state;
    }

    private String formatMoves(List<M> list) {
        StringJoiner text = new StringJoiner(", ");
        for (M move : list) {
            text.add(game.formatMove(move));
        }
        return text.toString();
    }
}
