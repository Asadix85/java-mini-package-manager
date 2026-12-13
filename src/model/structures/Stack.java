package model.structures;

public class Stack<T> {
    private class Node {
        T data;
        Node next;
        Node(T data) { this.data = data; }
    }

    private Node top;
    private int size;

    public Stack() { top = null; size = 0; }

    public void push(T value) {
        Node n = new Node(value);
        n.next = top;
        top = n;
        size++;
    }

    public T pop() {
        if (top == null) return null;
        T val = top.data;
        top = top.next;
        size--;
        return val;
    }

    public boolean isEmpty() { return size == 0; }
    public int size() { return size; }
}