package cis3723.okbu.edu;

import java.util.List;

/**
 * Hexapawn, plugged into the kit through the {@link Game} interface.
 *
 * <p>PROVIDED: {@link #display}, {@link #parseMove}, {@link #formatMove},
 * {@link #serializeState} and {@link #deserializeState}.
 *
 * <p>YOU WRITE: {@link #getLegalMoves}, {@link #applyMove}, {@link #isTerminal},
 * {@link #getResult}, {@link #getCurrentPlayer} and {@link #rankMoves}. Each one
 * throws {@code UnsupportedOperationException} until you replace its body.
 * Add any private helper methods you like.
 *
 * <p>Read "Unwritten rules of the kit" in README.md before you start.
 */
public class HexapawnGame implements Game<HexapawnState, HexapawnMove> {
    private static final char SERIAL_SEPARATOR = ':';
    private static final int CELL_COUNT = HexapawnState.ROWS * HexapawnState.COLUMNS;

    // ===================================================================
    // EXAM: the methods you write
    // ===================================================================

    /**
     * Every legal move for the player to move, or an empty list if the game is
     * over. A pawn moves one square straight forward onto an empty square, or
     * one square diagonally forward onto a square holding an opponent's pawn.
     */
    @Override
    public List<HexapawnMove> getLegalMoves(HexapawnState state) {
        throw new UnsupportedOperationException("Write HexapawnGame.getLegalMoves");
    }

    /** The new state after the move. The given state must not change. */
    @Override
    public HexapawnState applyMove(HexapawnState state, HexapawnMove move) {
        throw new UnsupportedOperationException("Write HexapawnGame.applyMove");
    }

    /** True when the game is over. See "Order of the checks" in README.md. */
    @Override
    public boolean isTerminal(HexapawnState state) {
        throw new UnsupportedOperationException("Write HexapawnGame.isTerminal");
    }

    /** +1 if X has won, -1 if O has won, 0 if nobody has won. */
    @Override
    public int getResult(HexapawnState state) {
        throw new UnsupportedOperationException("Write HexapawnGame.getResult");
    }

    /** The player to move. */
    @Override
    public Player getCurrentPlayer(HexapawnState state) {
        throw new UnsupportedOperationException("Write HexapawnGame.getCurrentPlayer");
    }

    /**
     * Every legal move exactly once, most promising first. Use a
     * {@link java.util.PriorityQueue}.
     */
    @Override
    public List<HexapawnMove> rankMoves(HexapawnState state) {
        throw new UnsupportedOperationException("Write HexapawnGame.rankMoves");
    }

    // ===================================================================
    // PROVIDED: you do not need to change anything below this line.
    // ===================================================================

    /**
     * Prints the board with X's row 1 at the bottom, for example:
     * <pre>
     *   a b c d
     * 4 O O O O 4
     * 3 . . . . 3
     * 2 . . . . 2
     * 1 X X X X 1
     *   a b c d
     * X to move
     * </pre>
     */
    @Override
    public void display(HexapawnState state) {
        requireState(state);
        String columns = columnLabels();
        System.out.println(columns);
        for (int row = HexapawnState.ROWS - 1; row >= 0; row--) {
            StringBuilder line = new StringBuilder().append(row + 1).append(' ');
            for (int column = 0; column < HexapawnState.COLUMNS; column++) {
                line.append(state.getPiece(row, column)).append(' ');
            }
            System.out.println(line.append(row + 1));
        }
        System.out.println(columns);
        System.out.println(state.getCurrentPlayer() + " to move");
    }

    /**
     * Reads a move such as "b1-b2" or "B1-C2". This only checks that both
     * squares are on the board, not that the move is legal.
     *
     * @throws IllegalArgumentException if the text is not two squares joined by "-"
     */
    @Override
    public HexapawnMove parseMove(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Type a move such as b1-b2");
        }
        String[] parts = text.trim().split("\\s*-\\s*");
        if (parts.length != 2) {
            throw new IllegalArgumentException("Type a move such as b1-b2");
        }
        return new HexapawnMove(Square.parse(parts[0]), Square.parse(parts[1]));
    }

    /** The label a person types, such as "b1-b2". */
    @Override
    public String formatMove(HexapawnMove move) {
        return move.from().label() + "-" + move.to().label();
    }

    /**
     * Every cell, row 1 first and a to d within each row ('X', 'O' or '.'),
     * then a colon and the player to move. The starting position on a 4x4
     * board is "XXXX........OOOO:X".
     */
    @Override
    public String serializeState(HexapawnState state) {
        requireState(state);
        return state.toString();
    }

    /**
     * Rebuilds a state from {@link #serializeState}.
     *
     * @throws IllegalArgumentException if the text is not a valid state
     */
    @Override
    public HexapawnState deserializeState(String text) {
        if (text == null || text.length() != CELL_COUNT + 2 || text.charAt(CELL_COUNT) != SERIAL_SEPARATOR) {
            throw new IllegalArgumentException("Expected " + CELL_COUNT + " cells, a colon, and X or O: " + text);
        }
        char[][] board = new char[HexapawnState.ROWS][HexapawnState.COLUMNS];
        for (int i = 0; i < CELL_COUNT; i++) {
            board[i / HexapawnState.COLUMNS][i % HexapawnState.COLUMNS] = text.charAt(i);
        }
        Player toMove;
        try {
            toMove = Player.valueOf(text.substring(CELL_COUNT + 1));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Player to move must be X or O: " + text);
        }
        // The constructor rejects any cell that is not X, O or '.'.
        return new HexapawnState(board, toMove);
    }

    private static String columnLabels() {
        StringBuilder labels = new StringBuilder("  ");
        for (int column = 0; column < HexapawnState.COLUMNS; column++) {
            labels.append((char) ('a' + column)).append(' ');
        }
        return labels.toString().stripTrailing();
    }

    private static void requireState(HexapawnState state) {
        if (state == null) {
            throw new IllegalArgumentException("State is required");
        }
    }
}
