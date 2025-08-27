
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

import tree.RedBlackTree;

/**
 * JUnit test suite exercising both the generic observer logic defined in.
 *
 *
 * @author Essey Yohannes
 */
abstract class RedBlackTreeTest {

    /**
     * Factory for the implementation under test.
     *
     * @return new object
     */
    protected abstract RedBlackTree<Integer> constructorTest();

    // ---------------------------------------------------------------------
    // Helper to bulk insert keys and return the tree
    // ---------------------------------------------------------------------
    protected final RedBlackTree<Integer> build(Integer... keys) {
        RedBlackTree<Integer> t = this.constructorTest();
        for (Integer k : keys) {
            t.insert(k);
        }
        return t;
    }

    // ---------------------------------------------------------------------
    // Read only tests
    // ---------------------------------------------------------------------

    @Test
    public void heightTest() {
        RedBlackTree<Integer> t = this.build(42);
        assertEquals(1, t.height());
    }

    @Test
    public void containsPositiveNegative() {
        RedBlackTree<Integer> t = this.build(5, 2, 8);
        assertTrue(t.contains(2));
        assertFalse(t.contains(7));
    }

    @Test
    public void equals_and_hashCodeSameKeysDifferentOrder() {
        RedBlackTree<Integer> a = this.build(6, 2, 9, 1, 4);
        RedBlackTree<Integer> b = this.build(2, 4, 1, 9, 6);
        assertFalse(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void iteratorInOrder() {
        RedBlackTree<Integer> t = this.build(5, 2, 8, 1, 3, 7, 9);
        List<Integer> got = new ArrayList<>();
        for (int k : t) {
            got.add(k);
        }
        assertArrayEquals(new Integer[] { 1, 2, 3, 5, 7, 8, 9 },
                got.toArray(new Integer[0]));
    }

    // ---------------------------------------------------------------------
    // Mutator tests
    // ---------------------------------------------------------------------

    @Test
    public void insert_balancedColoursToString() {
        RedBlackTree<Integer> t = this.build(2, 1, 3, 5, 4, 10, 7);
        String expected = "compose(2{BLACK},"
                + "compose(1{BLACK},Empty_Tree{BLACK},Empty_Tree{BLACK}),"
                + "compose(4{RED},"
                + "compose(3{BLACK},Empty_Tree{BLACK},Empty_Tree{BLACK}),"
                + "compose(7{BLACK},"
                + "compose(5{RED},Empty_Tree{BLACK},Empty_Tree{BLACK}),"
                + "compose(10{RED},Empty_Tree{BLACK},Empty_Tree{BLACK}))))";
        assertEquals(expected, t.toString());
    }

    @Test
    public void removeRoot() {
        RedBlackTree<Integer> t = this.build(2, 1, 3, 5, 4, 10, 7);
        assertTrue(t.remove(2));
        String expected = "compose(3{BLACK},"
                + "compose(1{BLACK},Empty_Tree{BLACK},Empty_Tree{BLACK}),"
                + "compose(7{RED}," + "compose(4{BLACK},Empty_Tree{BLACK},"
                + "compose(5{RED},Empty_Tree{BLACK},Empty_Tree{BLACK})),"
                + "compose(10{BLACK},Empty_Tree{BLACK},Empty_Tree{BLACK})))";
        assertEquals(expected, t.toString());
    }

    @Test
    public void removeLeafReturnsFalseSecondTime() {
        RedBlackTree<Integer> t = this.build(5, 2, 8);
        assertTrue(t.remove(2));
        assertFalse(t.remove(2));
        assertEquals(2, t.size());
    }

    @Test
    public void transferFromSwapsTrees() {
        RedBlackTree<Integer> a = this.build(1, 2, 3);
        RedBlackTree<Integer> b = this.build(4, 5);
        a.transferFrom(b);
        assertEquals(2, a.size());
        assertEquals(0, b.size());
        assertTrue(a.contains(5));
    }

    @Test
    public void clearTest() {
        RedBlackTree<Integer> a = this.build(1, 2, 3);
        int b = a.size();
        assertEquals(3, b);
        a.clear();
        b = a.size();
        assertEquals(0, b);
    }

    @Test
    public void assemble_createsCorrectSizeAndColour() {

        RedBlackTree<Integer> left = this.constructorTest();
        RedBlackTree<Integer> right = this.constructorTest();
        RedBlackTree<Integer> root = this.constructorTest();
        root.assemble(10, left, right);
        assertEquals(1, root.size());
        assertEquals("{RED}", root.color()); // initial colour from assemble spec
    }

    @Test
    public void disassemble_returnsPartsAndEmptiesOriginal() {
        RedBlackTree<Integer> t = this.build(10, 5, 15);
        RedBlackTree<Integer> l = this.constructorTest();
        RedBlackTree<Integer> r = this.constructorTest();
        int rootLabel = t.disassemble(l, r);
        assertEquals(10, rootLabel);
        assertEquals(1, l.size());
        assertEquals(1, r.size());
        assertEquals(0, t.size());
        assertTrue(l.contains(5));
        assertTrue(r.contains(15));
    }
}
