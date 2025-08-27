package tree;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * Pointer node implementation of a {@code RedBlackTree} that satisfies the OSU
 * Standard : Kernel : Secondary component hierarchy. All public operations are
 * specified with OSU Design by Contract annotations
 * (@requires, @ensures, @updates, @returns).
 *
 * @convention nil.left = nil.right = nil.parent = nil && !nil.red root != null
 *             && nil != null root.parent = nil and Every pointer field of every
 *             node is non null (points to a Node)
 *
 *             Binary search tree property: (for each node x) && ( key k in
 *             leftSubtree(x)) k <= x.key && (key k in rightSubtree(x)) x.key <
 *             k Red–black invariants: Each node is red or black. The root is
 *             black. nil is black. No red node has a red child. For every node,
 *             all root nil paths contain the same number of black nodes (black
 *             height).
 *
 *
 * @performance <pre>
 *   Operation          Worst case time  |   Notes
 *   ---------------------------------------------------------------
 *   size(), color()    O(1)             | size, root color
 *   clear()            O(1)             | pointer reset only
 *   insert(k)          O(log n)         | tree height <= 2·log base 2 to(n+1)
 *   remove(k)          O(log n)         | symmetrical to insert
 *   contains(k)        O(log n)         | direct BST search (this class)
 *   iterator()         O(h) setup       | h = log n ; each next() is O(1)
 *   toString()         O(n)             | full traversal for diagnostics
 *   </pre>
 *
 * @correspondence <pre>
 *   this multiset of keys obtained by an inorder traversal of the concrete
 *   structure (duplicates permitted).The mathematical value contains exactly
 *   one occurrence of each key for every internal (!= nil) node whose key field
 *   equals that value.
 *   </pre>
 *
 * @param <T>
 *            key type (must implement {@link Comparable})
 *            ----------------------------------
 * @author Essey Yohannes CSE 2331
 *
 */
