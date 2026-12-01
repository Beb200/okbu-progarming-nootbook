package cis3723.okbu.edu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

/**
 * Tests for the Hexapawn parts the kit provides. These run with
 * {@code mvn package} and pass before you write anything. They use the
 * {@code ROWS} and {@code COLUMNS} constants rather than literal board sizes.
 */
class HexapawnProvidedTest {
    private final HexapawnGame game = new HexapawnGame();

    // ---- HexapawnState ----

    @Test
    void maxDepthIsTheLongestPossibleGame() {
        assertEquals(2 * HexapawnState.COLUMNS * (HexapawnState.ROWS - 2) + 1, HexapawnState.MAX_DEPTH);
    }

    @Test
    void startingPositionFillsEachPlayersFirstRowWithXToMove() {
        HexapawnState start = new HexapawnState();

        assertEquals(Player.X, start.getCurrentPlayer());
        for (int row = 0; row < HexapawnState.ROWS; row++) {
            for (int column = 0; column < HexapawnState.COLUMNS; column++) {
                char expected = row == 0 ? 'X' : row == HexapawnState.ROWS - 1 ? 'O' : '.';
                assertEquals(expected, start.getPiece(row, column), "row " + row + ", column " + column);
                assertEquals(expected, start.getPiece(new Square(row, column)));
            }
        }
    }

    @Test
    void stateCannotBeChangedFromOutside() {
        char[][] board = new HexapawnState().getBoard();
        HexapawnState state = new HexapawnState(board, Player.X);

        board[1][0] = 'X';
        state.getBoard()[1][1] = 'X';

        assertEquals(new HexapawnState(), state);
        assertEquals('.', state.getPiece(1, 0));
        assertEquals('.', state.getPiece(1, 1));
    }

