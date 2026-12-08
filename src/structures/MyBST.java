package structures;

import java.util.ArrayList;
import model.Request;

public class MyBST {
    private BSTNode root;
    private int size;

    public MyBST() {
        this.root = null;
        this.size = 0;
    }

    public void insert(Request request) {
        if (request == null) {
            throw new IllegalArgumentException("Request must not be null.");
        }
        root = insertRecursive(root, request);
        size++;
    }

    private BSTNode insertRecursive(BSTNode current, Request request) {
        if (current == null) {
            return new BSTNode(request.getRequestId(), request);
        }
        int id = request.getRequestId();
        if (id < current.key) {
            current.left = insertRecursive(current.left, request);
        } else if (id > current.key) {
            current.right = insertRecursive(current.right, request);
        } else {
            // Same requestId goes into this node bucket so tree structure stays valid
            current.entries.add(request);
        }
        return current;
    }

    public Request search(int requestId) {
        BSTNode node = findNode(root, requestId);
        if (node == null) {
            return null;
        }
        return node.entries.get(0);
    }

    public boolean contains(int requestId) {
        return findNode(root, requestId) != null;
    }

    public ArrayList<Request> getDuplicates(int requestId) {
        ArrayList<Request> result = new ArrayList<Request>();
        BSTNode node = findNode(root, requestId);
        if (node != null) {
            for (int i = 0; i < node.entries.size(); i++) {
                result.add(node.entries.get(i));
            }
        }
        return result;
    }

    public boolean delete(int requestId) {
        BSTNode target = findNode(root, requestId);
        if (target == null) {
            return false;
        }
        // If multiple entries share this ID, remove one from the bucket without deleting the node
        if (target.entries.size() > 1) {
            target.entries.remove(target.entries.size() - 1);
            size--;
            return true;
        }
        root = removePhysicalNode(root, requestId);
        size--;
        return true;
    }

    private BSTNode removePhysicalNode(BSTNode current, int key) {
        if (current == null) {
            return null;
        }
        if (key < current.key) {
            current.left = removePhysicalNode(current.left, key);
            return current;
        }
        if (key > current.key) {
            current.right = removePhysicalNode(current.right, key);
            return current;
        }

        // Node found with 0 or 1 child
        if (current.left == null) {
            return current.right;
        }
        if (current.right == null) {
            return current.left;
        }

        // Node with 2 children gets replaced by its smallest right-subtree node
        BSTNode successor = findMin(current.right);
        current.key = successor.key;
        current.entries = successor.entries;
        current.right = removePhysicalNode(current.right, successor.key);
        return current;
    }

    private BSTNode findMin(BSTNode current) {
        BSTNode min = current;
        while (min.left != null) {
            min = min.left;
        }
        return min;
    }

    private BSTNode findNode(BSTNode current, int key) {
        BSTNode cursor = current;
        while (cursor != null) {
            if (key < cursor.key) {
                cursor = cursor.left;
            } else if (key > cursor.key) {
                cursor = cursor.right;
            } else {
                return cursor;
            }
        }
        return null;
    }

    public ArrayList<Request> inOrder() {
        ArrayList<Request> result = new ArrayList<Request>(size);
        inOrderRecursive(root, result);
        return result;
    }

    private void inOrderRecursive(BSTNode current, ArrayList<Request> result) {
        if (current == null) {
            return;
        }
        inOrderRecursive(current.left, result);
        for (int i = 0; i < current.entries.size(); i++) {
            result.add(current.entries.get(i));
        }
        inOrderRecursive(current.right, result);
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }
}
