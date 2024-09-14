package seng202.team4.services;

import seng202.team4.exceptions.InvalidParameterException;

import java.util.ArrayList;
import java.util.List;

/**
 * Service class for handling validation related to country, region, variety, year and price range.
 */
public class TableViewService {
    private LocationService locationService;

    /**
     * Constructs a new TableViewService with the specified LocationService. Dependancy injection used
     * for mocking in tests.
     *
     * @param locationService the LocationService used for fetching country and region data
     */
    public TableViewService(LocationService locationService) {
        this.locationService = locationService;
    }

    /**
     * Validates if the given country is a valid country based on the list of countries
     * provided by the LocationService. Returns the country as a string if valid; otherwise,
     * throws an InvalidParameterException.
     *
     * @param country the country to validate
     * @return the valid country as a string
     * @throws InvalidParameterException if the country is invalid or null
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
     * list of regions provided by the LocationService. Returns the region as a string if valid;
     * otherwise, throws an InvalidParameterException.
     *
     * @param region the region to validate
     * @param country the country to validate the region within
     * @return the valid region as a string, or null if the region is blank or null
     * @throws InvalidParameterException if the region is invalid or null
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
     * Validates the price range given minimum and maximum prices. Returns a list of strings
     * where the first is the minPrice and the second maxPrice. If one of min or max is omitted then retrieves this from database.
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
                validPrices.add("Max Price");
            }
            if (priceMax != null && !priceMax.isBlank()) {
                validPrices.add("Min Price");
                validPrices.add(priceMax);
            }
        }
        return validPrices;
    }
}
