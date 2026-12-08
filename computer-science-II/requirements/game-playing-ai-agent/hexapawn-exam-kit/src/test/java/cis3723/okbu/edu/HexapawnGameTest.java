package cis3723.okbu.edu;

import static cis3723.okbu.edu.HexapawnPositions.farRowForX;
import static cis3723.okbu.edu.HexapawnPositions.move;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Tests for the methods you write. They are tagged "student", so
 * {@code mvn package} skips them. Run them with {@code mvn test -Pstudent}.
 * Until you write the methods they fail with UnsupportedOperationException;
 * that is expected.
 *
 * <p>These tests check the rules in README.md. If the rule change announced in
 * class changes what a test expects, update that test. The grader's hidden
 * tests check more than these.
 */
@Tag("student")
class HexapawnGameTest {
    private final HexapawnGame game = new HexapawnGame();

    // ---- getLegalMoves, applyMove, getCurrentPlayer ----

    @Test
    void startingPositionHasFourForwardMovesWithXToMove() { //changed
        HexapawnState start = new HexapawnState();

        assertEquals(Player.X, game.getCurrentPlayer(start));
        assertEquals(Set.of(move("a1-a2"), move("a1-a3"), move("b1-b2"), move("b1-b3"), move("c1-c2"), move("c1-c3"), move("d1-d2"), move("d1-d3") ),
                new HashSet<>(game.getLegalMoves(start)));
        assertEquals(8, game.getLegalMoves(start).size());
    }

    @Test
    void applyMoveReturnsANewStateAndLeavesTheOriginalAlone() {
        HexapawnState start = new HexapawnState();
        String before = game.serializeState(start);

        HexapawnState after = game.applyMove(start, move("b1-b2"));

        assertEquals(before, game.serializeState(start), "applyMove changed the original state");
        assertEquals('.', after.getPiece(Square.parse("b1")));
        assertEquals('X', after.getPiece(Square.parse("b2")));
        assertEquals(Player.O, game.getCurrentPlayer(after));
    }

    @Test
    void xCapturesDiagonallyOnlyOntoAnOpponentsPawn() {
        // b2 cannot move straight (b3 is taken) or onto the empty a3; it can capture on c3.
        // a1 cannot move onto its own pawn on b2.
        HexapawnState state = HexapawnPositions.of(Player.X, "a1 b2", "b3 c3 d" + HexapawnState.ROWS);

        assertEquals(Set.of(move("a1-a2"), move("b2-c3"), move("b2-b4")), new HashSet<>(game.getLegalMoves(state)));
    }

    @Test
    void oMovesDownTheBoardAndCapturesDiagonally() {
        HexapawnState state = HexapawnPositions.of(Player.O, "b2 c2", "a4 c3");

        assertEquals(Set.of(move("a4-a3"), move("c3-b2")), new HashSet<>(game.getLegalMoves(state)));

        HexapawnState after = game.applyMove(state, move("c3-b2"));
        assertEquals('O', after.getPiece(Square.parse("b2")));
        assertEquals('.', after.getPiece(Square.parse("c3")));
        assertEquals('X', after.getPiece(Square.parse("c2")));
        assertEquals(Player.X, game.getCurrentPlayer(after));
    }

    // ---- isTerminal and getResult, in the order of the checks ----

    @Test
    void check1PawnOnItsFarRowWins() {
        HexapawnState xArrived = HexapawnPositions.of(Player.O, farRowForX('a') + " b1", "c3");
        HexapawnState oArrived = HexapawnPositions.of(Player.X, "c2", "a1 d3");

        assertTrue(game.isTerminal(xArrived));
        assertEquals(1, game.getResult(xArrived));
        assertTrue(game.getLegalMoves(xArrived).isEmpty(), "a finished game has no legal moves");
        assertTrue(game.isTerminal(oArrived));
        assertEquals(-1, game.getResult(oArrived));
        assertTrue(game.getLegalMoves(oArrived).isEmpty(), "a finished game has no legal moves");
    }

    @Test
    void check2PlayerToMoveWithNoPawnsLoses() {
        HexapawnState xHasNone = HexapawnPositions.of(Player.X, "", "c3");
        HexapawnState oHasNone = HexapawnPositions.of(Player.O, "b2", "");

        assertTrue(game.isTerminal(xHasNone));
        assertEquals(-1, game.getResult(xHasNone));
        assertTrue(game.isTerminal(oHasNone));
        assertEquals(1, game.getResult(oHasNone));
    }

