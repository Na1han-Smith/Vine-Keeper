package seng202.team4.models;

/**
 * Model to contain latitude and longitude data
 *
 * @author amc525, bir17, for21, hgr82, nsm96, the82
 */
public class Position {
    protected double latitude;
    protected double longitude;

    public Position(double latitude, double longitude) {
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }
}
