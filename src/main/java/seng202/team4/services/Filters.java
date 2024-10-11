package seng202.team4.services;

import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.util.List;

/**
 * An interface defining the methods for managing filters, provides methods to interact with UI components
 * that allow users to specify search criteria.
 * Implementing classes should provide concrete behavior for these methods, facilitating
 * the filtering and searching of wine records based on user input.
 *
 * @author amc525, bir17, for21, hgr82, nsm96, the82
 */
public interface Filters {
    ComboBox<String> getCountryDropdown();
    ComboBox<String> getRegionDropdown();
    ComboBox<String> getVarietyDropdown();
    ComboBox<String> getYearMinDropdown();
    ComboBox<String> getYearMaxDropdown();
    TextField getPriceMinField();
    TextField getPriceMaxField();
    Label getErrorLabel();
    void executeSearch();
    void setRegionDisabled(boolean state);
    void setErrorLabelVisibility(boolean state);
    List<String> getPreviousParameters();
}