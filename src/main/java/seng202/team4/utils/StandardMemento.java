package seng202.team4.utils;
/**
 * A concrete implementation of the memento interface that includes further that only requires the methods
 * defined in the Memento interface.
 * @param <T> the type of the entity that this DAO will manage
 *
 * @author amc525, bir17, for21, hgr82, nsm96, the82
 */
public class StandardMemento<T extends Originator> implements Memento {
    private final String fxmlPath;
    private final Class<T> controller;

    public StandardMemento(String fxmlPath, Class<T> controller) {
        this.fxmlPath = fxmlPath;
        this.controller = controller;
    }

    public String getFxmlPath() {
        return fxmlPath;
    }

    /**
     * This method returns the generic T which extends Originator. This generates an unchecked cast warning that is suppressed
     * as it is an acceptable cast because both generics extend Originator this means that the same functionality is returned.
     */
    public Class<? extends Originator> getController() {
        return controller;
    }
}
