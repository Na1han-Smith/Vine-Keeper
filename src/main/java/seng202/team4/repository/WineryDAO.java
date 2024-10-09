package seng202.team4.repository;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import seng202.team4.models.Winery;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * An implementation of the DAOInterface designed to access and manipulate
 * database information related to a Winery
 * */
public class WineryDAO implements DAOInterface<Winery, String>{
    private static final Logger log = LogManager.getLogger(LocationDAO.class);
    DatabaseManager manager = DatabaseManager.getInstance(false);

    /**
     * Retrieves a batch of wineries based on the specified country.
     *
     * @param parameters A list containing the country name.
     * @return A list of wineries located in the specified country, or empty list if an error occurs.
     */
    @Override
    public List<Winery> getBatch(List<String> parameters) {
        String selectStatement = "SELECT * FROM Wineries WHERE country=?";
        PreparedStatement pstmt;

        try (Connection conn = manager.connect()) {
            pstmt = conn.prepareStatement(selectStatement);
            pstmt.setString(1, parameters.getFirst());
            ResultSet rs = pstmt.executeQuery();
            ArrayList<Winery> wineries = new ArrayList<>();
            Winery winery;
            while (rs.next()) {
                winery = new Winery(rs.getString("Name"), rs.getString("Country"), rs.getDouble("Latitude"), rs.getDouble("Longitude"));
                wineries.add(winery);
            }
            return wineries;
        } catch (SQLException e) {
            log.error("Error occurred while retrieving wineries " + e);
        }
        return List.of();
    }

    /**
     * Retrieves a single winery based on its name.
     *
     * @param name The name of the winery to retrieve.
     * @return The winery object if found, or null if not found or an error occurs.
     */
    @Override
    public Winery getOne(String name) {
        String selectStatement = "SELECT * FROM Wineries WHERE Name=?";
        try (Connection conn = manager.connect();
             PreparedStatement pstmt = conn.prepareStatement(selectStatement)) {
            pstmt.setString(1, name);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new Winery(rs.getString("Name"), rs.getString("Country"), rs.getDouble("Latitude"), rs.getDouble("Longitude"));            }
        } catch (SQLException e) {
            log.error("Error occurred when retrieving winery", e);
        }
        return new Winery("Not Found", "Not Found", 0d, 0d);
    }

    /**
     * Adds a new winery to the database.
     *
     * @param entry The winery object to add.
     * @return True if the winery was added successfully, false otherwise.
     */
    @Override
    public boolean add(Winery entry) {
        String sql = "INSERT INTO Wineries (Name, Country, Latitude, Longitude) VALUES (?, ?, ?, ?)";

        try (Connection conn = manager.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, entry.getName());
            pstmt.setString(2, entry.getCountry());
            pstmt.setDouble(3, entry.getLatitude());
            pstmt.setDouble(4, entry.getLongitude());
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            log.error("Error occurred when adding winery to winery table", e);
        }
        return false;
    }

    /**
     * Deletes a winery from the database based on its name.
     *
     * @param name The name of the winery to delete.
     * @return True if the winery was deleted successfully, false otherwise.
     */
    @Override
    public boolean delete(String name) {
        String sql = "DELETE FROM Wineries WHERE Name=?";

        try (Connection conn = manager.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            log.error("Error occurred while deleting location with ID {}", name, e);
        }
        return false;
    }
    /**
     * NOT IMPLEMENTED. Only present as it is specified in the DAOInterface but
     * not require for app functionality.
     *
     * @param name  The name of the winery to update.
     * @param entry The winery object containing updated information.
     */
    @Override
    public int update(String name, Winery entry) {
        return 0;
    }
}
