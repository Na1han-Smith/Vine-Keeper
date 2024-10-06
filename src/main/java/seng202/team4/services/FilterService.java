package seng202.team4.services;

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

    private Filters filters;  // set to either TableViewController or DataVisualisationController instance
    private TableViewService tableViewService;
    private LocationService locationService;
    private WineService wineService;


    /**
     * Constructor for FilterService for setting up service instances
     * @param controller The controller that uses FilterService, which must implement the Filters interface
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
     * In the form [batchNo, searchBar, country, region, variety, yearMin, yearMax, priceMin, priceMax, sortBy]
     * @throws InvalidParameterException If validation fails.
     */
    public List<String> collateParameters() throws InvalidParameterException{
        filters.setErrorLabelVisibility(false);
        List<String> parameters = new ArrayList<String>();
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
            parameters.add(String.valueOf(filters.getBatchNumber()));
            if (filters instanceof TableViewController) {
                Object sortOption = ((TableViewController) filters).getSortByDropdown().getValue();
                if (sortOption != null && !Objects.equals(sortOption.toString(), "None")) {
                    parameters.add(sortOption.toString());
                }
                if (!((TableViewController) filters).getSearchField().getText().isBlank()) {
                    parameters.add(((TableViewController) filters).getSearchField().getText());
                } else {
                    parameters.add(null);
                }
            }
            if (country == "Any Country") {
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
        parameters.add(validCountry);
        parameters.add(validRegion);
        parameters.add(validVariety);
        if (!yearRange.isEmpty()) {
            parameters.addAll(yearRange);
        } else {
            parameters.add(null);
            parameters.add(null);
        }
        if (!priceRange.isEmpty()) {
            parameters.addAll(priceRange);
        } else {
            parameters.add(null);
            parameters.add(null);
        }
        return parameters;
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
        filters.getCountryDropdown().setOnAction(event -> {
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
        });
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
        filters.getCountryDropdown().setOnAction(event -> {resetFilters(); setRegionFilter(); filters.setIsNewSearch(true); filters.executeSearch();});
        filters.getRegionDropdown().setOnAction(event -> {filters.setIsNewSearch(true); filters.executeSearch();});
        filters.getVarietyDropdown().setOnAction(event -> {filters.setIsNewSearch(true); filters.executeSearch();});
        filters.getYearMinDropdown().setOnAction(event -> {filters.setIsNewSearch(true); filters.executeSearch();});
        filters.getYearMaxDropdown().setOnAction(event -> {filters.setIsNewSearch(true); filters.executeSearch();});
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
        filters.getRegionDropdown().setValue(null);
        filters.getVarietyDropdown().setValue(null);
        filters.getYearMinDropdown().setValue(null);
        filters.getYearMaxDropdown().setValue(null);
    }
}