    @Test
    void check3PlayerWithPawnsButNoMoveDraws() {//was - check3PlayerWithPawnsButNoMoveLoses
        // X's only pawn faces O's pawn head on and has nothing to capture.
        HexapawnState blocked = HexapawnPositions.of(Player.X, "a2", "a3");

        assertTrue(game.isTerminal(blocked));
        assertEquals(0, game.getResult(blocked));
        assertTrue(game.getLegalMoves(blocked).isEmpty());
    }

    @Test
    void check1ComesBeforeCheck3() {
        // O is to move and has no legal move, but X already has a pawn on its far row: check 1 decides.
        HexapawnState state = HexapawnPositions.of(Player.O, farRowForX('b') + " a2", "a3");

        assertTrue(game.isTerminal(state));
        assertEquals(1, game.getResult(state));
    }

    @Test
    void unfinishedGamesAreNotTerminalAndScoreZero() {
        HexapawnState start = new HexapawnState();
        HexapawnState middle = HexapawnPositions.of(Player.X, "a2 c1", "b3 d" + HexapawnState.ROWS);

        for (HexapawnState state : List.of(start, middle)) {
            assertFalse(game.isTerminal(state), game.serializeState(state));
            assertEquals(0, game.getResult(state), game.serializeState(state));
            assertFalse(game.getLegalMoves(state).isEmpty(), game.serializeState(state));
        }
    }

    // ---- rankMoves ----

    @Test
    void rankMovesReturnsEveryLegalMoveExactlyOnce() {
        for (HexapawnState state : ReachableStates.within(game, new HexapawnState(), 4)) {
            List<HexapawnMove> legal = new ArrayList<>(game.getLegalMoves(state));
            List<HexapawnMove> ranked = new ArrayList<>(game.rankMoves(state));
            Comparator<HexapawnMove> byLabel = Comparator.comparing(HexapawnMove::toString);
            legal.sort(byLabel);
            ranked.sort(byLabel);
            assertEquals(legal, ranked, game.serializeState(state));
        }
    }

    @Test
    void rankMovesPutsAWinningMoveFirst() {
        // b(ROWS-1) can step onto X's far row. a1-b2 is a capture, but it does not win.
        String nearFarRow = "b" + (HexapawnState.ROWS - 1);
        HexapawnState state = HexapawnPositions.of(Player.X, "a1 " + nearFarRow, "b2 d" + HexapawnState.ROWS);

        HexapawnMove first = game.rankMoves(state).get(0);

        HexapawnState after = game.applyMove(state, first);
        assertTrue(game.isTerminal(after) && game.getResult(after) == 1, "first ranked move was " + first);
    }

    // ---- The heuristic ----

    @Test
    void heuristicStaysInRangeAndDoesNotChangeTheState() {
        for (HexapawnState state : ReachableStates.within(game, new HexapawnState(), 6)) {
            if (game.isTerminal(state)) {
                continue;
            }
            String before = game.serializeState(state);
            int score = HexapawnHeuristics.evaluate(state);
            assertTrue(Math.abs(score) <= SearchScores.MAX_HEURISTIC, "score " + score + " at " + before);
            assertEquals(before, game.serializeState(state), "evaluate changed the state");
        }
    }

    // ---- Whole games ----

    @Test
    void randomGamesAreLegalAndEndInTime() {
        for (long seed = 1; seed <= 50; seed++) {
            RandomAi<HexapawnState, HexapawnMove> x = new RandomAi<>(game, seed);
            RandomAi<HexapawnState, HexapawnMove> o = new RandomAi<>(game, -seed);
            HexapawnState state = new HexapawnState();
            int moves = 0;
            while (!game.isTerminal(state)) {
                assertFalse(game.getLegalMoves(state).isEmpty(), "unfinished but no moves: " + state);
                HexapawnMove next = (game.getCurrentPlayer(state) == Player.X ? x : o).chooseMove(state);
                state = game.applyMove(state, next);
                moves++;
                assertTrue(moves <= HexapawnState.MAX_DEPTH, "game too long: " + state);
            }
            assertTrue(game.getLegalMoves(state).isEmpty(), "finished but has moves: " + state);
        }
    }

    @Test
    void searchPlaysAFullGameThroughTheKit() {
        AlphaBetaAi<HexapawnState, HexapawnMove> ai = new AlphaBetaAi<>(game, 3, HexapawnHeuristics.heuristic());
        HexapawnState state = new HexapawnState();
        while (!game.isTerminal(state)) {
            HexapawnMove next = ai.chooseMove(state);
            assertTrue(game.getLegalMoves(state).contains(next));
            state = game.applyMove(state, next);
        }
    }
}
