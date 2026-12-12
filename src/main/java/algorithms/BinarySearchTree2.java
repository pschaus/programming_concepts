package algorithms;

import java.util.function.Consumer;

/**
 * A binary-search tree is a data structure to represent a set of integers (no duplicate).
 * Each node contains a value and has at most two children.
 * All values in the left subtree of a node are less than the node's value,
 * and all values in the right subtree are greater than the node's value.
 * The add operation is already implemented for you but the class is incomplete.
 * You must implement the methods marked as "TODO" that is:
 * - contains
 * - inOrderTraversal
 * - min
 * - height
 * You can modify the code given in the class (add member variables, add methods, change the code of methods, etc),
 * but you must not remove the existing member variable and you must not change the methods signatures.
 *
 * Hints:
 * - Read the unit tests to understand the expected behavior of each method and debug your code.
 * - You will likely want to add additional methods.
 * - Check out the provided "add()" method and the associated "addRecursive()" method,
 *   as they will help you see how the missing methods can be implemented.
 */
class BinarySearchTree2 {

    private Node root; // Root of the binary search tree

    // Feel free to add additional member variables if necessary

    // Node in the binary search tree
    private class Node {
        public int val;
        public Node left;
        public Node right;

        public Node(int val) {
            this.val = val;
        }
    }

    // Add a value to the tree. This method has no effect if the value is already contained.
    public void add(int val) {
        root = addRecursive(root, val);
    }

    private Node addRecursive(Node current, int val) {
        if (current == null) {
            return new Node(val);
        } else {
            if (val < current.val) {
                current.left = addRecursive(current.left, val);
            } else if (val > current.val) {
                current.right = addRecursive(current.right, val);
            }
            return current;
        }
    }

    // Check if the tree contains a specific value.
    // Should be in O(h) where h is the height of the tree.
    public boolean contains(int val) {
        // TODO
        // STUDENT return false;
        // BEGIN STRIP
        return containsRecursive(root, val);
        // END STRIP
    }

    // BEGIN STRIP
    private boolean containsRecursive(Node current, int val) {
        if (current == null) {
            return false;
        }
        if (val == current.val) {
            return true;
        }
        return val < current.val
                ? containsRecursive(current.left, val)
                : containsRecursive(current.right, val);
    }
    // END STRIP

    // Perform in-order traversal of the tree, applying the given consumer to each value.
    // Remind that the in-order traversal is to visit the left subtree, then the node, then the right subtree.
    // Given the properties of the binary search tree, this will visit the values in increasing value order.
    // Should be in Theta(n), where n is the number of elements in the tree.
    public void inOrderTraversal(Consumer<Integer> consumer) {
        // TODO
        // BEGIN STRIP
        inOrderTraversalRecursive(root, consumer);
        // END STRIP
    }

    // BEGIN STRIP
    private void inOrderTraversalRecursive(Node node, Consumer<Integer> consumer) {
        if (node != null) {
            inOrderTraversalRecursive(node.left, consumer);
            consumer.accept(node.val);
            inOrderTraversalRecursive(node.right, consumer);
        }
    }
    // END STRIP

    // Find the minimum value in the tree (which is contained in the left-most node).
    // Throws a RuntimeException if the tree is empty.
    // Should be in O(h) where h is the height of the tree.
    public int min() {
        // TODO
        // STUDENT return -1;
        // BEGIN STRIP
        if (root == null) {
            throw new RuntimeException("Tree is empty");
        }
        Node current = root;
        while (current.left != null) {
            current = current.left;
        }
        return current.val;
        // END STRIP
    }

    // Compute the height of the tree:
    // - Height of an empty tree is -1,
    // - Height of a tree with one node is 0,
    // - Height of a tree is the maximum height of its subtrees plus one.
    // Should be in O(n) where n is the number of elements in the tree.
    public int height() {
        // TODO
        // STUDENT return -1;
        // BEGIN STRIP
        return heightRecursive(root);
        // END STRIP
    }

    // BEGIN STRIP
    private int heightRecursive(Node node) {
        if (node == null) {
            return -1; // height of empty tree is -1
        }
        int leftHeight = heightRecursive(node.left);
        int rightHeight = heightRecursive(node.right);
        return Math.max(leftHeight, rightHeight) + 1;
    }
    // END STRIP
}
