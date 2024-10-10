package seng202.team4.models;

import java.util.Objects;

/**
 * The {@code Location} class represents a geographical location with a specific country and region.
 * This class is used for representing the location information related to a wine object.
 *
 * @author amc525, bir17, for21, hgr82, nsm96, the82
 */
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

    /**
     * Gets the region of the location.
     * @return the region of this location.
     */
    public String getRegion() {
        return region;
    }

    /**
     * Gets the country of the location.
     * @return the country of this location.
     */
    public String getCountry() {
        return country;
    }

    /**
     * Compares this {@code Location} to the specified object for equality.
     * Two {@code Location} objects are considered equal if they have the same country and region.
     * @param o the object to be compared for equality with this location.
     * @return {@code true} if the specified object is equal to this location; {@code false} otherwise.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Location location = (Location) o;
        return Objects.equals(country, location.country) && Objects.equals(region, location.region);
    }
}
