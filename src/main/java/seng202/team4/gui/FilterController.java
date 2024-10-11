package seng202.team4.gui;

import javafx.beans.value.ChangeListener;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.scene.control.TextFormatter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import seng202.team4.exceptions.InvalidParameterException;
import seng202.team4.services.Filters;
import seng202.team4.services.LocationService;
import seng202.team4.services.TableViewService;
import seng202.team4.services.WineService;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.UnaryOperator;

/**
 * The FilterController class manages filtering logic for a wine search application.
 * It provides methods to collect, validate, and restore filter parameters based on user input.
 * The service integrates with various controller classes that implement the Filters interface.
 *
 * @author amc525, bir17, for21, hgr82, nsm96, the82
 */
public class FilterController {

    private final Filters filters;  // set to either TableViewController or DataVisualisationController instance
    private final TableViewService tableViewService;
    private final LocationService locationService;
    private final WineService wineService;
    private static final Logger log = LogManager.getLogger(FilterController.class);
    private ChangeListener<String> countryListener;
    private ChangeListener<Boolean> countryFocusListener;
    private ChangeListener<String> regionListener;
    private ChangeListener<Boolean> regionFocusListener;
    private ChangeListener<String> varietyListener;
    private ChangeListener<Boolean> varietyFocusListener;
    private ChangeListener<String> yearMinListener;
    private ChangeListener<Boolean> yearMinFocusListener;
    private ChangeListener<String> yearMaxListener;
    private ChangeListener<Boolean> yearMaxFocusListener;

    /**
     * Constructor for FilterController for setting up service instances
     * @param controller The controller that uses FilterController, which must implement the Filters
     */
    public FilterController(Filters controller) {
        this.filters = controller;
        tableViewService = new TableViewService(new LocationService(), new WineService());
        locationService = new LocationService();
        wineService = new WineService();
    }

    /**
     * Collects and validates parameters from various UI fields.
     * Throws {@link InvalidParameterException} if any validation fails,
     * @return A {@code List<String>} of valid parameters.
     * In the form [searchBar, country, region, variety, yearMin, yearMax, priceMin, priceMax, sortBy]
     * @throws InvalidParameterException If validation fails.
     */
    public List<String> collateParameters() throws InvalidParameterException {
        filters.setErrorLabelVisibility(false);
        int expectedLength = 8;
        List<String> parameters = new ArrayList<>(Collections.nCopies(expectedLength, null));
        Object country = filters.getCountryDropdown().getValue();
        Object region = filters.getRegionDropdown().getValue();
        Object variety = filters.getVarietyDropdown().getValue();
        Object yearMin = filters.getYearMinDropdown().getValue();
        Object yearMax = filters.getYearMaxDropdown().getValue();
        String priceMin = filters.getPriceMinField().getText();
        String priceMax = filters.getPriceMaxField().getText();
        String validCountry;
        String validRegion = null;
        String validVariety;
        List<String> yearRange;
        List<String> priceRange;

        try {
            if (filters instanceof TableViewController) {
                if (!((TableViewController) filters).getSearchField().getText().isBlank()) {
                    parameters.set(0, ((TableViewController) filters).getSearchField().getText());  // Index 0: search bar
                }
            }
            if (country == "Any Country" || country == "") {
                filters.setRegionDisabled(true);
            }
            validCountry = tableViewService.validateCountry(country);
            if (validCountry != null) {
                validRegion = tableViewService.validateRegion(region, country.toString());
            }
            validVariety = tableViewService.validateVariety(variety);
            yearRange = tableViewService.validateYearRange(yearMin, yearMax);
            priceRange = tableViewService.validatePriceRange(priceMin, priceMax);
        } catch (InvalidParameterException e) {
            filters.setErrorLabelVisibility(true);
            filters.getErrorLabel().setText(e.getMessage());
            throw new InvalidParameterException(e.getMessage());
        }
        parameters.set(1, validCountry);  // Index 1: Country
        parameters.set(2, validRegion);   // Index 2: Region
        parameters.add(3, validVariety);  // Index 3: Variety
        if (!yearRange.isEmpty()) {
            parameters.set(4, yearRange.get(0));  // Index 4: Min Vintage
            if (yearRange.size() > 1) {
                parameters.set(5, yearRange.get(1));  // Index 5: Max Vintage
            }
        }
        if (!priceRange.isEmpty()) {
            parameters.set(6, priceRange.get(0));  // Index 6: Min Price
            if (priceRange.size() > 1) {
                parameters.set(7, priceRange.get(1));  // Index 7: Max Price
            }
        }
        return parameters;
    }

