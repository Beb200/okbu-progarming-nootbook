package cis3723.okbu.edu;

/**
 * A Hexapawn move: one pawn goes from one square to another. PROVIDED: you do
 * not need to change this.
 *
 * <p>Because this is a {@code record}, two moves with the same squares are
 * {@code equals} and have the same {@code hashCode}. The kit depends on that:
 * {@link GameController} checks a move with {@code legalMoves.contains(move)},
 * and {@link MoveHistory} uses moves as hash-map keys.
 *
 * <p>This class does not check that a move is legal. That is the job of
 * {@code HexapawnGame.getLegalMoves}.
 *
 * @param from the square the pawn leaves
 * @param to   the square the pawn lands on
 */
public record HexapawnMove(Square from, Square to) {
    public HexapawnMove {
        if (from == null || to == null) {
            throw new IllegalArgumentException("A move needs a from-square and a to-square");
        }
    }

    /** Shortcut for {@code new HexapawnMove(new Square(fromRow, fromColumn), new Square(toRow, toColumn))}. */
    public HexapawnMove(int fromRow, int fromColumn, int toRow, int toColumn) {
        this(new Square(fromRow, fromColumn), new Square(toRow, toColumn));
    }

    /** The label a person types, such as "b1-b2". */
    @Override
    public String toString() {
        return from.label() + "-" + to.label();
    }
}
