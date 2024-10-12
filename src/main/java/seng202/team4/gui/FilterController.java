package seng202.team4.gui;

import com.sun.javafx.property.adapter.PropertyDescriptor;
import javafx.beans.value.ChangeListener;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextFormatter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import seng202.team4.exceptions.InvalidParameterException;
import seng202.team4.services.Filters;
import seng202.team4.services.LocationService;
import seng202.team4.services.TableViewService;
import seng202.team4.services.WineService;

import java.net.http.WebSocket;
import java.util.*;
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
    private Map<String, ChangeListener<String>> selectionListeners = new HashMap<>();
    private Map<String, ChangeListener<Boolean>> focusListeners = new HashMap<>();
    private ChangeListener<String> countryListener;
    private ChangeListener<Boolean> countryFocusListener;
    private boolean ignoreSelectionChange = false;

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
        int expectedLength = 7;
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

    /**
     * Ensures that entered years are between 0 and 4 and entering are only numeric characters
     */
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
        FilteredList<String> filteredCountries = new FilteredList<>(countriesList);
        filters.getCountryDropdown().getEditor().textProperty().addListener(new InputFilterController(filters.getCountryDropdown(), filteredCountries));
        filters.getCountryDropdown().setItems(filteredCountries);

        ObservableList<String> wineVarieties = FXCollections.observableArrayList(wineService.getVarieties());
        Collections.sort(wineVarieties);
        FilteredList<String> filteredVarieties = new FilteredList<>(wineVarieties);
        filters.getVarietyDropdown().getEditor().textProperty().addListener(new InputFilterController(filters.getVarietyDropdown(), filteredVarieties));
        filters.getVarietyDropdown().setItems(filteredVarieties);

        ObservableList<String> years = FXCollections.observableArrayList(wineService.getVintageRange());

        FilteredList<String> filteredYearMax = new FilteredList<>(years);
        filters.getYearMaxDropdown().getEditor().textProperty().addListener(new InputFilterController(filters.getYearMaxDropdown(), filteredYearMax));
        filters.getYearMaxDropdown().setItems(filteredYearMax);

        FilteredList<String> filteredYearMin = new FilteredList<>(years);
        filters.getYearMinDropdown().getEditor().textProperty().addListener(new InputFilterController(filters.getYearMinDropdown(), filteredYearMin));
        filters.getYearMinDropdown().setItems(filteredYearMin);

        filters.getCountryDropdown().getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null || newValue.isEmpty() || newValue.equals("Any Country")) {
                // Invalid country selection: clear and disable region dropdown
                filters.getRegionDropdown().setValue(""); // Reset to empty
                filters.setRegionDisabled(true); // Disable the region dropdown
            } else {
                // Valid country selection: enable and update region dropdown
                setRegionFilter();
            }
        });
    }
