package model;

import model.structures.Stack;

public class CommandHistory {
    private Stack<String> history;

    public CommandHistory() {
        history = new Stack<>();
    }

    public void push(String command) { history.push(command); }

    public String[] getAllNewestFirst() {
        Stack<String> copy = new Stack<>();
        int n = history.size();
        String[] arr = new String[n];
        for (int i = 0; i < n; i++) {
            String c = history.pop();
            copy.push(c);
            arr[i] = c;
        }
        while (!copy.isEmpty()) history.push(copy.pop());
        return arr;
    }

    public boolean isEmpty() { return history.isEmpty(); }
}