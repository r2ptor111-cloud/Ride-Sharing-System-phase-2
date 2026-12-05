
public class BST<K extends Comparable<K>, T> implements IBST<K, T> {
    private BSTNode<K, T> root;
    private BSTNode<K, T> current;
    private int count;

    public BST() {
        root = current = null;
        count = 0;
    }

  
    public boolean empty() {
        return root == null;
    }

  
    public int size() {
        return count;
    }

    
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

   
    public T retrieve() {
        return current.data;
    }

   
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
                return false; 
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

    
    public boolean removeKey(K key) {
        BSTNode<K, T> p = root, parent = null;
        int c;
        
        while (p != null && (c = key.compareTo(p.key)) != 0) {
            parent = p;
            p = (c < 0) ? p.left : p.right;
        }
        if (p == null)
            return false;

       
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

    public LinkedList<T> inOrder() {
        LinkedList<T> result = new LinkedList<T>();
        inOrder(root, result);
        return result;
    }

    private void inOrder(BSTNode<K, T> p, LinkedList<T> result) {
        if (p == null)
            return;
        inOrder(p.left, result);
        result.insert(p.data); 
        inOrder(p.right, result);
    }

    
    public LinkedList<T> rangeSearch(K low, K high) {
        LinkedList<T> result = new LinkedList<T>();
        rangeSearch(root, low, high, result);
        return result;
    }

    private void rangeSearch(BSTNode<K, T> p, K low, K high, LinkedList<T> result) {
        if (p == null)
            return;
        int cLow = low.compareTo(p.key);   
        int cHigh = high.compareTo(p.key);
        if (cLow < 0)
            rangeSearch(p.left, low, high, result);
        if (cLow <= 0 && cHigh >= 0)
            result.insert(p.data);
        if (cHigh > 0)
            rangeSearch(p.right, low, high, result);
    }

   
    public int height() {
        return height(root);
    }

    private int height(BSTNode<K, T> p) {
        if (p == null)
            return 0;
        return 1 + Math.max(height(p.left), height(p.right));
    }

    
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
