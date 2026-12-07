package structures;

import java.util.ArrayList;
import model.Request;

class BSTNode {
    int key;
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
