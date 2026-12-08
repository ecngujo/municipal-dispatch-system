package structures;

import java.util.ArrayList;
import model.Request;

class BSTNode {
    int key;
    // Holds all requests sharing the same requestId so duplicate IDs do not break the tree
    ArrayList<Request> entries;
    BSTNode left;
    BSTNode right;

    BSTNode(int key, Request firstEntry) {
        this.key = key;
        this.entries = new ArrayList<Request>();
        this.entries.add(firstEntry);
        this.left = null;
        this.right = null;
    }
}
