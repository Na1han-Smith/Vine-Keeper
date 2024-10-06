package seng202.team4.services;

import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public interface Filters {
    ComboBox<String> getCountryDropdown();
    ComboBox<String> getRegionDropdown();
    ComboBox<String> getVarietyDropdown();
    ComboBox<String> getYearMinDropdown();
    ComboBox<String> getYearMaxDropdown();
    TextField getPriceMinField();
    TextField getPriceMaxField();
    void setIsNewSearch(boolean state);
    Label getErrorLabel();
    void executeSearch();
    int getBatchNumber();
    void setRegionDisabled(boolean state);
    void setErrorLabelVisibility(boolean state);
}