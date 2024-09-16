package seng202.team4.services;

import seng202.team4.exceptions.InvalidParameterException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Service class for handling validation related to country, region, variety, year and price range.
 */
public class TableViewService {
    private LocationService locationService;
    private WineService wineService;
    //Stubbed in so I can test the validation
    List<String> wineVarieties = Arrays.asList( // TODO remove when betBatch implemented
            "Chardonnay",
            "Sauvignon Blanc",
            "Riesling",
            "Pinot Grigio",
            "Gewürztraminer",
            "Merlot",
            "Cabernet Sauvignon",
            "Pinot Noir",
            "Syrah",
            "Zinfandel",
            "Malbec",
            "Tempranillo",
            "Chianti",
            "Sangiovese",
            "Grenache",
            "Shiraz",
            "Cabernet Franc",
            "Petite Sirah",
            "Barbera",
            "Nebbiolo",
            "Montepulciano"
    );

    /**
     * Constructs a new TableViewService with the specified LocationService. Dependancy injection used
     * for mocking in tests.
     *
     * @param locationService the LocationService used for fetching country and region data
     */
    public TableViewService(LocationService locationService, WineService wineService) {

        this.locationService = locationService;
        this.wineService = wineService;
    }

    /**
     * Validates if the given country is a valid country based on the list of countries
     * provided by the LocationService.
     *
     * @param country the country to validate
     * @return the valid country as a string
     * @throws InvalidParameterException if the country is invalid
     */
    public String validateCountry(Object country) throws InvalidParameterException {
        if (country != null && !country.toString().isBlank()) {
            if (locationService.getCountries().contains(country.toString())) {
                return country.toString();
            } else {
                throw new InvalidParameterException("Please enter a valid country or select one from the dropdown.");
            }
        }
        return null;
    }

    /**
     * Validates if the given region is a valid region within the specified country based on the
     * list of regions provided by the LocationService.
     *
     * @param region the region to validate
     * @param country the country to validate the region within
     * @return the valid region as a string, or null if the region is blank or null
     * @throws InvalidParameterException if the region is invalid
     */
    public String validateRegion(Object region, String country) throws InvalidParameterException {
        if (region != null && !region.toString().isBlank()) {
            if (locationService.getRegions(country).contains(region.toString())) {
                return region.toString();
            } else {
                throw new InvalidParameterException("Please enter a valid region or select one from the dropdown.");
            }
        }
        return null;
    }

    /**
     * Validates if the given variety is a valid variety based on the list of variety
     * provided by the WineDAO service.
     *
     * @param variety the country to validate
     * @return the valid variety  as a string
     * @throws InvalidParameterException if the country is invalid
     */
    public String validateVariety(Object variety) throws InvalidParameterException {
        if (variety != null && !variety.toString().isBlank()) {
            if (wineVarieties.contains(variety.toString())) {
                return variety.toString();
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
     *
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
                validPrices.add("");
            }
            if (priceMax != null && !priceMax.isBlank()) {
                validPrices.add("Min Price");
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
     *
     * @param yearMin the minimum price as a string
     * @param yearMax the maximum price as a string
     * @return {@code List<String>} representing valid year range
     * @throws InvalidParameterException if the maximum year is less than the minimum year
     */
    public List<String> validateYearRange(Object yearMin, Object yearMax) throws InvalidParameterException {
        List<String> validYears = new ArrayList<>();

        Integer currentYear = LocalDate.now().getYear();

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

            } catch (NumberFormatException e) {
                throw new InvalidParameterException("Year values must be valid integers.");
            }
        } else {
            if (minString != null && !minString.isBlank()) {
                int min = Integer.parseInt(minString);
                if (min > currentYear) {
                    throw new InvalidParameterException("Minimum year cannot be greater than the current year: " + currentYear);
                }
                validYears.add(minString);
                validYears.add(currentYear.toString());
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
        }

        return validYears;
    }
}
