package com.example.DSAProject;

/**
 * Bounded Circular FIFO Queue (Max Capacity: 5 Employees) that dispatches
 * pickup riders in fair round-robin order and re-enqueues them once a donation
 * pickup is completed.
 *
 * @author MUHAMMAD RAYYAN
 */
public class PickupQueue {

    public static final int MAX_EMPLOYEES = 5;

    private final String[] queue;
    private int front;
    private int rear;
    private int count;

    public PickupQueue() {
        queue = new String[MAX_EMPLOYEES];
        front = 0;
        rear = -1;
        count = 0;

        // Preload the 5 pickup riders into the FIFO queue
        enqueue("EMP-01 (Bilal Khan)");
        enqueue("EMP-02 (Usman Tariq)");
        enqueue("EMP-03 (Hamza Ali)");
        enqueue("EMP-04 (Zainab Bibi)");
        enqueue("EMP-05 (Kamran Raza)");
    }

    public boolean isEmpty() {
        return count == 0;
    }

    public boolean isFull() {
        return count == MAX_EMPLOYEES;
    }

    public int getAvailableCount() {
        return count;
    }

    // O(1) Enqueue at rear
    public boolean enqueue(String employee) {
        if (isFull()) {
            return false;
        }
        rear = (rear + 1) % MAX_EMPLOYEES;
        queue[rear] = employee;
        count++;
        return true;
    }

    // O(1) Dequeue from front
    public String dequeue() {
        if (isEmpty()) {
            return null;
        }
        String employee = queue[front];
        queue[front] = null;
        front = (front + 1) % MAX_EMPLOYEES;
        count--;
        return employee;
    }

    public String peekNextAvailable() {
        return isEmpty() ? "All 5 Riders Busy" : queue[front];
    }
}
