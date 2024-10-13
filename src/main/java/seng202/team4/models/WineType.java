package seng202.team4.models;

/**
 * The {@code WineType} class represents a wine type (e.g. Riesling) object
 * containing various attributes such as name, pronunciation, description, and tryWith.
 * It is used to store information on wine types for use in the wine guide.
 *
 * @author amc525, bir17, for21, hgr82, nsm96, the82
 */
public class WineType {
    private final String wineTypeName;
    private final String pronunciation;
    private final String description;
    private final String tryWith;
    private final String colour;

    /**
     * Constructor for creating a WineType object to use in WineGuideController
     * @param wineTypeName Name of wine type (e.g. "Riesling")
     * @param pronunciation How the wine type is pronounced (e.g. "Reese-ling")
     * @param description Description of the wine's taste, colour and origins.
     * @param tryWith Suggested meals or foods to pair the wine type with
     * @param colour Colour of wine (white or red)
     */
    public WineType(String wineTypeName, String pronunciation, String description, String tryWith, String colour) {
        this.wineTypeName = wineTypeName;
        this.pronunciation = pronunciation;
        this.description = description;
        this.tryWith = tryWith;
        this.colour = colour;
    }

    public String getWineTypeName() {
        return wineTypeName;
    }

    public String getPronunciation() {
        return pronunciation;
    }

    public String getDescription() {
        return description;
    }

    public String getTryWith() {
        return tryWith;
    }

    public String getColour() {
        return colour;
    }
}
