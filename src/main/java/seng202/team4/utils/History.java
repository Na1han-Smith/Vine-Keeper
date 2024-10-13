package seng202.team4.utils;
import java.util.LinkedList;
/**
 * Static class that manages a linked list containing mementos up to a max length.
 *
 * @author amc525, bir17, for21, hgr82, nsm96, the82
 */
public class History {
    private static final LinkedList<Memento> historyList = new LinkedList<>();
    private static final int maxSize = 8;

    private History() {}

    /**
     * Adds the supplied memento to historyList removing the memento at the head of the list(last chronologically)
     * if the list is greater than the max length.
     * @param memento An object that implements the memento interface.
     */
    public static void addMemento(Memento memento) {
        if (historyList.size() >= maxSize) {
            historyList.removeFirst();
        }
        historyList.addLast(memento);
    }

    /**
     * Retrieves the memento at the tail of the list(most recent chronologically) and removing it from history list
     * @return Memento at the tail of the list or null if list is empty.
     */
    public static Memento getLastMemento() {
        if (!historyList.isEmpty()) {
            return historyList.removeLast();
        }
        return null;
    }

    public static int getLength() {
        return historyList.size();
    }

    /**
     * THIS METHOD IS ONLY USED FOR TESTING, clears history list effectively erasing the history.
     */
    public static void eraseHistory(){
        historyList.clear();
    }
}
