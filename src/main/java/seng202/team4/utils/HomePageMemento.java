package seng202.team4.utils;

import javafx.collections.ObservableList;
import seng202.team4.gui.TableViewController;
import seng202.team4.models.Wine;

import java.util.List;
/**
 * A concrete implementation of the memento interface that includes further info about the state
 * of the page, the parameters used for the last search before the page was changed.
 *
 * @author amc525, bir17, for21, hgr82, nsm96, the82
 */
public class HomePageMemento implements Memento {
    private final List<String> searchParameters;
    private final String fxmlPath;
    private final Class<TableViewController> controller;
    private final int startIndex;
    private final List<Wine> wines;
    private String sorting;

    /**
     * Constructs a HomePageMemento object with the specified parameters.
     * @param searchParameters A list of parameters used for the last search.
     * @param fxmlPath The path to the associated FXML file.
     * @param controller The class of the associated TableViewController.
     * @param startIndex The starting index of the results.
     */
    public HomePageMemento(List<String> searchParameters, String fxmlPath, Class<TableViewController> controller, int startIndex, List<Wine> wines, String sorting) {
        this.searchParameters = searchParameters;
        this.fxmlPath = fxmlPath;
        this.controller = controller;
        this.startIndex = startIndex;
        this.wines = wines;
        this.sorting = sorting;
    }

    public List<String> getSearchParameters() {
        return searchParameters;
    }
    @Override
    public String getFxmlPath() {
        return fxmlPath;
    }
    public String getSorting() {
        return sorting;
    }
    @Override
    public Class<TableViewController> getController() {
        return controller;
    }
    public int getStartIndex() {
        return startIndex;
    }
    public List<Wine> getWines() {
        return wines;
    }
}
