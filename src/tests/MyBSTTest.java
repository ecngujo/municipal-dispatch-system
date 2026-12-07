package tests;

import java.util.ArrayList;
import model.Request;
import model.ServiceCategory;
import structures.MyBST;

public class MyBSTTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.out.println("=== MyBSTTest ===");

        runNormalTests();
        runBoundaryTests();
        runInvalidInputTests();

        System.out.println("----------------------------------------");
        System.out.println("MyBSTTest Summary: " + passed + " passed, " + failed + " failed.");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void runNormalTests() {
        System.out.println("----- NORMAL TESTS -----");

        MyBST bst = new MyBST();
        int[] ids = new int[]{50, 30, 70, 20, 40, 60, 80};
        for (int i = 0; i < ids.length; i++) {
            bst.insert(makeRequest(ids[i], "Req " + ids[i]));
        }

        check(bst.size() == 7 && !bst.isEmpty(),
                "Insert 7 distinct requests (expects size 7, isEmpty false)");
        check(bst.search(50) != null
                && bst.search(20) != null
                && bst.search(60) != null
                && "Req 60".equals(bst.search(60).getDescription()),
                "Search root, leaf, and internal IDs (expects matching Request objects)");

        ArrayList<Request> ordered = bst.inOrder();
        boolean sorted = (ordered.size() == 7);
        int[] expectedIds = new int[]{20, 30, 40, 50, 60, 70, 80};
        for (int i = 0; i < expectedIds.length; i++) {
            if (ordered.get(i).getRequestId() != expectedIds[i]) {
                sorted = false;
                break;
            }
        }
        check(sorted, "inOrder traversal output (expects sorted IDs 20, 30, 40, 50, 60, 70, 80)");

        // Duplicate key handling on ID 40
        bst.insert(makeRequest(40, "Duplicate 40-B"));
        bst.insert(makeRequest(40, "Duplicate 40-C"));
        ArrayList<Request> dupes = bst.getDuplicates(40);
        check(bst.size() == 9
                && dupes.size() == 3
                && "Req 40".equals(bst.search(40).getDescription())
                && "Duplicate 40-C".equals(dupes.get(2).getDescription()),
                "Duplicate key insert on ID 40 (expects size 9, bucket size 3)");

        check(isSortedById(bst.inOrder()) && bst.inOrder().size() == 9,
                "inOrder with duplicate keys (expects 9 items in non-decreasing ID order)");

        // Delete one duplicate from ID 40 bucket without removing the node
        boolean delDupe1 = bst.delete(40);
        boolean delDupe2 = bst.delete(40);
        check(delDupe1 && delDupe2
                && bst.size() == 7
                && bst.getDuplicates(40).size() == 1
                && bst.search(40) != null,
                "Delete 2 duplicates of ID 40 (expects 1 entry remaining, node still searchable)");

        // Delete leaf node (0 children: ID 20)
        check(bst.delete(20) && bst.search(20) == null && bst.size() == 6 && isSortedById(bst.inOrder()),
                "Delete leaf node ID 20 (expects search null, size 6, tree sorted)");

        // Delete 1-child node (ID 30 now has only right child 40)
        check(bst.delete(30) && bst.search(30) == null && bst.search(40) != null
                && bst.size() == 5 && isSortedById(bst.inOrder()),
                "Delete 1-child node ID 30 (expects child 40 preserved, size 5)");

        // Delete 2-child root node (ID 50 has left subtree 40 and right subtree 70/60/80)
        check(bst.delete(50) && bst.search(50) == null
                && bst.search(40) != null && bst.search(60) != null && bst.search(80) != null
                && bst.size() == 4 && isSortedById(bst.inOrder()),
                "Delete 2-child root ID 50 (expects inorder successor promotion, size 4)");
    }

    private static void runBoundaryTests() {
        System.out.println("----- BOUNDARY TESTS -----");

        MyBST emptyTree = new MyBST();
        check(emptyTree.isEmpty()
                && emptyTree.size() == 0
                && emptyTree.inOrder().isEmpty()
                && emptyTree.search(10) == null
                && emptyTree.getDuplicates(10).isEmpty()
                && !emptyTree.delete(10),
                "Empty tree operations (expects empty list, null search, false delete)");

        // Single-node tree insert and delete
        emptyTree.insert(makeRequest(0, "Zero ID Request"));
        check(emptyTree.size() == 1 && emptyTree.search(0) != null,
                "Insert boundary requestId 0 as sole root (expects size 1, found)");
        check(emptyTree.delete(0) && emptyTree.isEmpty() && emptyTree.search(0) == null,
                "Delete sole root node (expects isEmpty true, search null)");

        // Re-insert after tree becomes empty, testing 2-child delete when successor has duplicates
        MyBST tree = new MyBST();
        tree.insert(makeRequest(50, "Root 50"));
        tree.insert(makeRequest(25, "Left 25"));
        tree.insert(makeRequest(75, "Right 75"));
        tree.insert(makeRequest(60, "Successor 60-A"));
        tree.insert(makeRequest(60, "Successor 60-B"));

        check(tree.delete(50)
                && tree.size() == 4
                && tree.getDuplicates(60).size() == 2
                && isSortedById(tree.inOrder()),
                "Delete 2-child node whose successor has duplicates (expects both 60s preserved)");

        // Missing key search and delete on populated tree
        check(tree.search(999) == null
                && tree.getDuplicates(999).isEmpty()
                && !tree.delete(999)
                && tree.size() == 4,
                "Search and delete missing key 999 (expects null, false, size unchanged 4)");
    }

    private static void runInvalidInputTests() {
        System.out.println("----- INVALID INPUT TESTS -----");

        MyBST bst = new MyBST();

        boolean caught = false;
        try {
            bst.insert(null);
        } catch (IllegalArgumentException e) {
            caught = true;
        }
        check(caught, "insert(null) check (expects IllegalArgumentException)");

        bst.insert(makeRequest(10, "Valid 10"));
        check(bst.search(-1) == null
                && bst.getDuplicates(-1).isEmpty()
                && !bst.delete(-1)
                && bst.size() == 1,
                "Negative ID lookup and delete (expects null, empty list, false)");
    }

    private static Request makeRequest(int id, String desc) {
        return new Request(id, desc, ServiceCategory.WATER, "Z1", 3, 1000L + id);
    }

    private static boolean isSortedById(ArrayList<Request> list) {
        for (int i = 1; i < list.size(); i++) {
            if (list.get(i - 1).getRequestId() > list.get(i).getRequestId()) {
                return false;
            }
        }
        return true;
    }

    private static void check(boolean condition, String description) {
        if (condition) {
            passed++;
            System.out.println("[PASS] " + description);
        } else {
            failed++;
            System.out.println("[FAIL] " + description);
        }
    }
}
