package com.example.DSAProject;

/**
 * Custom LIFO (Last-In, First-Out) Stack storing recent Allocation records
 * so the administrator can undo the latest allocation in O(1) time.
 *
 * @author MUHAMMAD RAYYAN
 */
public class ActionStack {

    private final Allocation[] stack;
    private int top;

    public ActionStack(int capacity) {
        stack = new Allocation[capacity];
        top = -1;
    }

    public boolean isEmpty() {
        return top == -1;
    }

    public boolean isFull() {
        return top == stack.length - 1;
    }

    public int size() {
        return top + 1;
    }

    // O(1) Push
    public boolean push(Allocation allocation) {
        if (isFull()) {
            return false;
        }
        stack[++top] = allocation;
        return true;
    }

    // O(1) Pop
    public Allocation pop() {
        if (isEmpty()) {
            return null;
        }
        Allocation item = stack[top];
        stack[top--] = null;
        return item;
    }

    // O(1) Peek
    public Allocation peek() {
        return isEmpty() ? null : stack[top];
    }
}
