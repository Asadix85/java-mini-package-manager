package model.structures;

public class LinkedList<T> {
    private class Node {
        T data;
        Node next;
        Node(T data) { this.data = data; }
    }

    public class Iterator {
        private Node current;

        private Iterator(Node start) {
            this.current = start;
        }

        public boolean hasNext() {
            return current != null;
        }

        public T next() {
            T value = current.data;
            current = current.next;
            return value;
        }
    }

    private Node head;
    private Node tail;
    private int size;

    public LinkedList() {
        head = null;
        tail = null;
        size = 0;
    }

    public void add(T value) {
        Node n = new Node(value);
        if (head == null) { head = n; tail = n; }
        else { tail.next = n; tail = n; }
        size++;
    }

    public T get(int index) {
        if (index < 0 || index >= size) return null;
        Node cur = head;
        for (int i = 0; i < index; i++) cur = cur.next;
        return cur.data;
    }

    public boolean contains(T value) {
        Iterator it = iterator();
        while (it.hasNext()) {
            if (it.next().equals(value)) return true;
        }
        return false;
    }

    public boolean remove(T value) {
        if (head == null) return false;
        if (head.data.equals(value)) {
            head = head.next;
            if (head == null) tail = null;
            size--;
            return true;
        }
        Node cur = head;
        while (cur.next != null) {
            if (cur.next.data.equals(value)) {
                cur.next = cur.next.next;
                if (cur.next == null) tail = cur;
                size--;
                return true;
            }
            cur = cur.next;
        }
        return false;
    }

    public Iterator iterator() {
        return new Iterator(head);
    }

    public int size() { return size; }
    public boolean isEmpty() { return size == 0; }
}