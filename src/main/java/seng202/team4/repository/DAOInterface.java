package seng202.team4.repository;

import java.util.List;
/**
 * Interface for the Data Access Objects
 *
 * @author amc525, bir17, for21, hgr82, nsm96, the82
 */
public interface DAOInterface<T> {

    /**
     * Gets a batch of objects of type T from the database
     * @param parameters List of strings where each entry is a parameter
     * @return Object of type T that has id given
     */
    List<T> getBatch(List<String> parameters);
    /**
     * Gets a single object of type T from the database by id
     * @return Object of type T that has id given
     */
    T getOne(int id);
    /**
     * Adds a single entry of type T to the database
     * @param entry an entry for the database of type T
     * @return id of the object added
     */
    boolean add(T entry);
    /**
     * Removes a single object of type T from the database by id
     * @param id id of the entry to be removed from the database
     */
    boolean delete (int id);
    /**
     * Updates a single object of type T from the database by id
     * @param id id of the entry to be removed from the database
     */
    int update(int id, T entry);
}
