
import tree.RedBlackTree;
import tree.RedBlackTree1;

/**
 * Customized JUnit test fixture for {@code RedBlackTree1} using default
 * constructor.
 */

public class RedBlackTree1Test extends RedBlackTreeTest {

    @Override
    protected final RedBlackTree<Integer> constructorTest() {

        return new RedBlackTree1<Integer>();
    }

}
