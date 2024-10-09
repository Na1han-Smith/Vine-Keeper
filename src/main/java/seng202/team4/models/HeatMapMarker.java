package seng202.team4.models;

/**
 * Extension of position class that contains intensity used for heatmap plotting
 */
public class HeatMapMarker extends Position{
    private double intensity;

    public HeatMapMarker(double latitude, double longitude, double intensity) {
        super(latitude, longitude);
        this.intensity = intensity;
    }
    public double getIntensity() {
        return intensity;
    }
}
