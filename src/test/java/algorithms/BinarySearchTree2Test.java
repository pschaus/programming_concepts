package algorithms;

import static org.junit.jupiter.api.Assertions.*;
import org.javagrader.Grade;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.*;

@Grade
class BinarySearchTree2Test {

    @Test
    @Grade(value = 1, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    public void testContains() {
        BinarySearchTree2 bst = new BinarySearchTree2();

        // 1. Test empty tree
        assertFalse(bst.contains(10), "Empty tree should not contain any value");

        // 2. Add root and test
        bst.add(10);
        assertTrue(bst.contains(10), "Tree should contain the root value");
        assertFalse(bst.contains(5), "Tree should not contain value not added");

        // 3. Add children and test
        bst.add(5);
        bst.add(15);

        assertTrue(bst.contains(5), "Tree should contain left child");
        assertTrue(bst.contains(15), "Tree should contain right child");
        assertFalse(bst.contains(20), "Tree should not contain missing values");

        // 4. Add more nodes and test
        bst.add(3);
        bst.add(7);
        bst.add(12);
        bst.add(18);

        // The tree now looks like:
        //         10
        //        /  \
        //       5    15
        //      / \   / \
        //     3   7 12 18

        assertTrue(bst.contains(3), "Tree should contain left-left child");
        assertTrue(bst.contains(7), "Tree should contain left-right child");
        assertTrue(bst.contains(12), "Tree should contain right-left child");
        assertTrue(bst.contains(18), "Tree should contain right-right child");
        assertFalse(bst.contains(8), "Tree should not contain missing values");
    }

    @Test
    @Grade(value = 1, cpuTimeout = 1, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    public void testHeight() {
        BinarySearchTree2 bst = new BinarySearchTree2();

        // 1. Empty tree height is -1
        assertEquals(-1, bst.height(), "Height of empty tree should be -1");

        // 2. Single node height is 0
        bst.add(10);
        assertEquals(0, bst.height(), "Height of single node tree should be 0");

        // 3. Balanced height
        bst.add(5);
        assertEquals(1, bst.height());

        bst.add(15);
        assertEquals(1, bst.height());

        // 4. Increase depth
        bst.add(2);
        assertEquals(2, bst.height());

        bst.add(1);
        bst.add(12);

        // The tree now looks like:
        //         10
        //        /  \
        //       5    15
        //      /    /
        //     2    12
        //    /
        //   1

        assertEquals(3, bst.height());

    }

    @Test
    @Grade(value = 1, cpuTimeout = 1, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    public void testMin() {
        BinarySearchTree2 bst = new BinarySearchTree2();

        // Test exception on empty tree
        assertThrows(RuntimeException.class, () -> bst.min(), "Min on empty tree should throw exception");

        bst.add(10);
        assertEquals(10, bst.min());

        bst.add(5);
        assertEquals(5, bst.min());

        bst.add(15); // Already there, should not change min
        assertEquals(5, bst.min());

        bst.add(2);
        assertEquals(2, bst.min());
    }

    @Test
    @Grade(value = 1, cpuTimeout = 1, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    public void testMinException() {
        BinarySearchTree2 bst = new BinarySearchTree2();

        // Test exception on empty tree
        assertThrows(RuntimeException.class, () -> bst.min(), "Min on empty tree should throw exception");

        bst.add(10);
        assertEquals(10, bst.min());
    }

    @Test
    @Grade(value = 1, cpuTimeout = 1, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    public void testInorderTraversal() {
        BinarySearchTree2 bst = new BinarySearchTree2();
        List<Integer> result = new ArrayList<>();

        // Traversal of empty tree
        bst.inOrderTraversal(result::add);
        assertTrue(result.isEmpty());

        int[] input = {50, 30, 20, 40, 70, 60, 80};
        for (int val : input) {
            bst.add(val);
        }

        // The tree looks like:
        //         50
        //        /  \
        //       30   70
        //      / \   / \
        //     20 40 60 80

        // Capture traversal, each visited value is added to result list
        bst.inOrderTraversal(result::add);
        // In-order traversal should yield sorted order
        List<Integer> expected = new ArrayList<>();
        for(int i : input) expected.add(i);
        Collections.sort(expected);

        assertEquals(expected, result, "In-order traversal should produce a sorted list of elements");
    }

    // Test time complexity of Inorder
    @Test
    @Grade(value = 1, cpuTimeout = 1, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    public void testComplexityInorder() {
        int n = 100_000;
        BinarySearchTree2 bst = new BinarySearchTree2();
        Deque<int[]> stack = new ArrayDeque<>();
        stack.push(new int[]{1, n});
        while (!stack.isEmpty()) {
            int[] range = stack.pop();
            int low = range[0];
            int high = range[1];
            if (low > high) continue;
            int mid = low + (high - low) / 2;
            bst.add(mid);
            stack.push(new int[]{mid + 1, high});
            stack.push(new int[]{low, mid - 1});
        }
        int[] counter = {1};
        int[] tatCalls = {0};
        bst.inOrderTraversal(i -> {
            assertEquals(counter[0]++, i);
            tatCalls[0]++;
        });
        assertEquals(tatCalls[0], n, "In-order traversal should be Theta(n)");
    }


    // Test time complexity of height method
    @Test
    @Grade(value = 1, cpuTimeout = 1, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    public void testComplexityHeight() {
        int height = 10;
        int n = 1 << height;
        BinarySearchTree2 bst = new BinarySearchTree2();
        Deque<int[]> stack = new ArrayDeque<>();
        stack.push(new int[]{1, n});
        while (!stack.isEmpty()) {
            int[] range = stack.pop();
            int low = range[0];
            int high = range[1];
            if (low > high) continue;
            int mid = low + (high - low) / 2;
            bst.add(mid);
            stack.push(new int[]{mid + 1, high});
            stack.push(new int[]{low, mid - 1});
        }
        assertEquals(height, bst.height(), "Height should be in Theta(n)");
    }


    // Test time complexity of contains method
    @Test
    @Grade(value = 1, cpuTimeout = 1, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    public void testComplexityContains() {
        int height = 10;
        int n = 1 << height;
        BinarySearchTree2 bst = new BinarySearchTree2();
        Deque<int[]> stack = new ArrayDeque<>();
        stack.push(new int[]{1, n});
        while (!stack.isEmpty()) {
            int[] range = stack.pop();
            int low = range[0];
            int high = range[1];
            if (low > high) continue;
            int mid = low + (high - low) / 2;
            bst.add(mid);
            stack.push(new int[]{mid + 1, high});
            stack.push(new int[]{low, mid - 1});
        }
        for (int i = 1; i <= n; i++) {
            assertTrue(bst.contains(i), "Contains should be O(h) and find all inserted elements");
        }
        for (int i = n + 1; i <= n + 1000; i++) {
            assertFalse(bst.contains(i), "Contains should be O(h) and not find missing elements");
        }
    }


    // Test time complexity of min method
    @Test
    @Grade(value = 1, cpuTimeout = 1, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    public void testComplexityMin() {
        int height = 10;
        int n = 1 << height;
        BinarySearchTree2 bst = new BinarySearchTree2();
        Deque<int[]> stack = new ArrayDeque<>();
        stack.push(new int[]{1, n});
        int expectedMin = Integer.MAX_VALUE;
        while (!stack.isEmpty()) {
            int[] range = stack.pop();
            int low = range[0];
            int high = range[1];
            if (low > high) continue;
            int mid = low + (high - low) / 2;
            bst.add(mid);
            expectedMin = Math.min(expectedMin, mid);
            assertEquals(expectedMin, bst.min(), "Minimum should be O(h)");
            stack.push(new int[]{mid + 1, high});
            stack.push(new int[]{low, mid - 1});
        }
    }
}
