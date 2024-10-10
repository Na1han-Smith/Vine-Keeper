package seng202.team4.services;

import javafx.beans.value.ChangeListener;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.scene.control.TextFormatter;
import seng202.team4.exceptions.InvalidParameterException;
import seng202.team4.gui.InputFilterController;
import seng202.team4.gui.TableViewController;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.UnaryOperator;

public class FilterService {

    private final Filters filters;  // set to either TableViewController or DataVisualisationController instance
    private final TableViewService tableViewService;
    private final LocationService locationService;
    private final WineService wineService;
    private ChangeListener<String> countryListener;
    private ChangeListener<String> regionListener;
    private ChangeListener<String> varietyListener;
    private ChangeListener<String> yearMinListener;
    private ChangeListener<String> yearMaxListener;


    /**
     * Constructor for FilterService for setting up service instances
     * @param controller The controller that uses FilterService, which must implement the Filters
     */
    public FilterService(Filters controller) {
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
        System.out.println(parameters);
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
                Object sortOption = ((TableViewController) filters).getSortByDropdown().getValue();
/*                if (sortOption != null && !Objects.equals(sortOption.toString(), "None")) {
                    parameters.set(8, sortOption.toString());  // Index 8: sorting
                }*/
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
            if (newText.matches("^\\d*$")) {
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
/*        filters.getCountryDropdown().setOnAction(event -> {
            try {
                tableViewService.validateCountry(filters.getCountryDropdown().getValue());
                filters.setRegionDisabled(false);
            } catch (InvalidParameterException e) {
                filters.setRegionDisabled(true);
            }
            ObservableList<String> regions = FXCollections.observableArrayList(locationService.getRegions(filters.getCountryDropdown().getEditor().getText()));
            Collections.sort(regions);
            FilteredList<String> filteredRegions = new FilteredList<String>(regions);
            filters.getRegionDropdown().getEditor().textProperty().addListener(new InputFilterController(filters.getRegionDropdown(), filteredRegions));
            filters.getRegionDropdown().setItems(filteredRegions);
        });*/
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
        countryListener = (observable, oldValue, newValue) -> {
            if (newValue == null || newValue.isEmpty()) {
                filters.getCountryDropdown().setValue("");
/*                ArrayList<String> databseCountries = locationService.getCountries();
                ArrayList<String> countries = new ArrayList<>();
                countries.add("Any Country");
                countries.addAll(databseCountries);
                ObservableList<String> countriesList = FXCollections.observableArrayList(countries);
                FilteredList<String> filteredCountries = new FilteredList<String>(countriesList);
                filters.getCountryDropdown().getEditor().textProperty().addListener(new InputFilterController(filters.getCountryDropdown(), filteredCountries));
                filters.getCountryDropdown().setItems(filteredCountries);*/
           } else {
                setRegionFilter();
            }
            ((TableViewController) filters).onFilterChange();  // Notify controller to check parameters and execute search if necessary
        };
        filters.getCountryDropdown().getSelectionModel().selectedItemProperty().addListener(countryListener);

        //Region Listener
        regionListener = (observable, oldValue, newValue) -> {
            if (newValue == null || newValue.isEmpty()) {
                filters.getRegionDropdown().setValue("");
            }
            ((TableViewController) filters).onFilterChange();
        };
        filters.getRegionDropdown().getSelectionModel().selectedItemProperty().addListener(regionListener);

        //Variety Listener
        varietyListener = (observable, oldValue, newValue) -> {
            if (newValue == null || newValue.isEmpty()) {
                filters.getVarietyDropdown().setValue("");
            }
            ((TableViewController) filters).onFilterChange();
        };
        filters.getVarietyDropdown().getSelectionModel().selectedItemProperty().addListener(varietyListener);

        //Year Minimum Listener
        yearMinListener = (observable, oldValue, newValue) -> {
            if (newValue == null || newValue.isEmpty()) {
                filters.getYearMinDropdown().setValue(""); // Reset to empty
            }
            ((TableViewController) filters).onFilterChange();  // Centralized change handling
        };
        filters.getYearMinDropdown().getSelectionModel().selectedItemProperty().addListener(yearMinListener);

        //Year Maximum Listener
        yearMaxListener = (observable, oldValue, newValue) -> {
            if (newValue == null || newValue.isEmpty()) {
                filters.getYearMaxDropdown().setValue(""); // Reset to empty
            }
            ((TableViewController) filters).onFilterChange();  // Centralized change handling
        };
        filters.getYearMaxDropdown().getSelectionModel().selectedItemProperty().addListener(yearMaxListener);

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
        filters.getPriceMinField().setText("");
        filters.getPriceMaxField().setText("");
        filters.getRegionDropdown().setValue("");
        filters.getVarietyDropdown().setValue("");
        filters.getYearMinDropdown().setValue("");
        filters.getYearMaxDropdown().setValue("");
        filters.getCountryDropdown().setValue("");
    }

    public void detachFilterListeners() {
        filters.getCountryDropdown().getSelectionModel().selectedItemProperty().removeListener(countryListener);
        filters.getRegionDropdown().getSelectionModel().selectedItemProperty().removeListener(regionListener);
        filters.getVarietyDropdown().getSelectionModel().selectedItemProperty().removeListener(varietyListener);
        filters.getYearMinDropdown().getSelectionModel().selectedItemProperty().removeListener(yearMinListener);
        filters.getYearMaxDropdown().getSelectionModel().selectedItemProperty().removeListener(yearMaxListener);
    }

}

