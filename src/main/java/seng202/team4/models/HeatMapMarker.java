package seng202.team4.models;

public class HeatMapMarker extends Position{
    private double intensity;
    public HeatMapMarker(double latitude, double longitude, double intensity) {
        super(latitude, longitude);
        this.intensity = intensity;
    }
    public double getIntensity() {
        return intensity;
    }

    @Override
    public String toString() {
        return "HeatMapMarker{" +
                "intensity=" + intensity + " latitude= " +latitude+ " longitude=" + longitude +
                '}';
    }
}
