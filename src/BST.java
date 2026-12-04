// The BST from the lectures, rewritten so that the key can be any Comparable type.
// Keys are compared only with compareTo. The number of keys is kept in a field,
// so size() is O(1).
public class BST<K extends Comparable<K>, T> implements IBST<K, T> {
    private BSTNode<K, T> root;
    private BSTNode<K, T> current;
    private int count; // number of keys in the tree

    public BST() {
        root = current = null;
        count = 0;
    }

    // O(1)
    public boolean empty() {
        return root == null;
    }

    // O(1): count is updated by insert and removeKey.
    public int size() {
        return count;
    }

    // Walks down from the root. If the key is found, current moves to its node.
    // If it is not found, current does not change. O(h)
    public boolean findKey(K key) {
        BSTNode<K, T> p = root;
        while (p != null) {
            int c = key.compareTo(p.key);
            if (c == 0) {
                current = p;
                return true;
            }
            if (c < 0)
                p = p.left;
            else
                p = p.right;
        }
        return false;
    }

    // Data of the current node (after a successful findKey or insert).
    public T retrieve() {
        return current.data;
    }

    // Finds where the key should go (keeping the parent), then links the new node there.
    // Returns false if the key is already in the tree. O(h)
    public boolean insert(K key, T data) {
        if (root == null) {
            current = root = new BSTNode<K, T>(key, data);
            count++;
            return true;
        }
        BSTNode<K, T> p = root, parent = null;
        int c = 0;
        while (p != null) {
            c = key.compareTo(p.key);
            if (c == 0)
                return false; // duplicate key: no change
            parent = p;
            p = (c < 0) ? p.left : p.right;
        }
        BSTNode<K, T> node = new BSTNode<K, T>(key, data);
        if (c < 0)
            parent.left = node;
        else
            parent.right = node;
        current = node;
        count++;
        return true;
    }

    // Removes the key (the three cases from the lectures: leaf, one child, two children).
    // Returns false if the key does not exist. O(h)
    public boolean removeKey(K key) {
        BSTNode<K, T> p = root, parent = null;
        int c;
        // 1) find the node and its parent
        while (p != null && (c = key.compareTo(p.key)) != 0) {
            parent = p;
            p = (c < 0) ? p.left : p.right;
        }
        if (p == null)
            return false;

        // 2) two children: copy the smallest key of the right subtree into p,
        //    then remove that node instead (it has no left child).
        if (p.left != null && p.right != null) {
            BSTNode<K, T> minParent = p, min = p.right;
            while (min.left != null) {
                minParent = min;
                min = min.left;
            }
            p.key = min.key;
            p.data = min.data;
            parent = minParent;
            p = min;
        }

        // 3) now p has at most one child: link that child to p's parent.
        BSTNode<K, T> child = (p.left != null) ? p.left : p.right;
        if (parent == null)
            root = child;
        else if (parent.left == p)
            parent.left = child;
        else
            parent.right = child;

        count--;
        current = root;
        return true;
    }

    // In-order traversal: the data in increasing order of key. O(n)
    public LinkedList<T> inOrder() {
        LinkedList<T> result = new LinkedList<T>();
        inOrder(root, result);
        return result;
    }

    private void inOrder(BSTNode<K, T> p, LinkedList<T> result) {
        if (p == null)
            return;
        inOrder(p.left, result);
        result.insert(p.data); // insert adds after current, so the list stays in order
        inOrder(p.right, result);
    }

    // Data of every key in [low, high], in order. A subtree is visited only if it can
    // contain such keys. O(h + k)
    public LinkedList<T> rangeSearch(K low, K high) {
        LinkedList<T> result = new LinkedList<T>();
        rangeSearch(root, low, high, result);
        return result;
    }

    private void rangeSearch(BSTNode<K, T> p, K low, K high, LinkedList<T> result) {
        if (p == null)
            return;
        int cLow = low.compareTo(p.key);   // < 0 means keys smaller than p.key may be in range
        int cHigh = high.compareTo(p.key); // > 0 means keys bigger than p.key may be in range
        if (cLow < 0)
            rangeSearch(p.left, low, high, result);
        if (cLow <= 0 && cHigh >= 0)
            result.insert(p.data);
        if (cHigh > 0)
            rangeSearch(p.right, low, high, result);
    }

    // Number of nodes on the longest path from the root to a leaf (0 if empty). O(n)
    public int height() {
        return height(root);
    }

    private int height(BSTNode<K, T> p) {
        if (p == null)
            return 0;
        return 1 + Math.max(height(p.left), height(p.right));
    }

    // Same walk as findKey, but it only counts the visited nodes and does not move current. O(h)
    public int nbKeyComp(K key) {
        int visited = 0;
        BSTNode<K, T> p = root;
        while (p != null) {
            visited++;
            int c = key.compareTo(p.key);
            if (c == 0)
                break;
            p = (c < 0) ? p.left : p.right;
        }
        return visited;
    }
}
