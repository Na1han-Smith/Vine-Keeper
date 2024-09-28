package seng202.team4.utils;
import java.util.LinkedList;

public class History {
    private static final LinkedList<Memento> historyList = new LinkedList<>();
    private static final int maxSize = 8;

    private History() {}

    public static void addMemento(Memento memento) {
        if (historyList.size() >= maxSize) {
            historyList.removeFirst();
        }
        historyList.addLast(memento);
    }

    public static Memento getLastMemento() {
        if (!historyList.isEmpty()) {
            return historyList.removeLast();
        }
        return null;
    }

    public static int getLength() {
        return historyList.size();
    }
}
