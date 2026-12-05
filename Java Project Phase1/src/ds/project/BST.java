package ds.project;

public class BST<K extends Comparable<K>, T> implements IBST<K, T> {

    BSTNode<K, T> root;
    BSTNode<K, T> current;
    int count;

    public BST() {
        current = root = null;
        count = 0;
    }

    @Override
    public boolean empty() {
        return root == null;
    }

    @Override
    public int size() {
        return count;
    }

    @Override
    public boolean findKey(K key) {
        BSTNode<K, T> p = root;

        while (p != null) {
            if (key.compareTo(p.key) == 0) {
                current = p;
                return true;
            } else if (key.compareTo(p.key) < 0) {
                p = p.left;
            } else {
                p = p.right;
            }
        }
        return false;
    }

    @Override
    public T retrieve() {
        if (current != null) {
            return current.data;
        } else {
            return null;
        }

    }

    @Override
    public boolean insert(K key, T data) {

        if (root == null) {
            current = root = new BSTNode<K, T>(key, data);
            count++;
            return true;
        }

        BSTNode<K, T> p = root;
        BSTNode<K, T> q = null;

        while (p != null) {
            q = p;

            int result = key.compareTo(p.key);

            if (result == 0) {
                return false;
            } else if (result > 0) {
                p = p.right;
            } else {
                p = p.left;
            }
        }

        if (key.compareTo(q.key) > 0) {
            q.right = new BSTNode<K, T>(key, data);
            current = q.right;
        } else {
            q.left = new BSTNode<K, T>(key, data);
            current = q.left;
        }

        count++;
        return true;
    }

    @Override
    public boolean removeKey(K key) {

        if (!findKey(key)) {
            return false;
        }
//first does the key exist?
        root = remove(root, key); //calls the helper method (reccursive)

        count--;
        current = null;
//deletation done
        return true;
    }

//recurssive helper method
    private BSTNode<K, T> remove(BSTNode<K, T> node, K key) {

        if (node == null) {
            return null;
        }

        int result = key.compareTo(node.key);

        if (result < 0) {
            node.left = remove(node.left, key);
        } // if negative, k is smaller so we go left
        else if (result > 0) {
            node.right = remove(node.right, key);
        }// if positive, k is larger so we go right
        else { //node found

            // no children
            if (node.left == null && node.right == null) {
                return null;
            }

            //oly right child
            if (node.left == null) {
                return node.right;
            }

            //only left child
            if (node.right == null) {
                return node.left;
            }

            // ttwo children
            BSTNode<K, T> min = findMin(node.right);// another helper method 

            node.key = min.key;
            node.data = min.data;

            node.right = remove(node.right, min.key);
        }

        return node;
    }

// helper method. finds the smallest node in the right subtree
    private BSTNode<K, T> findMin(BSTNode<K, T> node) {

        if (node.left == null) {
            return node;
        }

        return findMin(node.left);
    }

    @Override
    public LinkedList<T> inOrder() {
        LinkedList<T> result = new LinkedList<>();
        inOrder(root, result);
        return result;
    }

    private void inOrder(BSTNode<K, T> node, LinkedList<T> result) {
        if (node == null) {
            return;
        }

        inOrder(node.left, result);
        result.insert(node.data);
        inOrder(node.right, result);
    }

    @Override
    public LinkedList<T> rangeSearch(K low, K high) {
        LinkedList<T> result = new LinkedList<T>();
        private_rangeSearch(root, low, high, result);
        return result;
    }

    private void private_rangeSearch(
            BSTNode<K, T> node, K low, K high, LinkedList<T> result) {

        if (node == null) {
            return;
        }

        if (node.key.compareTo(low) > 0) {
            private_rangeSearch(node.left, low, high, result);
        }

        if (node.key.compareTo(low) >= 0
                && node.key.compareTo(high) <= 0) {
            result.insert(node.data);
        }

        if (node.key.compareTo(high) < 0) {
            private_rangeSearch(node.right, low, high, result);
        }
    }

    @Override
    public int height() {
        return privateheight(root);
    }

    private int privateheight(BSTNode<K, T> node) {
        if (node == null) {
            return 0;
        }

        int lHeight = privateheight(node.left);
        int rHeight = privateheight(node.right);

        int max = (lHeight > rHeight) ? lHeight : rHeight;

        return 1 + max;
    }

    @Override
    public int nbKeyComp(K key) {
        int comp = 0;
        BSTNode<K, T> pBstNode = root;

        while (pBstNode != null) {
            comp++;

            if (key.compareTo(pBstNode.key) == 0) {
                break;
            } else if (key.compareTo(pBstNode.key) < 0) {
                pBstNode = pBstNode.left;
            } else {
                pBstNode = pBstNode.right;
            }
        }

        return comp;
    }
}
