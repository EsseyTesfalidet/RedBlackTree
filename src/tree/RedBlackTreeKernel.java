package tree;

import components.standard.Standard;

/**
 *
 * <p>
 * Kernel (minimal) interface for a {@code RedBlackTree} component. It adds the
 * extra primitives required for pointers. based manipulation beyond those
 * already supplied by the {@link Standard} interface (e.g.{@code clear()},
 * {@code newInstance()}). High level convenience operations such as
 * {@code height()}, inorder iteration, or root replacement live in the richer
 * {@link RedBlackTree} interface.
 * </p>
 *
 * @param <T>
 *            key type stored in the tree (must be {@link Comparable} in the
 *            concrete implementation)
 */
public interface RedBlackTreeKernel<T> extends Standard<RedBlackTree<T>>, Iterable<T> {

    /**
     * Replace the entire state of {@code this} so that its new root label is
     * {@code root} and its left / right sub‑trees are {@code leftSub} and
     * {@code rightSub}, respectively.
     *
     * @param root
     *            new root label (non null)
     * @param leftSub
     *            new left sub tree (non null; distinct from {@code rightSub})
     * @param rightSub
     *            new right sub‑tree (non null; distinct from {@code leftSub})
     *
     * @updates this, leftSub, rightSub
     * @requires leftSub != null && rightSub != null ∧ root != null && leftSub
     *           != rightSub
     * @ensures this = root + leftSub + rightSub && leftSub = #leftSub &&
     *          rightSub = #rightSub
     */
    void assemble(T root, RedBlackTree<T> leftSub, RedBlackTree<T> rightSub);

    /**
     * Detach and return the current root label, moving the former left and
     * right sub trees into the supplied holders and leaving {@code this} empty.
     *
     * @param leftHolder
     *            receives the previous left sub tree (must be empty)
     * @param rightHolder
     *            receives the previous right sub tree (must be empty)
     *
     * @updates this, leftHolder, rightHolder
     * @requires leftHolder.size() = 0 && rightHolder.size() = 0
     * @returns the former root label
     * @return current root.
     * @ensures <pre>
     *            #this = ⟨result⟩ + leftHolder + rightHolder  &&  this == Empty_Tree
     *          </pre>
     */
    T disassemble(RedBlackTree<T> leftHolder, RedBlackTree<T> rightHolder);

    /**
     * Current number of internal nodes in {@code this}.
     *
     * @return |this|
     * @ensures result = |this| && this == #this
     */

    int size();

    /**
     * Color of the {@code root} node only.
     *
     * @return "{RED}" or "{BLACK}"
     * @ensures result is {"{RED}", "{BLACK}"} && this = #this
     */
    String color();

    /**
     * Insert {@code key} into {@code this}.
     *
     * @param key
     *            key to insert (non null)
     * @updates this
     * @requires key != null
     * @return true if key was absent and is now present
     * @ensures (result = |this| == |#this| + 1 && key is in this) && (!result =
     *          this == #this).
     */
    boolean insert(T key);

    /**
     * Remove {@code key} from {@code this} if it is present.
     *
     * @param key
     *            key to remove (non null)
     * @updates this
     * @requires key != null
     * @return true if key was present and is now absent
     * @ensures (result = |this| == |#this| − 1 && key is not in this) &&
     *          (!result ⇒ this = #this)
     *
     */
    boolean remove(T key);

    /**
     * searching if a key exists in this{@code RedBlackTree}.
     *
     * @requires key is not null
     * @return true if key is in #this.
     * @ensures this = #this
     * @param key
     */
    boolean contains(T key); // search

}
