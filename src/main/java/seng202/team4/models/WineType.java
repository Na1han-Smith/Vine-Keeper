package seng202.team4.models;

/**
 * A record representing a type of wine.
 * @param wineTypeName The name of the wine type (e.g. "Chardonnay").
 * @param pronunciation The phonetic pronunciation of the wine type (e.g. "Shar-dun-nay").
 * @param description A paragraph describing the wine type.
 * @param tryWith Suggested food pairings that complement the wine.
 * @param colour The colour of the wine (White or Red).
 *
 * @author amc525, bir17, for21, hgr82, nsm96, the82
 */
public record WineType(String wineTypeName, String pronunciation, String description, String tryWith, String colour) {
}
