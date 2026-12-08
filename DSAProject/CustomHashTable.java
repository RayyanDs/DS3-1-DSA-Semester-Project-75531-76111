package com.example.DSAProject;

import java.util.ArrayList;
import java.util.List;

/**
 * Custom Separate-Chaining Hash Table providing O(1) average-time lookup,
 * insertion, and deletion for Organization records, cooldown validation,
 * and duplicate ID detection.
 *
 * @author MUHAMMAD RAYYAN
 */
public class CustomHashTable {

    private static class Node {
        String key;
        Object value;
        Node next;

        Node(String key, Object value) {
            this.key = key;
            this.value = value;
            this.next = null;
        }
    }

    private Node[] table;
    private int size;

    public CustomHashTable(int capacity) {
        table = new Node[capacity];
        size = 0;
    }

    // Polynomial rolling hash function minimizing collisions
    private int hash(String key) {
        String normalized = key.trim().toUpperCase();
        int hashValue = 0;
        for (int i = 0; i < normalized.length(); i++) {
            hashValue = (31 * hashValue + normalized.charAt(i)) % table.length;
        }
        return Math.abs(hashValue);
    }

    public void insert(String key, Object value) {
        int index = hash(key);
        Node current = table[index];

        while (current != null) {
            if (current.key.equalsIgnoreCase(key)) {
                current.value = value;
                return;
            }
            current = current.next;
        }

        Node newNode = new Node(key, value);
        newNode.next = table[index];
        table[index] = newNode;
        size++;
    }

    public Object search(String key) {
        int index = hash(key);
        Node current = table[index];

        while (current != null) {
            if (current.key.equalsIgnoreCase(key)) {
                return current.value;
            }
            current = current.next;
        }
        return null;
    }

    public boolean containsKey(String key) {
        return search(key) != null;
    }

    public boolean delete(String key) {
        int index = hash(key);
        Node current = table[index];
        Node previous = null;

        while (current != null) {
            if (current.key.equalsIgnoreCase(key)) {
                if (previous == null) {
                    table[index] = current.next;
                } else {
                    previous.next = current.next;
                }
                size--;
                return true;
            }
            previous = current;
            current = current.next;
        }
        return false;
    }

    public List<Object> values() {
        List<Object> list = new ArrayList<>();
        for (Node head : table) {
            Node current = head;
            while (current != null) {
                list.add(current.value);
                current = current.next;
            }
        }
        return list;
    }

    public int getSize() {
        return size;
    }

    public void display() {
        for (int i = 0; i < table.length; i++) {
            System.out.print("Index " + i + ": ");
            Node current = table[i];
            while (current != null) {
                System.out.print("[" + current.key + "] -> ");
                current = current.next;
            }
            System.out.println("null");
        }
    }
}