public final class RedBlackTree1<T extends Comparable<? super T>>
        extends RedBlackTreeSecondary<T> {

    /*
     * =====================================================================
     * local Node definition + fields
     * =====================================================================
     */
    /**
     * Mutable node; never store {@code null} pointers.
     *
     * @param <E>
     */
    private static final class Node<E> {
        /**
         * data value of the node.
         */
        private E key;
        /**
         * color of the Node.
         */
        private boolean red; // true = RED, false = BLACK
        /**
         * left,right and parent nodes.
         */
        private Node<E> left, right, parent;

        /**
         * Node Constructor.
         *
         * @param key
         * @param red
         * @param nil
         */
        Node(E key, boolean red, Node<E> nil) {
            this.key = key;
            this.red = red;

            this.left = nil;
            this.right = nil;
            this.parent = nil;

        }

        //Optional
        @Override
        public String toString() {
            String color = "{Black}";

            if (this.red) {
                color = "Red";
            }
            return this.key + color;
        }

    }

    /*
     * ========================================================================
     * Tree representation
     * ====================================================================
     */

    /**
     * dummy node.
     */
    private final Node<T> nil = new Node<>(null, false, null); // sentinel
    /**
     * root node.
     */
    private Node<T> root = this.nil;
    /**
     * size of the tree.
     *
     */
    private int size = 0;

    /** Construct an empty {@code RedBlackTree}. */
    public RedBlackTree1() {
        this.nil.left = this.nil;
        this.nil.right = this.nil;
        this.nil.parent = this.nil;

    }

    /*
     * =====================================================================
     * Diagnostics (toString)
     * =====================================================================
     */

    @Override
    public String toString() {
        return this.subtreeToString(this.root);
    }

    /**
     * Recursively build compose(key{COL}, left, right) strings. External leaves
     * are printed as Empty_Tree{BLACK}.
     *
     * @param n
     * @return the two string representation f the tree.
     */
    private String subtreeToString(Node<T> n) {
        if (n == this.nil) {
            return "Empty_Tree" + this.color();
        }
        String color = "{BLACK}";
        if (n.red) {
            color = "{RED}";
        }

        String keyWithColour = n.key + color;
        return "compose(" + keyWithColour + "," + this.subtreeToString(n.left) + ","
                + this.subtreeToString(n.right) + ")";
    }

    /*
     * =====================================================================
     * Kernel primitives transferFrom, assemble, disassemble are in O(1)
     * =====================================================================
     */

    @Override
    public void clear() {
        this.root = this.nil;
        this.size = 0;
    }

    @Override
    public RedBlackTree<T> newInstance() {
        return new RedBlackTree1<>();
    }

    @Override
    public int size() {
        return this.size;
    }

    @Override
    public String color() {
        String x = "{RED}";

        if (!this.root.red) {
            x = "{BLACK}";
        }
        return x;
    }

    /**
     * Move all links from {@code src} into {@code this}; leave {@code src}
     * empty.
     */
    @Override
    public void transferFrom(RedBlackTree<T> src) {
        RedBlackTree1<T> s = (RedBlackTree1<T>) src;

        this.root = s.root;
        this.size = s.size;
        s.root = this.nil;
        s.size = 0;
        src.clear();
    }

    @Override
    public void assemble(T key, RedBlackTree<T> left, RedBlackTree<T> right) {
        Objects.requireNonNull(key);

        RedBlackTree1<T> leftClone = (RedBlackTree1<T>) left;
        RedBlackTree1<T> rightClone = (RedBlackTree1<T>) right;

        Node<T> n = new Node<>(key, true, this.nil);
        n.left = leftClone.root;
        if (n.left != this.nil) {
            n.left.parent = n;
        }
        n.right = rightClone.root;
        if (n.right != this.nil) {
            n.right.parent = n;
        }
        this.root = n;
        this.size = 1 + leftClone.size + rightClone.size;
    }

    @Override
    public T disassemble(RedBlackTree<T> left, RedBlackTree<T> right) {
        if (this.size == 0) {
            throw new IllegalStateException("empty tree");
        }

        RedBlackTree1<T> leftClone = (RedBlackTree1<T>) left;
        RedBlackTree1<T> rightClone = (RedBlackTree1<T>) right;

        leftClone.root = this.root.left;
        leftClone.size = this.subtreeSize(leftClone.root);

        rightClone.root = this.root.right;
        rightClone.size = this.subtreeSize(rightClone.root);

        if (leftClone.root != this.nil) {
            leftClone.root.parent = leftClone.nil;
        }
        if (rightClone.root != this.nil) {
            rightClone.root.parent = rightClone.nil;
        }

        T key = this.root.key;
        this.clear();
        return key;
    }

    /**
     * return the subtree size.
     *
     * @performance O(s)
     * @param n
     * @return size of subtree rooted at {@code n}.
     */

    private int subtreeSize(Node<T> n) {

        if (n.key == this.nil.key) {
            return 0;
        }
        int count = 1 + this.subtreeSize(n.left) + this.subtreeSize(n.right);

        return count;
    }

    /*
     * =======================================================================
     * Balanced insert / remove (algorithms)
     * =====================================================================
     */

    /*
     * ======================================================================
     * Insertion - O(log n)
     * ====================================================================
     */

    /* ---- insert ---- */
    @Override
    public boolean insert(T key) {

        Node<T> y = this.nil;
        Node<T> x = this.root;

        //RBlocateParent
        while (x != this.nil) {
            y = x;
            int compair = key.compareTo(x.key);

            if (compair <= 0) {
                x = x.left;
            } else {
                x = x.right;
            }

        }

        Node<T> z = new Node<>(key, true, this.nil);
        z.parent = y;
        if (y == this.nil) {
            this.root = z;
        } else if (key.compareTo(y.key) < 0) {
            y.left = z;
        } else {
            y.right = z;
        }
        this.insertFixup(z);
        ++this.size;
        return true;
    }

    /**
     * Return the sibling of {@code x} (may be {@link #nil}).
     *
     * @requires x.parent ≠ nil
     * @ensures result = (x is left child ? parent.right : parent.left)*
     * @param x
     * @return sibling.
     */
    private Node<T> sibling(Node<T> x) {
        if (x.parent == this.nil) {
            System.out.print("error “Root has no siblings.");
        }
        Node<T> p = x.parent;
        if (p.left == x) {
            return (p.right);
        } else {
            return (p.left);
        }
    }

    /**
     * Restore invariants after inserting red node {@code z}. *
     *
     * @param z
     */
    private void insertFixup(Node<T> z) {
        while (z.parent.red) {
            if (z.parent == z.parent.parent.left) {
                Node<T> y = this.sibling(z.parent); // Uncle
                if (y.red) {
                    // Case I
                    z.parent.red = false;
                    y.red = false;
                    z.parent.parent.red = true;
                    z = z.parent.parent;
                } else {
                    if (z == z.parent.right) {
                        // Case II
                        z = z.parent;
                        this.leftRotate(z);
                    }
                    // Case III
                    z.parent.red = false;
                    z.parent.parent.red = true;
                    this.rightRotate(z.parent.parent);
                }
            } else {
                // Mirror image of above
                Node<T> y = this.sibling(z.parent); // Uncle
                if (y.red) {
                    // Case I (mirror)
                    z.parent.red = false;
                    y.red = false;
                    z.parent.parent.red = true;
                    z = z.parent.parent;
                } else {
                    if (z == z.parent.left) {
                        // Case II (mirror)
                        z = z.parent;
                        this.rightRotate(z);
                    }
                    // Case III (mirror)
                    z.parent.red = false;
                    z.parent.parent.red = true;
                    this.leftRotate(z.parent.parent);
                }
            }
        }
        this.root.red = false; // Always ensure root is black
    }

    /*
     * ====================================================================== 6.
     * Deletion - (O(log n))
     * ====================================================================
     */
    @Override
    public boolean remove(T key) {
        Node<T> z = this.searchNode(key);
        if (z == this.nil) {
            return false;
        }

        Node<T> y = z;
        boolean yOriginalRed = y.red;
        Node<T> x;

        if (z.left == this.nil) {
            x = z.right;
            this.transplant(z, z.right);
        } else if (z.right == this.nil) {
            x = z.left;
            this.transplant(z, z.left);
        } else {
            y = this.minimum(z.right);
            yOriginalRed = y.red;
            x = y.right;
            if (y.parent == z) {
                x.parent = y;
            } else {
                this.transplant(y, y.right);
                y.right = z.right;
                y.right.parent = y;
            }
            this.transplant(z, y);
            y.left = z.left;
            y.left.parent = y;
            y.red = z.red;
        }
        if (!yOriginalRed) {
            this.removeFixup(x);
        }
        --this.size;
        return true;
    }

    /**
     * Restore invariants after deleting a black node.
     *
     * @param x
     */
    /**
     * @param x
     */
    /**
     * @param x
     */
    private void removeFixup(Node<T> x) {
        while (x != this.root && !x.red) {
            if (x == x.parent.left) {
                Node<T> w = x.parent.right;
                if (w.red) { // Case 1
                    w.red = false;
                    x.parent.red = true;
                    this.leftRotate(x.parent);
                    w = x.parent.right;
                }
                if (!w.left.red && !w.right.red) { // Case 2
                    w.red = true;
                    x = x.parent;
                } else {
                    if (!w.right.red) { // Case 3
                        w.left.red = false;
                        w.red = true;
                        this.rightRotate(w);
                        w = x.parent.right;
                    }
                    w.red = x.parent.red; // Case 4
                    x.parent.red = false;
                    w.right.red = false;
                    this.leftRotate(x.parent);
                    x = this.root;
                }
            } else { // mirror
                Node<T> w = x.parent.left;
                if (w.red) {
                    w.red = false;
                    x.parent.red = true;
                    this.rightRotate(x.parent);
                    w = x.parent.left;
                }
                if (!w.right.red && !w.left.red) {
                    w.red = true;
                    x = x.parent;
                } else {
                    if (!w.left.red) {
                        w.right.red = false;
                        w.red = true;
                        this.leftRotate(w);
                        w = x.parent.left;
                    }
                    w.red = x.parent.red;
                    x.parent.red = false;
                    w.left.red = false;
                    this.rightRotate(x.parent);
                    x = this.root;
                }
            }
        }
        x.red = false;
    }

    @Override
    public boolean contains(T key) {
        return this.searchNode(key) != this.nil;

    }

    /*
     * ===================================================================== 4.
     * Helper routines
     * =====================================================================
     */

    /**
     * Binary‑search for {@code key}.
     *
     * @returns node containing key, or {@link #nil} if absent
     * @performance O(log n)
     * @param key
     * @return Node
     */
    private Node<T> searchNode(T key) {
        Node<T> x = this.root;
        while (x != this.nil) {
            int cmp = key.compareTo(x.key);
            if (cmp == 0) {
                return x;
            }
            if (cmp < 0) {
                x = x.left; // go left when key is smaller
            } else {
                x = x.right; //go right (cmp > 0 because cmp == 0 handled earlier)
            }

        }
        return this.nil;
    }

    /**
     * Smallest key in subtree rooted at {@code n}.
     *
     * @requires n ≠ nil
     * @ensures result.key is minimum among keys in subtree
     * @param n
     * @return find and return leave node
     */
    private Node<T> minimum(Node<T> n) {
        while (n.left != this.nil) {
            n = n.left;
        }
        return n;
    }

    /**
     * Replace subtree {@code u} with subtree {@code v}.
     *
     * @updates this
     * @requires u != nil && v != null (may be nil)
     * @ensures BST links adjusted so that parent(u) now refers to v
     * @param u
     * @param v
     */
    private void transplant(Node<T> u, Node<T> v) {
        if (u.parent == this.nil) {
            this.root = v;
        } else if (u == u.parent.left) {
            u.parent.left = v;
        } else {
            u.parent.right = v;
        }
        v.parent = u.parent;
    }

    /**
     * Classic left rotation about {@code x}.
     *
     * @updates this
     * @requires x.right is not nil
     * @ensures subtree rooted at x is rotated left one edge
     * @param x
     */
    private void leftRotate(Node<T> x) {
        Node<T> y = x.right;
        x.right = y.left;
        if (y.left != this.nil) {
            y.left.parent = x;
        }
        y.parent = x.parent;
        if (x.parent == this.nil) {
            this.root = y;
        } else if (x == x.parent.left) {
            x.parent.left = y;
        } else {
            x.parent.right = y;
        }
        y.left = x;
        x.parent = y;
    }

    /**
     * Right rotation about {@code Node<T>} mirroring (left rotation).
     *
     * @param y
     */
    private void rightRotate(Node<T> y) {
        Node<T> x = y.left;
        y.left = x.right;
        if (x.right != this.nil) {
            x.right.parent = y;
        }
        x.parent = y.parent;
        if (y.parent == this.nil) {
            this.root = x;
        } else if (y == y.parent.right) {
            y.parent.right = x;
        } else {
            y.parent.left = x;
        }
        x.right = y;
        y.parent = x;
    }

    /*
     * ===================================================================== 5.
     * Fast in-order iterator (pointer version)
     * =====================================================================
     */
    @Override
    public Iterator<T> iterator() {
        return new Iterator<>() {
            private final Deque<Node<T>> stack = new ArrayDeque<>();
            {
                this.pushLeft(RedBlackTree1.this.root);
            }

            /**
             * Push the path of left children starting at {@code n}.
             *
             * @updates stack
             * @performance O(h) across whole iteration
             * @param n
             */
            private void pushLeft(Node<T> n) {
                while (n != RedBlackTree1.this.nil) {
                    this.stack.push(n);
                    n = n.left;
                }
            }

            @Override
            public boolean hasNext() {
                return !this.stack.isEmpty();
            }

            @Override
            public T next() {
                if (!this.hasNext()) {
                    throw new NoSuchElementException();
                }
                Node<T> n = this.stack.pop();
                this.pushLeft(n.right);
                return n.key;
            }
        };
    }
}
