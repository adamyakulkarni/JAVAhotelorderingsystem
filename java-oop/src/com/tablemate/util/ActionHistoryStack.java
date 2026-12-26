package com.tablemate.util;

import java.util.ArrayList;
import java.util.List;

/**
 * Array-backed Stack implementation storing recent system action logs.
 * Demonstrates Unit 1 (1D arrays, Stack application) and Unit 5 (Generics).
 */
public class ActionHistoryStack<T> {
    private final Object[] elements;
    private int top;
    private final int capacity;

    public ActionHistoryStack(int capacity) {
        this.capacity = Math.max(4, capacity);
        this.elements = new Object[this.capacity];
        this.top = -1;
    }

    public synchronized void push(T item) {
        if (top == capacity - 1) {
            // Shift left when stack is full so latest entries stay retained
            for (int i = 1; i < capacity; i++) {
                elements[i - 1] = elements[i];
            }
            elements[top] = item;
        } else {
            elements[++top] = item;
        }
    }

    @SuppressWarnings("unchecked")
    public synchronized T pop() {
        if (isEmpty()) {
            return null;
        }
        T val = (T) elements[top];
        elements[top--] = null;
        return val;
    }

    @SuppressWarnings("unchecked")
    public synchronized T peek() {
        if (isEmpty()) {
            return null;
        }
        return (T) elements[top];
    }

    public synchronized boolean isEmpty() {
        return top < 0;
    }

    public synchronized int size() {
        return top + 1;
    }

    @SuppressWarnings("unchecked")
    public synchronized List<T> toRecentFirstList() {
        List<T> result = new ArrayList<>();
        for (int i = top; i >= 0; i--) {
            result.add((T) elements[i]);
        }
        return result;
    }
}
