package seng202.team4.models;

import java.util.Objects;

public class Winery {
    private String name;
    private String country;
    private double latitude;
    private double longitude;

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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Winery winery = (Winery) o;
        return Double.compare(latitude, winery.latitude) == 0 && Double.compare(longitude, winery.longitude) == 0 && Objects.equals(name, winery.name);
    }

}