    /**
     * Restores the filter settings from a given list of parameters.
     * @param parameters A list of parameters to restore, in the form
     *                  [searchBar, country, region, variety, yearMin, yearMax, priceMin, priceMax].
     */
    public void restoreFilters(List<String> parameters) {
    if (!Objects.equals(parameters.get(1), "") || (!Objects.equals(parameters.get(1), null))){
        filters.getCountryDropdown().setValue(parameters.get(1));
    }
    if (!Objects.equals(parameters.get(2), "") || (!Objects.equals(parameters.get(2), null))){
        filters.getRegionDropdown().setValue(parameters.get(2));
    }
    if (!Objects.equals(parameters.get(3), "") || (!Objects.equals(parameters.get(3), null))){
        filters.getVarietyDropdown().setValue(parameters.get(3));
    }
    if (!Objects.equals(parameters.get(4), "") || (!Objects.equals(parameters.get(4), null))){
        filters.getYearMinDropdown().setValue(parameters.get(4));
    }
    if (!Objects.equals(parameters.get(5), "") || (!Objects.equals(parameters.get(5), null))){
        filters.getYearMaxDropdown().setValue(parameters.get(5));
    }
    if (!Objects.equals(parameters.get(6), "") || (!Objects.equals(parameters.get(6), null))){
        filters.getPriceMinField().setText(parameters.get(6));
    }
    if (!Objects.equals(parameters.get(7), "") || (!Objects.equals(parameters.get(7), null))){
        filters.getPriceMaxField().setText(parameters.get(7));
    }
    try {
        tableViewService.validateCountry(filters.getCountryDropdown().getValue());
        filters.getRegionDropdown().setDisable(filters.getCountryDropdown().getValue() == null);
    } catch (InvalidParameterException e) {
        filters.setRegionDisabled(true);
    }
}

    /**
     * Adds the text formatters to the price fields to
     * only allow no input or standard price format eg 1.12, 1 and 1.
     */
    public void addPriceFormatters() {
        // Create a filter that only allows digits and a single decimal point
        UnaryOperator<TextFormatter.Change> priceFilter = change -> {
            String newText = change.getControlNewText();
            // Regular expression allows digits, optional decimal point, and up to two decimal places
            if (newText.matches("|\\d+(\\.\\d{0,2})?|\\.\\d{1,2}")) {
                return change; // Accept input if it matches the pattern
            }
            return null; // Reject invalid input
        };
        // Create text formatters using the price filter
        TextFormatter<String> priceMinTextFormatter = new TextFormatter<>(priceFilter);
        TextFormatter<String> priceMaxTextFormatter = new TextFormatter<>(priceFilter);
        // Set the text formatters to the respective text fields
        filters.getPriceMinField().setTextFormatter(priceMinTextFormatter);
        filters.getPriceMaxField().setTextFormatter(priceMaxTextFormatter);
    }

    public void addYearFormatters() {
        // Create a filter that only allows digits
        UnaryOperator<TextFormatter.Change> yearFilter = change -> {
            String newText = change.getControlNewText();
            // Regular expression allows digits, optional decimal point, and up to two decimal places
            if (newText.matches("^\\d{0,4}$")) {
                return change; // Accept input if it matches the pattern
            }
            return null; // Reject invalid input
        };
        // Create text formatters using the price filter
        TextFormatter<String> yearMinTextFormatter = new TextFormatter<>(yearFilter);
        TextFormatter<String> yearMaxTextFormatter = new TextFormatter<>(yearFilter);
        // Set the text formatters to the respective text fields
        filters.getYearMinDropdown().getEditor().setTextFormatter(yearMinTextFormatter);
        filters.getYearMaxDropdown().getEditor().setTextFormatter(yearMaxTextFormatter);
    }

