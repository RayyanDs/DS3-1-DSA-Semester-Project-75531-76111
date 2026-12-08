package com.example.DSAProject;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Capacity-Bounded Min-Heap Priority Queue ordering active Donations
 * by earliest Expiry Date (First-Expired, First-Out / FEFO).
 *
 * @author MUHAMMAD RAYYAN
 */
public class MinHeap {

    public static final int MAX_STORAGE_CAPACITY = 20;

    private Donation[] heap;
    private int size;

    public MinHeap() {
        this(MAX_STORAGE_CAPACITY);
    }

    public MinHeap(int capacity) {
        heap = new Donation[capacity];
        size = 0;
    }

    public boolean isFull() {
        return size >= heap.length;
    }

    public int getCapacity() {
        return heap.length;
    }

    public boolean insert(Donation donation) {
        if (isFull()) {
            return false;
        }
        heap[size] = donation;
        heapifyUp(size);
        size++;
        return true;
    }

    private void heapifyUp(int index) {
        while (index > 0) {
            int parent = (index - 1) / 2;
            LocalDate childDate = LocalDate.parse(heap[index].getExpiryDate());
            LocalDate parentDate = LocalDate.parse(heap[parent].getExpiryDate());

            if (childDate.isBefore(parentDate)) {
                Donation temp = heap[index];
                heap[index] = heap[parent];
                heap[parent] = temp;
                index = parent;
            } else {
                break;
            }
        }
    }

    public Donation getMin() {
        return size == 0 ? null : heap[0];
    }

    public Donation removeMin() {
        if (size == 0) {
            return null;
        }
        Donation min = heap[0];
        heap[0] = heap[size - 1];
        heap[size - 1] = null;
        size--;
        if (size > 0) {
            heapifyDown(0);
        }
        return min;
    }

    public boolean removeById(String donationId) {
        int targetIndex = -1;
        for (int i = 0; i < size; i++) {
            if (heap[i].getDonationID().equalsIgnoreCase(donationId)) {
                targetIndex = i;
                break;
            }
        }
        if (targetIndex == -1) {
            return false;
        }
        heap[targetIndex] = heap[size - 1];
        heap[size - 1] = null;
        size--;
        if (targetIndex < size) {
            heapifyUp(targetIndex);
            heapifyDown(targetIndex);
        }
        return true;
    }

    private void heapifyDown(int index) {
        while (true) {
            int left = 2 * index + 1;
            int right = 2 * index + 2;
            int smallest = index;

            if (left < size && LocalDate.parse(heap[left].getExpiryDate())
                    .isBefore(LocalDate.parse(heap[smallest].getExpiryDate()))) {
                smallest = left;
            }
            if (right < size && LocalDate.parse(heap[right].getExpiryDate())
                    .isBefore(LocalDate.parse(heap[smallest].getExpiryDate()))) {
                smallest = right;
            }
            if (smallest != index) {
                Donation temp = heap[index];
                heap[index] = heap[smallest];
                heap[smallest] = temp;
                index = smallest;
            } else {
                break;
            }
        }
    }

    /**
     * Returns a non-destructive list of all heap items ordered from earliest
     * expiry date to latest expiry date by cloning and extracting from a temp heap.
     */
    public List<Donation> getOrderedDonations() {
        MinHeap copy = new MinHeap(heap.length);
        for (int i = 0; i < size; i++) {
            copy.insert(heap[i]);
        }
        List<Donation> ordered = new ArrayList<>();
        while (copy.getSize() > 0) {
            ordered.add(copy.removeMin());
        }
        return ordered;
    }

    public int getSize() {
        return size;
    }

    public void displayHeap() {
        for (int i = 0; i < size; i++) {
            System.out.println(heap[i].getDonationID() + " - " + heap[i].getExpiryDate());
        }
    }
}
