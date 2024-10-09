package seng202.team4.models;

/**
 * Model to contain information about a winery
 */
public class Winery {
    private String name;
    private String country;
    private double latitude;
    private double longitude;

    /**
     * Constructor for winery model
     * @param name name of winery
     * @param country country winery is located
     * @param latitude winery latitude
     * @param longitude winery longitude
     */
    public Winery(String name, String country, double latitude, double longitude) {
        this.name = name;
        this.country = country;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getName() {
        return name;
    }

    public String getCountry() {
        return country;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

}
