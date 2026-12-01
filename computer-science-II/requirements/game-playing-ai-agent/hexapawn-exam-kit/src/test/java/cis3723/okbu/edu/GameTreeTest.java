package cis3723.okbu.edu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import cis3723.okbu.edu.LineGame.LineState;

class GameTreeTest {
    private final LineGame game = new LineGame();
    private final GameTree<LineState, Integer> tree = new GameTree<>(game);

    @Test
    void rootHasOneChildPerLegalMoveWithParentLinks() {
        TreeNode<LineState> root = new TreeNode<>(game.start());

        List<TreeNode<LineState>> children = tree.generateChildren(root);

        assertEquals(7, children.size());
        assertEquals(7, new HashSet<>(children.stream().map(TreeNode::getValue).toList()).size());
        for (int move = 0; move < 7; move++) {
            TreeNode<LineState> child = children.get(move);
            assertSame(root, child.getParent());
            assertEquals(game.applyMove(root.getValue(), move), child.getValue());
        }
    }

    @Test
    void expandingTwiceDoesNotDuplicateChildren() {
        TreeNode<LineState> root = new TreeNode<>(game.start());

        tree.generateChildren(root);
        tree.generateChildren(root);

        assertEquals(7, root.getChildren().size());
    }

    @Test
    void terminalStateHasNoChildren() {
        LineState won = game.deserializeState("XXXOO--:O");

        assertTrue(tree.generateChildren(new TreeNode<>(won)).isEmpty());
    }

    @ParameterizedTest
    @CsvSource({"0, 1", "1, 8", "2, 50", "3, 260", "4, 1100", "5, 3620"})
    void countsNodesToDepth(int depth, long expected) {
        // Nobody can win before move 5, so this is 1 + 7 + 7*6 + 7*6*5 + ...
        assertEquals(expected, tree.countNodes(new TreeNode<>(game.start()), depth));
    }

    @Test
    void fullGameTreeMatchesADirectCount() {
        assertEquals(countDirectly(game.start()), tree.countNodes(new TreeNode<>(game.start()), 7));
    }

    @Test
    void breadthFirstFindsEveryStateAfterTwoMoves() {
        List<LineState> states = tree.statesAtDepth(new TreeNode<>(game.start()), 2);

        assertEquals(42, states.size());
        assertEquals(42, new HashSet<>(states).size());
        assertEquals("XO-----:X", game.serializeState(states.get(0)));
        assertEquals("-----OX:X", game.serializeState(states.get(41)));
    }

    @Test
    void depthZeroIsJustTheRoot() {
        LineState start = game.start();

        assertEquals(List.of(start), tree.statesAtDepth(new TreeNode<>(start), 0));
    }

    @Test
    void depthFirstFindsLeftmostTerminalState() {
        TreeNode<LineState> terminal = tree.findFirstTerminal(new TreeNode<>(game.start()));

        // X 1, O 2, X 3, ... fills the line with no three in a row: a draw.
        assertNotNull(terminal);
        assertEquals("XOXOXOX:O", game.serializeState(terminal.getValue()));
        assertEquals(0, game.getResult(terminal.getValue()));
    }

    /** Counts the game tree without GameTree, straight from the interface. */
    private long countDirectly(LineState state) {
        long count = 1;
        for (int move : game.getLegalMoves(state)) {
            count += countDirectly(game.applyMove(state, move));
        }
        return count;
    }
}
