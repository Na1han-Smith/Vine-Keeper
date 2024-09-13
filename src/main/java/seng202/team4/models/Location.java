package seng202.team4.models;

public class Location {
    private String country;
    private String region;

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
