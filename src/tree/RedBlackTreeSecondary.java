package tree;

import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * <p>
 * High level Abstract class for a {@code RedBlackTree} component. It extends
 * the minimal RedBlackTree interface {@link RedBlackTree} by implementing
 * convenient methods ({@link #root()}, {@link #height()})plus methods inherited
 * from Object(@code Object).strictly ascending order.
 * </p>
 *
 * @param <T>
 *            key type stored in the tree (must be {@link Comparable} in the
 *            concrete implementation)
 *
 * @author Essey Yohannes
 */
public abstract class RedBlackTreeSecondary<T> implements RedBlackTree<T> {
    /**
     *
     */
    public RedBlackTreeSecondary() {

    }

    @Override
    @SuppressWarnings("unchecked")
    public final boolean equals(Object object) {
        if (object == this) {
            return true;
        } else if (object == null) {
            return false;
        } else if (!(object instanceof RedBlackTree)) {
            return false;
        } else {
            RedBlackTree<T> var9 = (RedBlackTree<T>) object;
            if (this.size() != var9.size()) {
                return false;
            } else if (this.height() != var9.height()) {
                return false;
            } else if (this.size() == 0) {
                return true;
            } else {
                RedBlackTree<T> var2 = this.newInstance();
                RedBlackTree<T> var3 = this.newInstance();
                T var4 = this.disassemble(var2, var3);
                RedBlackTree<T> var5 = var9.newInstance();
                RedBlackTree<T> var6 = var9.newInstance();
                T var7 = var9.disassemble(var5, var6);
                boolean var8 = var4.equals(var7) && var2.equals(var5)
                        && var3.equals(var6);
                this.assemble(var4, var2, var3);
                var9.assemble(var7, var5, var6);
                return var8;
            }
        }
    }

    @Override
    public final int hashCode() {
        int var1 = 0;
        int var2 = 0;

        Object var4;
        for (Iterator<T> var3 = this.iterator(); var2 < 2
                && var3.hasNext(); var1 = var1 * 37 + 17 * var4.hashCode()) {
            ++var2;
            var4 = var3.next();
        }

        return var1;
    }

    //----------------------------------------------------------------------

    @Override
    public String toString() {
        if (this.size() == 0) {
            return "Empty_Tree{BLACK}"; // all external leaves are black
        }
        // Capture root colour before disassembly (O(1))
        String rootCol = this.color();

        RedBlackTree<T> left = this.newInstance();
        RedBlackTree<T> right = this.newInstance();
        T rootLabel = this.disassemble(left, right);

        StringBuilder sb = new StringBuilder();
        sb.append("compose(").append(rootLabel).append(rootCol).append(',')
                .append(left.toString()).append(',').append(right.toString()).append(')');

        this.assemble(rootLabel, left, right); // restore
        return sb.toString();
    }

    @Override
    public final T root() {
        if (this.size() == 0) {
            throw new NoSuchElementException("root of an empty tree");
        }
        RedBlackTree<T> l = this.newInstance();
        RedBlackTree<T> r = this.newInstance();
        T rootLabel = this.disassemble(l, r);
        this.assemble(rootLabel, l, r); // restore
        return rootLabel;
    }

    @Override
    public final int height() {
        if (this.size() == 0) {
            return 0;
        }

        RedBlackTree<T> l = this.newInstance();
        RedBlackTree<T> r = this.newInstance();
        T root = this.disassemble(l, r);

        int h = 1 + Math.max(l.height(), r.height());
        this.assemble(root, l, r);
        return h;
    }

}
