package seng202.team4.services;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import seng202.team4.gui.WineGuideController;
import seng202.team4.models.WineCharacteristic;
import seng202.team4.models.WineType;
import seng202.team4.repository.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Service to support the WineGuideController class with retrieval from the WineType database table.
 *
 * @author amc525, bir17, for21, hgr82, nsm96, the82
 */
public class WineGuideService {
    DatabaseManager manager = DatabaseManager.getInstance(false);
    private static final Logger log = LogManager.getLogger(WineGuideController.class);

    /**
     * Queries database to retrieve the tuple of the given wine type.
     * @param name Name of the wine type (e.g. 'Riesling')
     * @return A WineType record containing the name, pronunciation, description, colour and recommended food pairings.
     */
    public WineType getWineType(String name) {
        
        String query = "SELECT * FROM WineType WHERE WTName = ?;";
        WineType wineType = null;
        ResultSet rs;
        try (Connection conn = manager.connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, name);
            rs = stmt.executeQuery();

            if (rs != null && rs.next()) {
                String pronunciation = rs.getString("Pronunciation");
                String description = rs.getString("Description");
                String tryWith = rs.getString("TryWith");
                String colour = rs.getString("Colour");

                wineType = new WineType(name, pronunciation, description, tryWith, colour);
            } else {
                log.error("WineType is null");
            }
        } catch (SQLException e) {
            log.error("Error occurred while searching", e);
        }
        return wineType;
    }

    /**
     * Queries database to retrieve the tuple of the given wine characteristic.
     * @param name Name of the wine characteristic (e.g. 'Sweet vs Dry')
     * @return A WineCharacteristic record containing two paragraphs of information and examples of the characteristic.
     */
    public WineCharacteristic getWineCharacteristic(String name) {

        String query = "SELECT * FROM WineCharacteristic WHERE WCName = ?;";
        WineCharacteristic wineCharacteristic = null;
        ResultSet rs;
        try (Connection conn = manager.connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, name);
            rs = stmt.executeQuery();

            if (rs != null && rs.next()) {
                String definition = rs.getString("Definition");
                String secondaryInfo = rs.getString("SecondaryInfo");
                String examples = rs.getString("Examples");

                wineCharacteristic = new WineCharacteristic(name, definition, secondaryInfo, examples);
            } else {
                log.error("WineType is null");
            }
        } catch (SQLException e) {
            log.error("Error occurred while searching", e);
        }
        return wineCharacteristic;
    }

}