    /**
     * Sets the filtered lists for the editable dropdowns and
     */
    public void setFilteredLists() {
        ArrayList<String> databseCountries = locationService.getCountries();
        ArrayList<String> countries = new ArrayList<>();
        countries.add("Any Country");
        Collections.sort(databseCountries);
        countries.addAll(databseCountries);
        ObservableList<String> countriesList = FXCollections.observableArrayList(countries);
        FilteredList<String> filteredCountries = new FilteredList<String>(countriesList);
        filters.getCountryDropdown().getEditor().textProperty().addListener(new InputFilterController(filters.getCountryDropdown(), filteredCountries));
        filters.getCountryDropdown().setItems(filteredCountries);


        ObservableList<String> wineVarieties = FXCollections.observableArrayList(wineService.getVarieties());
        Collections.sort(wineVarieties);
        FilteredList<String> filteredVarieties = new FilteredList<String>(wineVarieties);
        filters.getVarietyDropdown().getEditor().textProperty().addListener(new InputFilterController(filters.getVarietyDropdown(), filteredVarieties));
        filters.getVarietyDropdown().setItems(filteredVarieties);

        ObservableList<String> years = FXCollections.observableArrayList(wineService.getVintageRange());

        FilteredList<String> filteredYearMax = new FilteredList<String>(years);
        filters.getYearMaxDropdown().getEditor().textProperty().addListener(new InputFilterController(filters.getYearMaxDropdown(), filteredYearMax));
        filters.getYearMaxDropdown().setItems(filteredYearMax);

        FilteredList<String> filteredYearMin = new FilteredList<String>(years);
        filters.getYearMinDropdown().getEditor().textProperty().addListener(new InputFilterController(filters.getYearMinDropdown(), filteredYearMin));
        filters.getYearMinDropdown().setItems(filteredYearMin);
    }


    /**
     * Creates action events for filters, executing applyFilters if dropdown detects a change
     * Country also resets the Region and remaining filters so validation passes.
     */
    public void checkFilters() {
        //Country Listener
        filters.getCountryDropdown().getSelectionModel().selectedItemProperty().addListener(countryListener = (observable, oldValue, newValue) -> {
            if (newValue == null || newValue.isEmpty()) {
                filters.getCountryDropdown().setValue(""); // Reset to empty
            } else {
                setRegionFilter(); // Update related filter if needed
                onFilterChange(); // Trigger search when an item is selected
            }
        });

        // Country Dropdown - Focus Listener (Trigger Search when focus is lost)
        filters.getCountryDropdown().getEditor().focusedProperty().addListener(countryFocusListener = (observable, wasFocused, isFocused) -> {
            if (!isFocused) {
                String currentText = filters.getCountryDropdown().getEditor().getText();
                if (currentText == null || currentText.isEmpty()) {
                    filters.getCountryDropdown().setValue(""); // Set value to null to ensure no item is selected
                }
                onFilterChange();
            }
        });

        //Region Listener
        filters.getRegionDropdown().getSelectionModel().selectedItemProperty().addListener(regionListener = (observable, oldValue, newValue) -> {
            if (newValue == null || newValue.isEmpty()) {
                filters.getRegionDropdown().setValue(""); // Reset to empty
            } else {
                onFilterChange(); // Trigger search when an item is selected
            }
        });

        // Region Dropdown - Focus Listener (Trigger Search when focus is lost)
        filters.getRegionDropdown().getEditor().focusedProperty().addListener(regionFocusListener = (observable, wasFocused, isFocused) -> {
            if (!isFocused) {
                String currentText = filters.getRegionDropdown().getEditor().getText();
                if (currentText == null || currentText.isEmpty()) {
                    filters.getRegionDropdown().setValue(""); // Set value to null to ensure no item is selected
                }
                onFilterChange();
            }
        });

        // Variety Listener
        filters.getVarietyDropdown().getSelectionModel().selectedItemProperty().addListener(varietyListener = (observable, oldValue, newValue) -> {
            if (newValue == null || newValue.isEmpty()) {
                filters.getVarietyDropdown().setValue(""); // Reset to empty
            } else {
                onFilterChange(); // Trigger search when an item is selected
            }
        });

        // Variety Dropdown - Focus Listener (Trigger Search when focus is lost)
        filters.getVarietyDropdown().getEditor().focusedProperty().addListener(varietyFocusListener = (observable, wasFocused, isFocused) -> {
            if (!isFocused) {
                String currentText = filters.getVarietyDropdown().getEditor().getText();
                if (currentText == null || currentText.isEmpty()) {
                    filters.getVarietyDropdown().setValue(""); // Set value to null to ensure no item is selected
                }
                onFilterChange();
            }
        });

        // Year Minimum Listener
        filters.getYearMinDropdown().getSelectionModel().selectedItemProperty().addListener(yearMinListener = (observable, oldValue, newValue) -> {
            if (newValue == null || newValue.isEmpty()) {
                filters.getYearMinDropdown().setValue(""); // Reset to empty
            } else {
                onFilterChange();  // Centralized change handling
            }
        });

        // Year Minimum Dropdown - Focus Listener (Trigger Search when focus is lost)
        filters.getYearMinDropdown().getEditor().focusedProperty().addListener(yearMinFocusListener = (observable, wasFocused, isFocused) -> {
            if (!isFocused) {
                String currentText = filters.getYearMinDropdown().getEditor().getText();
                if (currentText == null || currentText.isEmpty()) {
                    filters.getYearMinDropdown().setValue(""); // Set value to null to ensure no item is selected
                }
                onFilterChange();
            }
        });

        // Year Maximum Listener
        filters.getYearMaxDropdown().getSelectionModel().selectedItemProperty().addListener(yearMaxListener = (observable, oldValue, newValue) -> {
            if (newValue == null || newValue.isEmpty()) {
                filters.getYearMaxDropdown().setValue(""); // Reset to empty
            } else {
                onFilterChange();  // Centralized change handling
            }
        });

        // Year Maximum Dropdown - Focus Listener (Trigger Search when focus is lost)
        filters.getYearMaxDropdown().getEditor().focusedProperty().addListener(yearMaxFocusListener = (observable, wasFocused, isFocused) -> {
            if (!isFocused) {
                String currentText = filters.getYearMaxDropdown().getEditor().getText();
                if (currentText == null || currentText.isEmpty()) {
                    filters.getYearMaxDropdown().setValue(""); // Set value to null to ensure no item is selected
                }
                onFilterChange();
            }
        });
    }

