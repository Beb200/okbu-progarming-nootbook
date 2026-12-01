package cis3723.okbu.edu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class TreeNodeTest {
    @Test
    void storesValueParentAndChildren() {
        TreeNode<String> root = new TreeNode<>("root");
        TreeNode<String> child = new TreeNode<>("child", root);

        root.addChild(child);

        assertEquals("root", root.getValue());
        assertEquals(1, root.getChildren().size());
        assertEquals(child, root.getChildren().get(0));
        assertEquals(root, child.getParent());
    }

    @Test
    void childrenListCannotBeModifiedDirectly() {
        TreeNode<String> root = new TreeNode<>("root");

        assertThrows(UnsupportedOperationException.class,
                () -> root.getChildren().add(new TreeNode<>("child")));
    }
}