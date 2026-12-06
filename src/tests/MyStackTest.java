package tests;

import structures.MyStack;

/**
 * Unit tests for custom node-based LIFO stack (MyStack) used for undo history.
 */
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
        undoStack.push("ASSIGN Req#101 -> Crew C1");
        undoStack.push("ASSIGN Req#102 -> Crew C2");
        undoStack.push("RESOLVE Req#101");

        check(undoStack.size() == 3 && !undoStack.isEmpty(), "push adds 3 undo actions");
        check("RESOLVE Req#101".equals(undoStack.peek()) && undoStack.size() == 3,
                "peek returns top action without removing it");
        check("RESOLVE Req#101".equals(undoStack.pop())
                && "ASSIGN Req#102 -> Crew C2".equals(undoStack.pop())
                && "ASSIGN Req#101 -> Crew C1".equals(undoStack.pop())
                && undoStack.isEmpty(),
                "pop returns actions in strict LIFO undo order");

        // Interleaved push and pop sequence
        undoStack.push("Action-1");
        undoStack.push("Action-2");
        String undone = undoStack.pop();
        undoStack.push("Action-3");
        check("Action-2".equals(undone)
                && "Action-3".equals(undoStack.pop())
                && "Action-1".equals(undoStack.pop())
                && undoStack.isEmpty(),
                "Interleaved push and pop maintains LIFO undo order");
    }

    private static void runBoundaryTests() {
        System.out.println("----- BOUNDARY TESTS -----");

        MyStack<Integer> stack = new MyStack<Integer>();
        check(stack.isEmpty() && stack.size() == 0, "Newly created stack is empty with size 0");

        // Single-element push -> peek -> pop -> re-push
        stack.push(42);
        check(!stack.isEmpty() && stack.size() == 1 && stack.peek() == 42,
                "Single-element push sets top and size 1");
        check(stack.pop() == 42 && stack.isEmpty() && stack.size() == 0,
                "Popping sole element empties stack cleanly");

        stack.push(99);
        check(stack.size() == 1 && stack.pop() == 99 && stack.isEmpty(),
                "Pushing again after emptying stack works properly");

        // Large batch LIFO check (100 items)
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
        check(lifoOrder && stack.isEmpty(), "100-element push/pop batch maintains LIFO order");
    }

    private static void runInvalidInputTests() {
        System.out.println("----- INVALID INPUT TESTS -----");

        MyStack<String> stack = new MyStack<String>();
        expectIllegalState(() -> stack.pop(), "pop on empty stack throws IllegalStateException");
        expectIllegalState(() -> stack.peek(), "peek on empty stack throws IllegalStateException");

        stack.push("OnlyAction");
        stack.pop();
        expectIllegalState(() -> stack.pop(), "pop after draining stack throws IllegalStateException");
        expectIllegalState(() -> stack.peek(), "peek after draining stack throws IllegalStateException");

        expectIllegalArgument(() -> stack.push(null), "push(null) throws IllegalArgumentException");
    }

    private static void expectIllegalState(Runnable action, String description) {
        try {
            action.run();
            check(false, description + " (expected IllegalStateException, but none thrown)");
        } catch (IllegalStateException expected) {
            check(true, description);
        } catch (Throwable unexpected) {
            check(false, description + " (unexpected exception: " + unexpected + ")");
        }
    }

    private static void expectIllegalArgument(Runnable action, String description) {
        try {
            action.run();
            check(false, description + " (expected IllegalArgumentException, but none thrown)");
        } catch (IllegalArgumentException expected) {
            check(true, description);
        } catch (Throwable unexpected) {
            check(false, description + " (unexpected exception: " + unexpected + ")");
        }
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
