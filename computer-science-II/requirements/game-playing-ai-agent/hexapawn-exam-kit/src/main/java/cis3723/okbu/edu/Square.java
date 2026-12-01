package cis3723.okbu.edu;

/**
 * One square of the Hexapawn board. PROVIDED: you do not need to change this.
 *
 * <p>Rows and columns count from 0 in the code. A person sees column 0 as
 * "a" and row 0 as "1", so {@code new Square(0, 1)} is the square b1.
 *
 * <ul>
 * <li>Row 0 is X's starting row; row {@code HexapawnState.ROWS - 1} is O's.</li>
 * <li>The constructor rejects squares that are off the board. Check
 * {@link #isOnBoard} first when a square might be off the edge.</li>
 * </ul>
 *
 * @param row    0 to {@code HexapawnState.ROWS - 1}
 * @param column 0 to {@code HexapawnState.COLUMNS - 1}
 */
public record Square(int row, int column) {
    public Square {
        if (!isOnBoard(row, column)) {
            throw new IllegalArgumentException("Square (row " + row + ", column " + column + ") is off the board");
        }
    }

    /** Returns true if the row and column are both on the board. */
    public static boolean isOnBoard(int row, int column) {
        return row >= 0 && row < HexapawnState.ROWS && column >= 0 && column < HexapawnState.COLUMNS;
    }

    /** The label a person sees and types, such as "b1". */
    public String label() {
        return String.valueOf((char) ('a' + column)) + (row + 1);
    }

    /**
     * Reads a label such as "b1" (upper or lower case).
     *
     * @throws IllegalArgumentException if the text is not a square on the board
     */
    public static Square parse(String label) {
        if (label == null) {
            throw new IllegalArgumentException("A square is required");
        }
        String text = label.trim().toLowerCase();
        if (text.length() < 2) {
            throw new IllegalArgumentException("'" + label + "' is not a square");
        }
        int column = text.charAt(0) - 'a';
        int row;
        try {
            row = Integer.parseInt(text.substring(1)) - 1;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + label + "' is not a square");
        }
        if (!isOnBoard(row, column)) {
            throw new IllegalArgumentException("'" + label + "' is not on the board");
        }
        return new Square(row, column);
    }

    @Override
    public String toString() {
        return label();
    }
}
