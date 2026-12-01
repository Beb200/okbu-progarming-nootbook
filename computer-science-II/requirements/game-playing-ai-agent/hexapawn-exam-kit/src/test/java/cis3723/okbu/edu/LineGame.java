package cis3723.okbu.edu;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

/**
 * A tiny test-only game, used to test the framework without Hexapawn: Three
 * in a Row on a single line.
 *
 * <ul>
 * <li>The board is one row of cells, 7 by default. X moves first.</li>
 * <li>On your turn, mark any empty cell.</li>
 * <li>Three of your marks in neighboring cells wins. A full line with no
 * three in a row is a draw.</li>
 * </ul>
 *
 * Moves are cell numbers from 0, shown to people as 1, 2, 3, ...; a state
 * serializes as its cells and the player to move, for example "X--O---:X".
 */
class LineGame implements Game<LineGame.LineState, Integer> {
    /** The cells ('X', 'O' or '-') and the player to move. */
    record LineState(String cells, Player toMove) {
    }

    static final int DEFAULT_LENGTH = 7;
    static final char EMPTY = '-';
    private static final int RUN = 3;

    private final int length;

    LineGame() {
        this(DEFAULT_LENGTH);
    }

    LineGame(int length) {
        if (length < RUN || length > 9) {
            throw new IllegalArgumentException("Length must be from 3 to 9");
        }
        this.length = length;
    }

    int length() {
        return length;
    }

    LineState start() {
        return new LineState(String.valueOf(EMPTY).repeat(length), Player.X);
    }

    /** A setup for {@link App} with the "threat" and "positional" heuristics, as in the reference. */
    GameSetup<LineState, Integer> setup() {
        return new GameSetup<>("Three in a Row", this, this::start, length, List.of(threat(), positional()));
    }

    @Override
    public List<Integer> getLegalMoves(LineState state) {
        List<Integer> moves = new ArrayList<>();
        if (winner(state) != null) {
            return moves;
        }
        for (int cell = 0; cell < length; cell++) {
            if (state.cells().charAt(cell) == EMPTY) {
                moves.add(cell);
            }
        }
        return moves;
    }

    @Override
    public LineState applyMove(LineState state, Integer move) {
        if (isTerminal(state)) {
            throw new IllegalStateException("Cannot move after the game is over");
        }
        if (move == null || move < 0 || move >= length || state.cells().charAt(move) != EMPTY) {
            throw new IllegalArgumentException("Not an empty cell: " + move);
        }
        char[] cells = state.cells().toCharArray();
        cells[move] = state.toMove().name().charAt(0);
        return new LineState(new String(cells), state.toMove().other());
    }

    @Override
    public boolean isTerminal(LineState state) {
        return winner(state) != null || state.cells().indexOf(EMPTY) < 0;
    }

    @Override
    public int getResult(LineState state) {
        Player winner = winner(state);
        return winner == null ? 0 : winner.getResult();
    }

    @Override
    public Player getCurrentPlayer(LineState state) {
        return state.toMove();
    }

    @Override
    public void display(LineState state) {
        StringBuilder line = new StringBuilder();
        for (int cell = 0; cell < length; cell++) {
            char mark = state.cells().charAt(cell);
            line.append(mark == EMPTY ? (char) ('1' + cell) : mark).append(' ');
        }
        System.out.println(line.toString().trim());
    }

    @Override
    public Integer parseMove(String text) {
        int label;
        try {
            label = Integer.parseInt(text.trim());
        } catch (NumberFormatException | NullPointerException e) {
            throw new IllegalArgumentException("Enter a cell number from 1 to " + length);
        }
        if (label < 1 || label > length) {
            throw new IllegalArgumentException("Enter a cell number from 1 to " + length);
        }
        return label - 1;
    }

    @Override
    public String formatMove(Integer move) {
        return String.valueOf(move + 1);
    }

    /** Cells nearest the center first; ties go to the lower cell. */
    @Override
    public List<Integer> rankMoves(LineState state) {
        int center = (length - 1) / 2;
        PriorityQueue<Integer> heap = new PriorityQueue<>(
                Comparator.comparingInt((Integer cell) -> Math.abs(cell - center)).thenComparingInt(cell -> cell));
        heap.addAll(getLegalMoves(state));
        List<Integer> ranked = new ArrayList<>();
        while (!heap.isEmpty()) {
            ranked.add(heap.poll());
        }
        return ranked;
    }

    @Override
    public String serializeState(LineState state) {
        return state.cells() + ":" + state.toMove();
    }

    @Override
    public LineState deserializeState(String text) {
        if (text == null || text.length() != length + 2 || text.charAt(length) != ':') {
            throw new IllegalArgumentException("Expected " + length + " cells, a colon, and X or O: " + text);
        }
        String cells = text.substring(0, length);
        if (!cells.matches("[XO-]*")) {
            throw new IllegalArgumentException("Cells must be X, O or -: " + text);
        }
        try {
            return new LineState(cells, Player.valueOf(text.substring(length + 1)));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Player to move must be X or O: " + text);
        }
    }

    /** The player with three in a row, or null. */
    Player winner(LineState state) {
        if (state.cells().contains("XXX")) {
            return Player.X;
        }
        if (state.cells().contains("OOO")) {
            return Player.O;
        }
        return null;
    }

    // ---- Heuristics, from X's point of view ----

    /**
     * Each window of three neighboring cells holding marks of only one player:
     * two marks score 50, one mark scores 10. X's windows add, O's subtract.
     */
    int threatScore(LineState state) {
        int score = 0;
        for (int start = 0; start + RUN <= length; start++) {
            String window = state.cells().substring(start, start + RUN);
            long xs = window.chars().filter(c -> c == 'X').count();
            long os = window.chars().filter(c -> c == 'O').count();
            if (os == 0) {
                score += windowValue(xs);
            } else if (xs == 0) {
                score -= windowValue(os);
            }
        }
        return score;
    }

    /** Each mark scores the number of windows through its cell, plus {@link #threatScore}. */
    int positionalScore(LineState state) {
        int score = 0;
        for (int cell = 0; cell < length; cell++) {
            int windows = Math.min(Math.min(cell, length - 1 - cell) + 1, Math.min(RUN, length - RUN + 1));
            char mark = state.cells().charAt(cell);
            if (mark == 'X') {
                score += windows;
            } else if (mark == 'O') {
                score -= windows;
            }
        }
        return score + threatScore(state);
    }

    Heuristic<LineState> threat() {
        return new Heuristic<>("threat", this::threatScore);
    }

    Heuristic<LineState> positional() {
        return new Heuristic<>("positional", this::positionalScore);
    }

    private static int windowValue(long marks) {
        if (marks == 2) {
            return 50;
        }
        if (marks == 1) {
            return 10;
        }
        return 0;
    }
}