    /**
     * Sets the region filter based on the selected country and updates the dropdown box.
     */
    public void setRegionFilter() {
        try {
            tableViewService.validateCountry(filters.getCountryDropdown().getValue());
            filters.setRegionDisabled(false);
            ArrayList<String> databaseRegions = locationService.getRegions(filters.getCountryDropdown().getEditor().getText());
            ArrayList<String> regions = new ArrayList<>();
            regions.add("Any Region");
            Collections.sort(databaseRegions);
            regions.addAll(databaseRegions);
            ObservableList<String> regionsList = FXCollections.observableArrayList(regions);
            FilteredList<String> filteredRegions = new FilteredList<String>(regionsList);
            filters.getRegionDropdown().getEditor().textProperty().addListener(new InputFilterController(filters.getRegionDropdown(), filteredRegions));
            filters.getRegionDropdown().setItems(filteredRegions);
        } catch (InvalidParameterException e) {
            filters.setRegionDisabled(true);
        }
    }

    /**
     * Resets several dropdown box filters, also setting region to disable.
     */
    public void resetFilters() {
        filters.setRegionDisabled(true);
        filters.getPriceMinField().setText(null);
        filters.getPriceMaxField().setText(null);
        filters.getRegionDropdown().setValue(null);
        filters.getVarietyDropdown().setValue(null);
        filters.getYearMinDropdown().setValue(null);
        filters.getYearMaxDropdown().setValue(null);
        filters.getCountryDropdown().setValue(null);
    }

    public void detachFilterListeners() {
        filters.getCountryDropdown().getSelectionModel().selectedItemProperty().removeListener(countryListener);
        filters.getCountryDropdown().getEditor().focusedProperty().removeListener(countryFocusListener);
        filters.getRegionDropdown().getSelectionModel().selectedItemProperty().removeListener(regionListener);
        filters.getRegionDropdown().getEditor().focusedProperty().removeListener(regionFocusListener);
        filters.getVarietyDropdown().getSelectionModel().selectedItemProperty().removeListener(varietyListener);
        filters.getVarietyDropdown().getEditor().focusedProperty().removeListener(varietyFocusListener);
        filters.getYearMinDropdown().getSelectionModel().selectedItemProperty().removeListener(yearMinListener);
        filters.getYearMinDropdown().getEditor().focusedProperty().removeListener(yearMinFocusListener);
        filters.getYearMaxDropdown().getSelectionModel().selectedItemProperty().removeListener(yearMaxListener);
        filters.getYearMaxDropdown().getEditor().focusedProperty().removeListener(yearMaxFocusListener);
    }

    /**
     * Method to handle changes in the filter selection.
     * It checks if the filter parameters have changed from the previous state, and if so,
     * it triggers a search based on the new parameters.
     * @throws InvalidParameterException if any filter parameters are invalid.
     */
    public void onFilterChange() {
        try {
            List<String> currentParameters = collateParameters();

            if (!currentParameters.equals(filters.getPreviousParameters())) {
                // Only execute a search if there are changes
                filters.executeSearch();
            }
        } catch (InvalidParameterException e) {
            // Handle validation errors if necessary
            log.error("Error occurred when searching due to invalid parameters", e);
        }
    }
}

