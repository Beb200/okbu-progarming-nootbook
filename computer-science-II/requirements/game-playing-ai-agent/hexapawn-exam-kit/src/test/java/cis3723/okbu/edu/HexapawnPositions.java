package cis3723.okbu.edu;

import java.util.Arrays;

/**
 * Test helper: builds Hexapawn positions from square labels, so a test works
 * on any board size. For example
 * <pre>
 *   HexapawnPositions.of(Player.X, "a2 b1", "a3")
 * </pre>
 * is X pawns on a2 and b1, an O pawn on a3, and X to move.
 */
final class HexapawnPositions {
    private HexapawnPositions() {
    }

    /**
     * @param toMove    the player to move
     * @param xSquares  X's pawns, as labels separated by spaces ("" for none)
     * @param oSquares  O's pawns, as labels separated by spaces ("" for none)
     */
    static HexapawnState of(Player toMove, String xSquares, String oSquares) {
        char[][] board = new char[HexapawnState.ROWS][HexapawnState.COLUMNS];
        for (char[] row : board) {
            Arrays.fill(row, HexapawnState.EMPTY);
        }
        place(board, xSquares, HexapawnState.X);
        place(board, oSquares, HexapawnState.O);
        return new HexapawnState(board, toMove);
    }

    /** The label of a square on X's far row (the last row), for example "a4" on a 4x4 board. */
    static String farRowForX(char column) {
        return column + String.valueOf(HexapawnState.ROWS);
    }

    /** A move from its label, for example "b1-b2". */
    static HexapawnMove move(String label) {
        String[] squares = label.split("-");
        return new HexapawnMove(Square.parse(squares[0]), Square.parse(squares[1]));
    }

    private static void place(char[][] board, String squares, char piece) {
        if (squares.isBlank()) {
            return;
        }
        for (String label : squares.trim().split("\\s+")) {
            Square square = Square.parse(label);
            if (board[square.row()][square.column()] != HexapawnState.EMPTY) {
                throw new IllegalArgumentException("Two pawns on " + label);
            }
            board[square.row()][square.column()] = piece;
        }
    }
}
