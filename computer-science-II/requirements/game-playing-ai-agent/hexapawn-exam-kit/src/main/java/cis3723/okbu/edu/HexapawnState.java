package cis3723.okbu.edu;

import java.util.Arrays;

/**
 * A Hexapawn board and the player to move. PROVIDED, except for the
 * marked EXAM block, which you set at the start of class.
 *
 * <p>The state is immutable: nothing can change it after it is built.
 * {@link #getBoard()} returns a copy, so to make the state after a move, copy
 * the board, change the copy, and build a new state from it.
 *
 * <pre>
 *   board[row][column]   row 0 is printed as "1", column 0 as "a"
 *
 *     a b c d
 *   4 O O O O 4     row 3 (ROWS - 1): O's starting row, X's far row
 *   3 . . . . 3
 *   2 . . . . 2
 *   1 X X X X 1     row 0: X's starting row, O's far row
 *     a b c d
 * </pre>
 *
 * X moves first, toward higher rows. O moves toward row 0.
 */
public final class HexapawnState {
    // =====================================================================
    // EXAM: at the start of class, set VARIANT to the letter your instructor
    // announces, and make any other change to the constants below that the
    // announcement asks for. Leave it as "BASE" until then.
    // =====================================================================
    public static final String VARIANT = "BASE";

    /** Number of columns (a to d). Use this, not a literal. */
    public static final int COLUMNS = 4;

    /** Number of rows (1 to 4 on the standard board). Use this, not a literal. */
    public static final int ROWS = 4;

    /**
     * The most moves a game can last: every pawn steps forward until it is one
     * row from its far row, then one more move wins. 17 on the 4x4 board. The
     * app allows search depths from 1 to this.
     */
    public static final int MAX_DEPTH = 2 * COLUMNS * (ROWS - 2) + 1;

    public static final char X = 'X';
    public static final char O = 'O';
    public static final char EMPTY = '.';

    private final char[][] board;
    private final Player currentPlayer;

    /** The starting position: X fills row 0, O fills the last row, X to move. */
    public HexapawnState() {
        this(startingBoard(), Player.X);
    }

    /**
     * A position with the given board and player to move. The board is copied,
     * so changing the array afterward does not change this state.
     *
     * @param board         {@code ROWS} rows of {@code COLUMNS} cells, each
     *                      {@link #X}, {@link #O} or {@link #EMPTY}
     * @param currentPlayer the player to move
     * @throws IllegalArgumentException if the board is the wrong size or has
     *                                  another character
     */
    public HexapawnState(char[][] board, Player currentPlayer) {
        if (board == null || board.length != ROWS) {
            throw new IllegalArgumentException("Board must have " + ROWS + " rows");
        }
        if (currentPlayer == null) {
            throw new IllegalArgumentException("Current player is required");
        }
        this.board = new char[ROWS][COLUMNS];
        for (int row = 0; row < ROWS; row++) {
            if (board[row] == null || board[row].length != COLUMNS) {
                throw new IllegalArgumentException("Each row must have " + COLUMNS + " cells");
            }
            for (int column = 0; column < COLUMNS; column++) {
                char cell = board[row][column];
                if (cell != X && cell != O && cell != EMPTY) {
                    throw new IllegalArgumentException("Cells must be X, O or " + EMPTY + ", not '" + cell + "'");
                }
                this.board[row][column] = cell;
            }
        }
        this.currentPlayer = currentPlayer;
    }

    /** Returns {@link #X}, {@link #O} or {@link #EMPTY}. */
    public char getPiece(int row, int column) {
        if (!Square.isOnBoard(row, column)) {
            throw new IllegalArgumentException("Row " + row + ", column " + column + " is off the board");
        }
        return board[row][column];
    }

    /** Returns {@link #X}, {@link #O} or {@link #EMPTY}. */
    public char getPiece(Square square) {
        return board[square.row()][square.column()];
    }

    public Player getCurrentPlayer() {
        return currentPlayer;
    }

    /** Returns a copy of the board. Changing the copy does not change this state. */
    public char[][] getBoard() {
        char[][] copy = new char[ROWS][];
        for (int row = 0; row < ROWS; row++) {
            copy[row] = Arrays.copyOf(board[row], COLUMNS);
        }
        return copy;
    }

    /** The character for a player's pawns: {@link #X} or {@link #O}. */
    public static char pieceOf(Player player) {
        return player == Player.X ? X : O;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof HexapawnState)) {
            return false;
        }
        HexapawnState that = (HexapawnState) other;
        return currentPlayer == that.currentPlayer && Arrays.deepEquals(board, that.board);
    }

    @Override
    public int hashCode() {
        return 31 * Arrays.deepHashCode(board) + currentPlayer.hashCode();
    }

    /** The same text as {@code serializeState}, for test messages and debugging. */
    @Override
    public String toString() {
        StringBuilder text = new StringBuilder();
        for (char[] row : board) {
            text.append(row);
        }
        return text.append(':').append(currentPlayer).toString();
    }

    private static char[][] startingBoard() {
        char[][] start = new char[ROWS][COLUMNS];
        for (char[] row : start) {
            Arrays.fill(row, EMPTY);
        }
        Arrays.fill(start[0], X);
        Arrays.fill(start[ROWS - 1], O);
        return start;
    }
}
