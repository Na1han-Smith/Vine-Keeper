package seng202.team4.utils;

/**
 * Interface that ensures any implementations will be able to save their current state
 * and perform any extra operations when a state is restored.
 */
public interface Originator {
    void saveState();
    void restoreState(Memento memento);
}
