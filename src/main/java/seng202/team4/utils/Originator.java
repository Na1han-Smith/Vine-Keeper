package seng202.team4.utils;

/**
 * Interface that ensures any implementations will be able to save their current state
 * and perform any extra operations when a state is restored.
 *
 * @author amc525, bir17, for21, hgr82, nsm96, the82
 */
public interface Originator {
    void saveState();
    void restoreState(Memento memento);
}
