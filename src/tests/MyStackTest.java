package tests;

import structures.MyStack;

public class MyStackTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.out.println("=== MyStackTest ===");

        runNormalTests();
        runBoundaryTests();
        runInvalidInputTests();

        System.out.println("----------------------------------------");
        System.out.println("MyStackTest Summary: " + passed + " passed, " + failed + " failed.");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void runNormalTests() {
        System.out.println("----- NORMAL TESTS -----");

        MyStack<String> undoStack = new MyStack<String>();
        undoStack.push("ASSIGN Req#101 to Crew C1");
        undoStack.push("ASSIGN Req#102 to Crew C2");
        undoStack.push("RESOLVE Req#101");

        check(undoStack.size() == 3 && !undoStack.isEmpty(),
                "Push 3 undo actions (expects size 3, isEmpty false)");
        check("RESOLVE Req#101".equals(undoStack.peek()) && undoStack.size() == 3,
                "Peek top action (expects RESOLVE Req#101, size 3)");
        check("RESOLVE Req#101".equals(undoStack.pop())
                && "ASSIGN Req#102 to Crew C2".equals(undoStack.pop())
                && "ASSIGN Req#101 to Crew C1".equals(undoStack.pop())
                && undoStack.isEmpty(),
                "Pop all undo actions (expects strict LIFO order)");

        undoStack.push("Action-1");
        undoStack.push("Action-2");
        String undone = undoStack.pop();
        undoStack.push("Action-3");
        check("Action-2".equals(undone)
                && "Action-3".equals(undoStack.pop())
                && "Action-1".equals(undoStack.pop())
                && undoStack.isEmpty(),
                "Interleaved push and pop (expects Action-2, Action-3, Action-1)");
    }

    private static void runBoundaryTests() {
        System.out.println("----- BOUNDARY TESTS -----");

        MyStack<Integer> stack = new MyStack<Integer>();
        check(stack.isEmpty() && stack.size() == 0,
                "New stack state (expects isEmpty true, size 0)");

        stack.push(42);
        check(!stack.isEmpty() && stack.size() == 1 && stack.peek() == 42,
                "Single-element push (expects top 42, size 1)");
        check(stack.pop() == 42 && stack.isEmpty() && stack.size() == 0,
                "Pop sole element (expects 42, isEmpty true)");

        stack.push(99);
        check(stack.size() == 1 && stack.pop() == 99 && stack.isEmpty(),
                "Re-push after emptying stack (expects 99, isEmpty true)");

        for (int i = 1; i <= 100; i++) {
            stack.push(i);
        }
        boolean lifoOrder = (stack.size() == 100);
        for (int expected = 100; expected >= 1; expected--) {
            if (stack.pop() != expected) {
                lifoOrder = false;
                break;
            }
        }
        check(lifoOrder && stack.isEmpty(),
                "Batch push and pop 100 items (expects 100 down to 1)");
    }

    private static void runInvalidInputTests() {
        System.out.println("----- INVALID INPUT TESTS -----");

        MyStack<String> stack = new MyStack<String>();

        boolean caught = false;
        try {
            stack.pop();
        } catch (IllegalStateException e) {
            caught = true;
        }
        check(caught, "Pop on empty stack (expects IllegalStateException)");

        caught = false;
        try {
            stack.peek();
        } catch (IllegalStateException e) {
            caught = true;
        }
        check(caught, "Peek on empty stack (expects IllegalStateException)");

        stack.push("OnlyAction");
        stack.pop();

        caught = false;
        try {
            stack.pop();
        } catch (IllegalStateException e) {
            caught = true;
        }
        check(caught, "Pop after draining stack (expects IllegalStateException)");

        caught = false;
        try {
            stack.peek();
        } catch (IllegalStateException e) {
            caught = true;
        }
        check(caught, "Peek after draining stack (expects IllegalStateException)");

        caught = false;
        try {
            stack.push(null);
        } catch (IllegalArgumentException e) {
            caught = true;
        }
        check(caught, "Push null item (expects IllegalArgumentException)");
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
