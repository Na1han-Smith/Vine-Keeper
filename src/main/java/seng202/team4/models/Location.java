package seng202.team4.models;

public class Location {
    private final String country;
    private final String region;

    /**
     * Constructor for creating a wine object
     * @param country String that comes from a wine object
     * @param region String that comes from a wine object
     */
    public Location(String country, String region) {
        this.country = country;
        this.region = region;
    }

    public String getRegion() {
        return region;
    }

    public String getCountry() {
        return country;
    }
}
