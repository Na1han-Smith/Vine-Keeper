package seng202.team4.models;

/**
 * Extension of position class that contains intensity used for heatmap plotting
 *
 * @author amc525, bir17, for21, hgr82, nsm96, the82
 */
public class HeatMapMarker extends Position{
    private double intensity;

    /**
     * Constructs a HeatMapMarker with the specified parameters.
     * @param latitude The latitude of the heatmap marker
     * @param longitude The longitude of the heatmap marker
     * @param intensity The intensity level of the heatmap marker
     */
    public HeatMapMarker(double latitude, double longitude, double intensity) {
        super(latitude, longitude);
        this.intensity = intensity;
    }
    public double getIntensity() {
        return intensity;
    }
}