/**
 * Sets the region filter based on the selected country and updates the dropdown box.
 */

    public void setRegionFilter() {
        try {
            String selectedCountry = filters.getCountryDropdown().getValue();
            if (selectedCountry == null || selectedCountry.isEmpty() || selectedCountry.equals("Any Country")) {
                filters.setRegionDisabled(true);
                return;
            }
            tableViewService.validateCountry(selectedCountry);
            filters.setRegionDisabled(false);
            ArrayList<String> databaseRegions = locationService.getRegions(selectedCountry);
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
}
/*

    */
/**
     * Helper function for creating the dropdown listeners which creates the selection listener
     * @param dropdown A combo box from one of the pages which filters
     * @return A listener for a given dropdown so that it searches when an item is selected from the dropdown list
     *//*

    private ChangeListener<String> createSelectionListener(ComboBox<String> dropdown) {
        return (observable, oldValue, newValue) -> {
            if (newValue == null || newValue.isEmpty()) {
                dropdown.setValue(""); // Reset to empty
            } else {
                onFilterChange(); // Trigger search
            }
        };
    }

    */
/**
     * Helper function for creating the dropdown listeners which creates the focus listener
     * @param dropdown A combo box from one of the pages which filters
     * @return A listener for a given dropdown so that it searches when the combo box loses the users focus
     *//*

    private ChangeListener<Boolean> createFocusListener(ComboBox<String> dropdown) {
        return (observable, wasFocused, isFocused) -> {
            if (!isFocused) {
                String currentText = dropdown.getEditor().getText();
                if (currentText == null || currentText.isEmpty()) {
                    dropdown.setValue(""); // Reset to null if no item is selected
                }
                onFilterChange();
            }
        };
    }

    */
/**
     * Calls the function to set up the listeners for a combo box
     * @param key The category of the combo box which will be its key ion the hash map
     * @param dropdown A combo box from one of the pages which filters
     *//*

    private void setupDropdownListeners(String key, ComboBox<String> dropdown) {
        ChangeListener<String> selectionListener = createSelectionListener(dropdown);
        dropdown.getSelectionModel().selectedItemProperty().addListener(selectionListener);
        selectionListeners.put(key, selectionListener);

        ChangeListener<Boolean> focusListener = createFocusListener(dropdown);
        dropdown.getEditor().focusedProperty().addListener(focusListener);
        focusListeners.put(key, focusListener);
    }

    */
/**
     * Creates action events for filters, executing applyFilters if dropdown detects a change
     * Country also resets the Region and remaining filters so validation passes.
     *//*

    public void checkFilters() {
        setupDropdownListeners("region", filters.getRegionDropdown());
        setupDropdownListeners("variety", filters.getVarietyDropdown());
        setupDropdownListeners("yearMin", filters.getYearMinDropdown());
        setupDropdownListeners("yearMax", filters.getYearMaxDropdown());
        //Country Listener
        filters.getCountryDropdown().getSelectionModel().selectedItemProperty().addListener(countryListener = (observable, oldValue, newValue) -> {
            if (!filters.getCountryDropdown().isFocused()) {
                if (newValue == null || newValue.isEmpty()) {
                    filters.getCountryDropdown().setValue(""); // Reset to empty
                } else {
                    setRegionFilter(); // Update related filter if needed
                    onFilterChange(); // Trigger search
                }
            }
        });

        filters.getCountryDropdown().getEditor().focusedProperty().addListener(countryFocusListener = (observable, wasFocused, isFocused) -> {
            if (!isFocused) {
                String currentText = filters.getCountryDropdown().getEditor().getText();
                if (currentText == null || currentText.isEmpty()) {
                    filters.getCountryDropdown().setValue(""); // Reset to null if no item is selected
                }
                onFilterChange();
            }
        });
    }

    */
/**
     * Sets the region filter based on the selected country and updates the dropdown box.
     *//*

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

    */



/**
     * Removes the selection and focus listeners from the dropdowns so when resetting occurs multiple searches aren't done
     * @param key The key for the hash maps to select a certain combo boxes listeners
     * @param dropdown A combo box from one of the pages which filters
     *//*

    public void removeDropdownListeners(String key, ComboBox<String> dropdown) {
        // Remove selection listener
        ChangeListener<String> selectionListener = selectionListeners.get(key);
        if (selectionListener != null) {
            dropdown.getSelectionModel().selectedItemProperty().removeListener(selectionListener);
        }

        // Remove focus listener
        ChangeListener<Boolean> focusListener = focusListeners.get(key);
        if (focusListener != null) {
            dropdown.getEditor().focusedProperty().removeListener(focusListener);
        }
    }

    */
/**
     * Disables country listeners and calls function to turn off other combo boxes listeners
     *//*

    public void detachFilterListeners() {
        filters.getCountryDropdown().getSelectionModel().selectedItemProperty().removeListener(countryListener);
        filters.getCountryDropdown().getEditor().focusedProperty().removeListener(countryFocusListener);
        removeDropdownListeners("region", filters.getRegionDropdown());
        removeDropdownListeners("variety", filters.getVarietyDropdown());
        removeDropdownListeners("yearmin", filters.getYearMinDropdown());
        removeDropdownListeners("yearmax", filters.getYearMaxDropdown());
    }
*/
/*

    */
/**
     * Method to handle changes in the filter selection.
     * It checks if the filter parameters have changed from the previous state, and if so,
     * it triggers a search based on the new parameters.
     * @throws InvalidParameterException if any filter parameters are invalid.
     *//*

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

*/
