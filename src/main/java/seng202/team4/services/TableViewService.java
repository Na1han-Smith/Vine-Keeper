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
     * Validates the price range given minimum and maximum prices. Returns a list of strings
     * where the first is the min price and the second max price. If one of min or max is omitted then retrieves this from database.
     * Throws an InvalidParameterException if the maximum
     * price is less than the minimum price when both are provided.
     * @param priceMin the minimum price as a string
     * @param priceMax the maximum price as a string
     * @return {@code List<String>} representing valid prices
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
            if (priceMin != null && !priceMin.isBlank()) {
                validPrices.add(priceMin);
                validPrices.add(wineService.getPriceMinMax().get(1).toString());
            }
            if (priceMax != null && !priceMax.isBlank()) {
                validPrices.add(wineService.getPriceMinMax().get(0).toString());
                validPrices.add(priceMax);
            }
        }
        return validPrices;
    }

    /**
     * Validates the year range given minimum and maximum years. Returns a list of strings
     * where the first is the min year and the second max year. If one of min or max is omitted then retrieves this from database.
     * Throws an InvalidParameterException if the maximum
     * year is less than the minimum year when both are provided.
     * @param yearMin the minimum price as a string
     * @param yearMax the maximum price as a string
     * @return {@code List<String>} representing valid year range
     * @throws InvalidParameterException if the maximum year is less than the minimum year
     */
    public List<String> validateYearRange(Object yearMin, Object yearMax) throws InvalidParameterException {
        List<String> validYears = new ArrayList<>();
        String minString = (yearMin != null) ? yearMin.toString() : null;
        String maxString = (yearMax != null) ? yearMax.toString() : null;
        if (minString != null && !minString.isBlank() && maxString != null && !maxString.isBlank()) {
            try {
                int min = Integer.parseInt(minString);
                int max = Integer.parseInt(maxString);
                if (max < min) {
                    throw new InvalidParameterException("Maximum year should be greater than or equal to the minimum year.");
                }
                if (min > currentYear || max > currentYear) {
                    throw new InvalidParameterException("Years cannot be greater than the current year: " + currentYear);
                }
                validYears.add(minString);
                validYears.add(maxString);
                return validYears;
            } catch (NumberFormatException e) {
                throw new InvalidParameterException("Year values must be valid integers.");
            }
        } else {
            return partialYearRange(minString, maxString);
        }
    }

    /**
     * Generates a list of valid years within a specified range, using the provided minimum and maximum year strings.
     * The method ensures that the given year strings are valid, and handles cases where the provided years are
     * greater than the current year, or less than the oldest available year.
     * @param minString the minimum year as a string, may be null or blank
     * @param maxString the maximum year as a string, may be null or blank
     * @return the updated list of valid years, including the provided year range
     * @throws InvalidParameterException if the minimum or maximum year is greater than the current year
     */
    private List<String> partialYearRange(String minString, String maxString) throws InvalidParameterException {
        List<String> validYears = new ArrayList<>();
        if (minString != null && !minString.isBlank()) {
            int min = Integer.parseInt(minString);
            if (min > currentYear) {
                throw new InvalidParameterException("Minimum year cannot be greater than the current year: " + currentYear);
            }
            validYears.add(minString);
            validYears.add(Integer.toString(currentYear));
        }
        if (maxString != null && !maxString.isBlank()) {
            int minYear = wineService.getOldestYear();
            int max = Integer.parseInt(maxString);
            if (max > currentYear) {
                throw new InvalidParameterException("Maximum year cannot be greater than the current year: " + currentYear);
            }
            validYears.add(String.valueOf(minYear));
            validYears.add(maxString);
        }
        return validYears;
    }

}


