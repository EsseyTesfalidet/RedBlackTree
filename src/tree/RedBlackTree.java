package tree;

import java.util.NoSuchElementException;

/**
 * <p>
 * High level interface for a {@code RedBlackTree} component. It extends the
 * minimal kernel interface {@link RedBlackTreeKernel} by adding convenient read
 * only observers ({@link #root()}, {@link #height()}).strictly ascending order.
 * </p>
 * Time bounds assume an implementation whose height (h) satisfies
 * property h <= 2·log base 2 of(n + 1). All contracts follow the OSU Design by
 * Contract style with {@code @requires}, {@code @ensures}, {@code @updates},
 * and {@code @returns} tags.
 *
 * @param <T>
 *            key type stored in the tree (must be {@link Comparable} in the
 *            concrete implementation)
 * @author Essey Yohannes
 */
public interface RedBlackTree<T> extends RedBlackTreeKernel<T> {

    /* ---------- read-only helpers ---------- */

    /**
     * Return the label stored at the root node.
     *
     * @return the root key
     * @throws NoSuchElementException
     *             if {@code this.size() == 0}
     * @requires |this| != 0
     * @ensures result = key where key labels the root of #this && this = #this
     */
    T root();

    /**
     * Height of {@code this} (number of nodes on the longest root leaf path).
     * For a {@code RedBlackTree},
     * {@code height() <= 2·log base 2 of (|this| + 1)}.
     *
     * @return the height (0 == empty tree, 1 == single node,...)
     * @requires |this| != 0
     * @ensures result = h where h is maximum root leaf path length
     */
    int height();

}
