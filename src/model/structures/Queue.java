package model.structures;

public class Queue<T> {
    private class Node {
        T data;
        Node next;
        Node(T data) { this.data = data; }
    }

    private Node front;
    private Node rear;
    private int size;

    public Queue() { front = null; rear = null; size = 0; }

    public void enqueue(T value) {
        Node n = new Node(value);
        if (rear == null) { front = n; rear = n; }
        else { rear.next = n; rear = n; }
        size++;
    }

    public T dequeue() {
        if (front == null) return null;
        T val = front.data;
        front = front.next;
        if (front == null) rear = null;
        size--;
        return val;
    }

    public boolean isEmpty() { return size == 0; }
    public int size() { return size; }
}