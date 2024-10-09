package seng202.team4.repository;

import java.util.List;
/**
 * Interface for the Data Access Objects where the generic T is
 * the type of the DTO it is associated with and S is the type
 * of the key
 */
public interface DAOInterface<T, S> {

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
    T getOne(S id);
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
    boolean delete (S id);
    /**
     * Updates a single object of type T from the database by id
     * @param id id of the entry to be removed from the database
     */
    int update(S id, T entry);
}
