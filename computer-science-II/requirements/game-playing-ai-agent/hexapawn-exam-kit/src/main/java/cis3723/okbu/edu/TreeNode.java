package cis3723.okbu.edu;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A tree node containing a value, its parent, and its child nodes.
 */
public class TreeNode<T> {
    private final T value;
    private final TreeNode<T> parent;
    private final List<TreeNode<T>> children = new ArrayList<>();

    public TreeNode(T value) {
        this(value, null);
    }

    public TreeNode(T value, TreeNode<T> parent) {
        this.value = value;
        this.parent = parent;
    }

    public T getValue() {
        return value;
    }

    public TreeNode<T> getParent() {
        return parent;
    }

    public List<TreeNode<T>> getChildren() {
        return Collections.unmodifiableList(children);
    }

    public void addChild(TreeNode<T> child) {
        if (child == null) {
            throw new IllegalArgumentException("Child is required");
        }
        children.add(child);
    }
}