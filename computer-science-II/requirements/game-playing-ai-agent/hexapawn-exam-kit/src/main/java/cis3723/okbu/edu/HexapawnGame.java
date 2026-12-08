package cis3723.okbu.edu;

import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;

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

    boolean draw = false;

    @Override
    public List<HexapawnMove> getLegalMoves(HexapawnState state) {
        //throw new UnsupportedOperationException("Write HexapawnGame.getLegalMoves");
        // Validate that the supplied state exists.
        requireState(state);

        // Finished positions have no legal moves, even if a pawn could
        // physically move or a pawn has reached a far row.
        if (terminalResult(state) != 0) {
            return new ArrayList<>();
        }

        // Find the pawn character belonging to the player whose turn it is.
        Player currentPlayer =  state.getCurrentPlayer();
        char currentPawn = HexapawnState.pieceOf(currentPlayer);

        //Find the pawn character belonging to the opposing player.
        char opponentPawn = HexapawnState.pieceOf(currentPlayer.other());

        // A pawn's direction is one row higher for X and one row lower for O.
        int forwardRow = currentPlayer == Player.X ? 1 : -1;
        int twoForwardRow = currentPlayer == Player.X ? 2 : -2;

        // Store all legal moves found on the board.
        List<HexapawnMove> moves = new ArrayList<>();

        // Search every board row and column for the current player's pawns.
        for (int row = 0; row < HexapawnState.ROWS; row++){
            for(int column = 0; column < HexapawnState.COLUMNS; column++){
                // Skip cells that do not contain the current player's pawn.
                if (state.getPiece(row, column) != currentPawn){
                    continue;
                }

                // Calculate the row one square directly forward.
                int straightRow = row + forwardRow;
                int twoStraightRow = row + twoForwardRow;

                // Check that the straight-forward square is on the board or is empty.
                if(Square.isOnBoard(straightRow, column)){
                    if (state.getPiece(straightRow, column)== HexapawnState.EMPTY){
                        //Create and add the straight move.
                        moves.add(new HexapawnMove(
                            new Square(row, column),
                            new Square(straightRow, column)));
                    }
                }

                //Check if pawn can move two squares
                if(Square.isOnBoard(twoStraightRow, column)){
                    if (state.getPiece(twoStraightRow, column)== HexapawnState.EMPTY && state.getPiece(straightRow, column)== HexapawnState.EMPTY ){
                        if(row == 0){
                            moves.add(new HexapawnMove(
                                new Square(row, column),
                                new Square(twoStraightRow, column)));
                        }
                    }
                }
                // A pawn may capture on either diagonal forward column.
            for (int diagonalColum : new int[]{column - 1, column + 1}){
                // Check that the diagonal square is on the board and if the pwan is enemy.
                if (Square.isOnBoard(straightRow, diagonalColum)){
                    if(state.getPiece(straightRow, diagonalColum) == opponentPawn){
                       // Create and add the capture move.
                       moves.add(new HexapawnMove(
                        new Square(row, column),
                        new Square(straightRow, diagonalColum))); 
                    }
                }
            }
            }

            
        }
        return moves;
    }

    /** The new state after the move. The given state must not change. */
    @Override
    public HexapawnState applyMove(HexapawnState state, HexapawnMove move) {
        //throw new UnsupportedOperationException("Write HexapawnGame.applyMove");

        // Reject a missing state using the existing helper.
        requireState(state);

        if (isTerminal(state)){
            throw new IllegalStateException("Game is OVER!!!!!");
        }

        // An absent move is an invalid argument.
        if (move == null){
            throw new IllegalArgumentException("Move is required");
        }

        // Reject any move that getLegalMoves did not generate.
        if(!getLegalMoves(state).contains(move)){
            throw new IllegalArgumentException("Illegal move: " + move);
        }

        // Identify the player making the move.
        Player currentPlayer = state.getCurrentPlayer();

        // Identify that player's pawn character on the board.
        char pawn = HexapawnState.pieceOf(currentPlayer);


        // Copy the board
        char[][] board = state.getBoard();

        // Remove the pawn from its starting square.
        board[move.from().row()][move.from().column()] = HexapawnState.EMPTY;

        // Place the pawn on its destination square.
        board[move.to().row()][move.to().column()] = pawn;

        // Hexapawn players alternate after every move.
        Player nextPlayer = currentPlayer.other();

        return  new HexapawnState(board, nextPlayer);
    }

    /** True when the game is over. See "Order of the checks" in README.md. */
    @Override
    public boolean isTerminal(HexapawnState state) {
        //throw new UnsupportedOperationException("Write HexapawnGame.isTerminal");

        requireState(state);

        //if(draw == true){
        //    return true;
        //}

        if (terminalResult(state) != 0) {
            return true;
        }

        // Pawns exist but the player to move has no legal move.
        return getLegalMoves(state).isEmpty();
    }

    /** +1 if X has won, -1 if O has won, 0 if nobody has won. */
    @Override
    public int getResult(HexapawnState state) {
        //throw new UnsupportedOperationException("Write HexapawnGame.getResult");
        requireState(state);

        int result = terminalResult(state);
        if (result != 0) {
            return result;
        }

        //blaocked player draws
        Player currentPlayer =  state.getCurrentPlayer();
        char currentPawn = HexapawnState.pieceOf(currentPlayer);
        boolean playerHasPawns = false;

        // Search every board row and column for the current player's pawns.
        for (int row = 0; row < HexapawnState.ROWS; row++){
            for(int column = 0; column < HexapawnState.COLUMNS; column++){
                // cells that do contain the current player's pawn.
                if (state.getPiece(row, column) == currentPawn){
                    playerHasPawns = true;
                }
            }
        }

        if (getLegalMoves(state).isEmpty() && playerHasPawns){
            draw = true;
            return 0;
        }

        if (getLegalMoves(state).isEmpty()) {
            return state.getCurrentPlayer() == Player.X ? -1 : 1;
        }

        return 0;
    }

    /**
     * Applies the first two terminal checks: far-row pawns, then a player
     * with no pawns. Returns 0 until the no-move check is evaluated.
     */
    private int terminalResult(HexapawnState state) {
        for (int column = 0; column < HexapawnState.COLUMNS; column++) {
            if (state.getPiece(HexapawnState.ROWS - 1, column) == HexapawnState.X) {
                return 1;
            }
        }

        for (int column = 0; column < HexapawnState.COLUMNS; column++) {
            if (state.getPiece(0, column) == HexapawnState.O) {
                return -1;
            }
        }

        char currentPawn = HexapawnState.pieceOf(state.getCurrentPlayer());
        for (int row = 0; row < HexapawnState.ROWS; row++) {
            for (int column = 0; column < HexapawnState.COLUMNS; column++) {
                if (state.getPiece(row, column) == currentPawn) {
                    return 0;
                }
            }
        }

        return state.getCurrentPlayer() == Player.X ? -1 : 1;
    }

    /** The player to move. */
    @Override
    public Player getCurrentPlayer(HexapawnState state) {
        //throw new UnsupportedOperationException("Write HexapawnGame.getCurrentPlayer");
        requireState(state);

        // Return the player stored inside the immutable state.
        return  state.getCurrentPlayer();
    }

    /**
     * Every legal move exactly once, most promising first. Use a
     * {@link java.util.PriorityQueue}.
     */
    @Override
    public List<HexapawnMove> rankMoves(HexapawnState state) {
        //throw new UnsupportedOperationException("Write HexapawnGame.rankMoves");
        requireState(state);

        // Obtain exactly the legal moves for this position.
        List<HexapawnMove> legal = getLegalMoves(state);

        // Create a highest-priority move queue.
        PriorityQueue<HexapawnMove> queue =
            new PriorityQueue<>((first, second) -> {
                // Compare the second move first to make larger priorities come out first.
                int priorityDifference =
                        Integer.compare(movePriority(state, second), movePriority(state, first));

                // Preserve a deterministic order when priorities are equal.
                if(priorityDifference != 0){
                    return priorityDifference;
                }

                // Sort equal-priority moves by their text labels.
                return first.toString().compareTo(second.toString());
            });

        // Add every legal move exactly once.
        queue.addAll(legal);
        
        // Create the returned list.
        List<HexapawnMove> ranked = new ArrayList<>();

        // Remove moves from highest to lowest priority.
        while (!queue.isEmpty()) {
            // Add the highest-priority remaining move.
            ranked.add(queue.remove());
        }

        // Return one result for every legal move.
        return ranked;
    }

    private int movePriority(HexapawnState state, HexapawnMove move){
        HexapawnState after = applyMove(state, move);

        // An immediate terminal position is the most promising kind of move.
        if (isTerminal(after)){
            // Return the best score if this player wins.
            if (getResult(after) == state.getCurrentPlayer().getResult()){
                return 1000;
            }
            // Return the lowest score if the move loses.
            return  -1000;
        }

        // Find the pawn character belonging to the opponent.
        char opponentPawn = HexapawnState.pieceOf(state.getCurrentPlayer().other());

        // A capture moves onto a square occupied by an opponent pawn.
        if (state.getPiece(move.to()) == opponentPawn){
            return 200;
        }

        // X advances toward higher rows.
        if (state.getCurrentPlayer() == Player.X){
            return 100 + move.to().row();
        }

        // O advances toward lower rows.
        return 100 + HexapawnState.ROWS - 1 - move.to().row();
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
