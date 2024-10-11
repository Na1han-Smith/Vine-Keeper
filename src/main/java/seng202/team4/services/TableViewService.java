package seng202.team4.services;

import seng202.team4.exceptions.InvalidParameterException;

import java.time.LocalDate;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Service class for handling validation related to country, region, variety, year and price range.
 *
 * @author amc525, bir17, for21, hgr82, nsm96, the82
 */
public class TableViewService {
    private final LocationService locationService;
    private final WineService wineService;
    public int currentYear = Year.now().getValue();

    /**
     * Constructs a new TableViewService with the specified LocationService. Dependancy injection used
     * for mocking in tests.
     * @param locationService the LocationService used for fetching country and region data
     */
    public TableViewService(LocationService locationService, WineService wineService) {

        this.locationService = locationService;
        this.wineService = wineService;
    }

    /**
     * Validates if the given country is a valid country based on the list of countries
     * provided by the LocationService.
     * Used by TableViewController to validate search and filter criteria.
     * @param country the country to validate
     * @return the valid country as a string
     * @throws InvalidParameterException if the country is invalid
     */
    public String validateCountry(Object country) throws InvalidParameterException {
        if (country != null && !country.toString().isBlank()) {
            if (Objects.equals(country.toString(), "Any Country") || Objects.equals(country.toString(), "")) {
                return null;
            }
            if (locationService.getCountries().contains(country.toString().trim())) {
                return country.toString().trim();
            } else {
                throw new InvalidParameterException("Please enter a valid country or select one from the dropdown.");
            }
        }
        return null;
    }

    /**
     * Validates if the given region is a valid region within the specified country based on the
     * list of regions provided by the LocationService.
     * Used by TableViewController to validate search and filter criteria.
     * @param region the region to validate
     * @param country the country to validate the region within
     * @return the valid region as a string, or null if the region is blank or null
     * @throws InvalidParameterException if the region is invalid
     */
    public String validateRegion(Object region, String country) throws InvalidParameterException {
        if (region != null && !region.toString().isBlank()) {
            if (Objects.equals(region.toString(), "Any Region")) {
                return null;
            }
            if (locationService.getRegions(country).contains(region.toString().trim())) {
                return region.toString().trim();
            } else {
                throw new InvalidParameterException("Please enter a valid region or select one from the dropdown.");
            }
        }
        return null;
    }

    /**
     * Validates if the given variety is a valid variety based on the list of variety
     * provided by the WineDAO service.
     * Used by TableViewController to validate search and filter criteria.
     * @param variety the variety to validate
     * @return the valid variety as a string
     * @throws InvalidParameterException if the variety is invalid
     */
    public String validateVariety(Object variety) throws InvalidParameterException {
        if (variety != null && !variety.toString().isBlank()) {
            if (wineService.getVarieties().contains(variety.toString().trim())) {
                return variety.toString().trim();
            } else {
                throw new InvalidParameterException("Please enter a valid variety or select one from the dropdown.");
            }
        }
        return null;
    }

    /**
     * Validates the price range given minimum and maximum prices
     * @param priceMin the minimum price as a string
     * @param priceMax the maximum price as a string
     * @return {@code List<String>} representing valid prices in format [min, max]
     * @throws InvalidParameterException if the maximum price is less than the minimum price
     */
    public List<String> validatePriceRange(String priceMin, String priceMax) throws InvalidParameterException {
        List<String> validPrices = new ArrayList<>();
        if (priceMin != null && !priceMin.isBlank() && priceMax != null && !priceMax.isBlank()) {
            double min = Double.parseDouble(priceMin);
            double max = Double.parseDouble(priceMax);
            if (max >= min) {
                validPrices.add(priceMin);
                validPrices.add(priceMax);
            } else {
                throw new InvalidParameterException("Maximum price should be greater than or equal to the minimum price.");
            }
        } else {
           validPrices = validateOnePriceMissing(priceMin, priceMax);
        }
        return validPrices;
    }

    public List<String> validateOnePriceMissing(String priceMin, String priceMax){
        List<String> validPrices = new ArrayList<>();

        if (priceMin != null && !priceMin.isBlank()) {
            validPrices.add(priceMin);
            validPrices.add(wineService.getPriceMinMax().get(1).toString());
        }
        if (priceMax != null && !priceMax.isBlank()) {
            validPrices.add(wineService.getPriceMinMax().get(0).toString());
            validPrices.add(priceMax);
        }

        return validPrices;
    }

    /**
     * Validates the year range given minimum and maximum years.
     * @param yearMin the minimum price as a string
     * @param yearMax the maximum price as a string
     * @return {@code List<String>} representing valid year range in format [min, max]
     * @throws InvalidParameterException if the maximum year is less than the minimum year
     */
    public List<String> validateYearRange(Object yearMin, Object yearMax) throws InvalidParameterException {
        List<String> validYears = new ArrayList<>();

        String minString = (yearMin != null) ? yearMin.toString() : null;
        String maxString = (yearMax != null) ? yearMax.toString() : null;

        if (minString != null && !minString.isBlank() && maxString != null && !maxString.isBlank()) { // both provided
            validYears = checkYearBounds(minString, maxString);
        } else if (minString != null && !minString.isBlank()) { // only min provided
                validYears = validateOnlyMin(minString);
        } else if (maxString != null && !maxString.isBlank()) { // only max provided
                validYears = validateOnlyMax(maxString);
        }
        return validYears;
    }

    /**
     * When two years are supplied checks max >= min and both min and max < current year
     * @param minString year from the min field
     * @param maxString year from the max field
     * @return List containing two valid years
     */
    private List<String> checkYearBounds(String minString, String maxString) throws InvalidParameterException{
        Integer min = Integer.parseInt(minString);
        Integer max = Integer.parseInt(maxString);
        List<String> validYears = new ArrayList<>();
        if (max < min) {
            throw new InvalidParameterException("Maximum year should be greater than or equal to the minimum year.");
        }

        if (min > currentYear || max > currentYear) {
            throw new InvalidParameterException("Years cannot be greater than the current year: " + currentYear);
        }

        validYears.add(min.toString());
        validYears.add(max.toString());
        return validYears;
    }

    /**
     * Performs validation in the case where the user only provides a min year
     * @param minString year from min field
     * @return valid min max year combo
     */
    private List<String> validateOnlyMin(String minString){
        List<String> validYears = new ArrayList<>();
        int min = Integer.parseInt(minString);
        if (min > currentYear) {
            throw new InvalidParameterException("Minimum year cannot be greater than the current year: " + currentYear);
        }

        validYears.add(minString);
        validYears.add(Integer.toString(currentYear));
        return validYears;
    }

    /**
     * Performs validation in the case where the user only provides a max year
     * @param maxString year from max field
     * @return valid min m,ax year combo
     */
    private List<String> validateOnlyMax(String maxString){
        List<String> validYears = new ArrayList<>();
        int minYear = wineService.getOldestYear();
        int max = Integer.parseInt(maxString);
        if (max > currentYear) {
            throw new InvalidParameterException("Maximum year cannot be greater than the current year: " + currentYear);
        }
        validYears.add(String.valueOf(minYear));
        validYears.add(maxString);
        return validYears;
    }
}
