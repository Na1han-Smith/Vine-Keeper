package seng202.team4.services;

import seng202.team4.exceptions.InvalidParameterException;

import java.util.ArrayList;
import java.util.List;

public class TableViewService {
    private LocationService locationService;

    public TableViewService () {
        locationService = new LocationService();
    }
    public String validateCountry(Object country) throws InvalidParameterException{
        if (country != null && !country.toString().isBlank()) {
            if (locationService.getCountries().contains(country.toString())) {
                return country.toString();
            }  else {
                throw new InvalidParameterException("Please enter a valid country or select one from the dropdown.");
            }
        }
        throw new InvalidParameterException("dsg");
    }

    public String validateRegion(Object region, String country) throws InvalidParameterException{
        if (region != null && !region.toString().isBlank()) {
            if (locationService.getRegions(country).contains(region.toString())) {
                return region.toString();
            }  else {
                throw new InvalidParameterException("Please enter a valid region or select one from the dropdown.");
            }
        }
        return null;
    }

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
