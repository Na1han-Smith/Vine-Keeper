package seng202.team4.utils;

import java.util.LinkedList;

public class History {
    private static History instance;
    private final LinkedList<Memento> history;
    private final int maxSize = 5;

    // Constructor to set the maximum size of the history
    private History() {
        this.history = new LinkedList<>();
    }

    public static History getInstance() {
        if (instance == null){
            instance = new History();
        }
        return instance;
    }

    public void addMemento(Memento memento) {
        // If the history is full, remove the oldest item (from the start of the list)
        if (history.size() >= maxSize) {
            history.removeFirst();
        }
        history.addLast(memento);
    }

    public Memento getLastMemento() {
        if (!history.isEmpty()) {
            return history.removeLast();
        }
        return null;
    }
}
