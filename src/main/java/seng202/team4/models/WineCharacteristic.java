package seng202.team4.models;

/**
 * A record representing a characteristic of wine.
 * @param name Name of the wine characteristic title as shown on the button (e.g. "Sweet vs Dry", "What is Tannin?").
 * @param definition A detailed description of what the wine characteristic refers to.
 * @param secondaryInfo Additional information or clarification about the characteristic.
 * @param examples Examples illustrating the characteristic in different wines.
 *
 * @author amc525, bir17, for21, hgr82, nsm96, the82
 */
public record WineCharacteristic(String name, String definition, String secondaryInfo, String examples) {
}