    @Test
    void equalStatesAreEqualAndHashTheSame() {
        HexapawnState a = HexapawnPositions.of(Player.O, "a2 b1", "c3");
        HexapawnState b = HexapawnPositions.of(Player.O, "b1 a2", "c3");

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, HexapawnPositions.of(Player.X, "a2 b1", "c3"));
        assertNotEquals(a, HexapawnPositions.of(Player.O, "a2 b1", "d3"));
    }

    @Test
    void rejectsBadBoards() {
        assertThrows(IllegalArgumentException.class, () -> new HexapawnState(new char[2][4], Player.X));
        assertThrows(IllegalArgumentException.class,
                () -> new HexapawnState(new char[HexapawnState.ROWS][3], Player.X));
        char[][] board = new HexapawnState().getBoard();
        assertThrows(IllegalArgumentException.class, () -> new HexapawnState(board, null));
        board[1][1] = 'Q';
        assertThrows(IllegalArgumentException.class, () -> new HexapawnState(board, Player.X));
        assertThrows(IllegalArgumentException.class, () -> new HexapawnState().getPiece(HexapawnState.ROWS, 0));
    }

    @Test
    void pieceOfMatchesThePlayersName() {
        assertEquals('X', HexapawnState.pieceOf(Player.X));
        assertEquals('O', HexapawnState.pieceOf(Player.O));
    }

    // ---- Square and HexapawnMove ----

    @Test
    void squaresHaveLabelsAndRejectOffBoardPositions() {
        assertEquals("b1", new Square(0, 1).label());
        assertEquals("d" + HexapawnState.ROWS, new Square(HexapawnState.ROWS - 1, 3).label());
        assertEquals(new Square(2, 2), Square.parse("C3"));
        assertTrue(Square.isOnBoard(0, 0));
        assertFalse(Square.isOnBoard(-1, 0));
        assertFalse(Square.isOnBoard(0, HexapawnState.COLUMNS));
        assertFalse(Square.isOnBoard(HexapawnState.ROWS, 0));
        assertThrows(IllegalArgumentException.class, () -> new Square(0, -1));
        assertThrows(IllegalArgumentException.class, () -> Square.parse("e1"));
        assertThrows(IllegalArgumentException.class, () -> Square.parse("a0"));
        assertThrows(IllegalArgumentException.class, () -> Square.parse("a" + (HexapawnState.ROWS + 1)));
        assertThrows(IllegalArgumentException.class, () -> Square.parse("b"));
    }

    @Test
    void movesWithTheSameSquaresAreEqualAndWorkAsHashKeys() {
        HexapawnMove a = new HexapawnMove(0, 1, 1, 1);
        HexapawnMove b = new HexapawnMove(new Square(0, 1), new Square(1, 1));

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, new HexapawnMove(0, 1, 1, 2));
        Set<HexapawnMove> set = new HashSet<>();
        set.add(a);
        assertTrue(set.contains(b));
        Map<HexapawnMove, Integer> map = new HashMap<>();
        map.put(a, 1);
        assertEquals(1, map.get(b));
        assertEquals("b1-b2", a.toString());
    }

    // ---- HexapawnGame: provided methods ----

    @Test
    void parseAndFormatRoundTripEveryPairOfSquares() {
        for (int fromRow = 0; fromRow < HexapawnState.ROWS; fromRow++) {
            for (int fromColumn = 0; fromColumn < HexapawnState.COLUMNS; fromColumn++) {
                for (int toRow = 0; toRow < HexapawnState.ROWS; toRow++) {
                    for (int toColumn = 0; toColumn < HexapawnState.COLUMNS; toColumn++) {
                        HexapawnMove move = new HexapawnMove(fromRow, fromColumn, toRow, toColumn);
                        assertEquals(move, game.parseMove(game.formatMove(move)));
                    }
                }
            }
        }
        assertEquals("b1-c2", game.formatMove(new HexapawnMove(0, 1, 1, 2)));
        assertEquals(new HexapawnMove(0, 1, 1, 2), game.parseMove("  B1 - c2 "));
    }

    @Test
    void parseRejectsTextThatIsNotTwoSquares() {
        for (String text : new String[] {"", "b1", "b1-", "b1-b2-b3", "b1 b2", "z1-a1", "b1-b9", "save"}) {
            assertThrows(IllegalArgumentException.class, () -> game.parseMove(text), text);
        }
        assertThrows(IllegalArgumentException.class, () -> game.parseMove(null));
    }

    @Test
    void serializesTheStartingPosition() {
        String middle = ".".repeat(HexapawnState.COLUMNS * (HexapawnState.ROWS - 2));

        assertEquals("XXXX" + middle + "OOOO:X", game.serializeState(new HexapawnState()));
    }

    @Test
    void serializationRoundTrips() {
        HexapawnState state = HexapawnPositions.of(Player.O, "a1 c2", "b3 d" + HexapawnState.ROWS);

        String text = game.serializeState(state);

        assertEquals(state, game.deserializeState(text));
        assertEquals(text, state.toString());
        assertTrue(text.startsWith("X.....X..O"), text);
        assertTrue(text.endsWith("O:O"), text);
    }

    @Test
    void deserializeRejectsBadText() {
        int cells = HexapawnState.ROWS * HexapawnState.COLUMNS;
        String good = game.serializeState(new HexapawnState());

        assertThrows(IllegalArgumentException.class, () -> game.deserializeState(null));
        assertThrows(IllegalArgumentException.class, () -> game.deserializeState(good.substring(1)));
        assertThrows(IllegalArgumentException.class, () -> game.deserializeState(good.replace(':', ';')));
        assertThrows(IllegalArgumentException.class, () -> game.deserializeState(good.replace(":X", ":Z")));
        assertThrows(IllegalArgumentException.class,
                () -> game.deserializeState("Q" + good.substring(1)));
        assertEquals(cells + 2, good.length());
    }

    @Test
    void displayShowsLabelsRowsAndThePlayerToMove() {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));
        try {
            game.display(new HexapawnState());
        } finally {
            System.setOut(originalOut);
        }

        String[] lines = output.toString().split("\\R");
        assertEquals(HexapawnState.ROWS + 3, lines.length);
        assertEquals("  a b c d", lines[0]);
        assertEquals(HexapawnState.ROWS + " O O O O " + HexapawnState.ROWS, lines[1]);
        assertEquals("1 X X X X 1", lines[HexapawnState.ROWS]);
        assertEquals("X to move", lines[lines.length - 1]);
    }

    @Test
    void positionHelperPlacesPawns() {
        HexapawnState state = HexapawnPositions.of(Player.X, "a2", "a3");

        assertEquals('X', state.getPiece(Square.parse("a2")));
        assertEquals('O', state.getPiece(Square.parse("a3")));
        assertEquals('.', state.getPiece(Square.parse("a1")));
        assertEquals(HexapawnPositions.move("a2-b3"), new HexapawnMove(1, 0, 2, 1));
        assertThrows(IllegalArgumentException.class, () -> HexapawnPositions.of(Player.X, "a2", "a2"));
    }
}
