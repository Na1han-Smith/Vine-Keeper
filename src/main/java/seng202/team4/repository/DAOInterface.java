package seng202.team4.repository;

import java.util.List;
/**
 * Interface for the Data Access Objects where the generic T is
 * the type of the DTO it is associated with and S is the type
 * of the key
 * @param <T> the type of the entity that this DAO will manage
 * @param <S> the type of the entity's primary key (e.g. Integer)
 * @author amc525, bir17, for21, hgr82, nsm96, the82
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
     * @param id of Wine entry used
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
     * @return boolean if entry was deleted successfully or not
     */
    boolean delete (S id);
    /**
     * Updates a single object of type T in the database by its identifier.
     * @param id The identifier of the entry to be updated.
     * @param entry The updated entry of type T that will replace the existing entry.
     * @return An integer indicating the result of the update operation.
     */
    int update(S id, T entry);
}
