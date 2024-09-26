package seng202.team4.utils;

public interface Originator {
    void saveState();
    void restoreState(Memento memento);
}
