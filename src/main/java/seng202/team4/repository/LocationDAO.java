package seng202.team4.repository;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import seng202.team4.models.Location;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * An implementation of the DAOInterface designed to access and manipulate database information related to a country region pair
 */
public class LocationDAO implements DAOInterface<Location> {
    private static final Logger log = LogManager.getLogger(LocationDAO.class);
    DatabaseManager manager = DatabaseManager.getInstance(false);

    /**
     * Returns either all the countries in the Location table or all the regions from a certain country
     * @param parameters List of strings where the first entry decides whether all the countries are returned or the
     *                   regions for a country are returned. If country is what is being asked for then the second
     *                   parameter is the country being searched for.
     * @return A list of country region pairs
     */
    @Override
    public List<Location> getBatch(List<String> parameters) {
        String sqlRegion = "SELECT Country, Region FROM Location WHERE Country=?";
        String sqlCountry = "SELECT DISTINCT Country FROM Location";

        String request = parameters.get(0);
        PreparedStatement pstmt;

        try (Connection conn = manager.connect()) {
            if (Objects.equals(request, "Country")) {
                pstmt = conn.prepareStatement(sqlCountry);
            } else {
                pstmt = conn.prepareStatement(sqlRegion);
                pstmt.setString(1, parameters.get(1));
            }

            ResultSet rs = pstmt.executeQuery();
            ArrayList<Location> locations = new ArrayList<>();
            Location location;
            while (rs.next()) {
                if (Objects.equals(request, "Country")) {
                    location = new Location(rs.getString("Country"), "Filler");

                } else {
                    location = new Location(rs.getString("Country"), rs.getString("Region"));
                }
                locations.add(location);
            }
            return locations;
        } catch (SQLException e) {
            log.error("Error occurred while retrieving countries " + e);
        }
       return null;
    }

    /**
     * Gets the country region pair from the LocID from the Location table
     * @param id LocID for a country region pair from Location table
     * @return A country region pair
     */
    @Override
    public Location getOne(int id) {
        String sql = "SELECT Country, Region FROM Location WHERE LocID=?";

        try (Connection conn = manager.connect();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Location location = new Location(rs.getString("Country"), rs.getString("Region"));
                return location;
            }
        } catch (SQLException e) {
            log.error("Error occurred when adding location to location table", e);
        }
        return null;
    }

    /**
     * Adds a country region pair into the Location table
     * @param entry A location which is a country region pair to be added to the table
     * @return A boolean which is true if the amount of rows affected is 1 or more
     */
    @Override
    public boolean add(Location entry) {
        String sql = "INSERT INTO Location (Country, Region) VALUES (?, ?)";

        try (Connection conn = manager.connect();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, entry.getCountry());
            pstmt.setString(2, entry.getRegion());
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            log.error("Error occurred when adding location to location table", e);
        }
        return false;
    }

    /**
     * Deletes an item from the Location table
     * @param id id of the entry to be removed from the database
     * @return A boolean for if a row was deleted or not
     */
    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM Locatiom WHERE LocId=?";

        try (Connection conn = manager.connect();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            return rs.rowDeleted();
        } catch (SQLException e) {
            log.error("Error occurred while deleting location with ID " + id, e); // TODO display message to user
        }
        return true;
    }

    /**
     * Returns the LocID of a given country region pair
     * @param id id of the entry to be updated
     * @param entry the country region pair which is being updated to
     * @return the LocID in the location table of the country region pair the wine should link to
     */
    @Override
    public int update(int id, Location entry) {
        String sqlMakeLocation = "SELECT Country, Region FROM Location WHERE LocID=?";
        String checkRemaining = "SELECT COUNT(*) FROM main.WineTable WHERE LocID=?";
        String deleteFromLocationTable = "DELETE FROM Location WHERE LocID=?";

        try (Connection conn = manager.connect()) {


            PreparedStatement pstmtMake = conn.prepareStatement(sqlMakeLocation);
            pstmtMake.setInt(1, id);
            ResultSet rsMake = pstmtMake.executeQuery();
            while (rsMake.next()) {
                String country = rsMake.getString("Country");
                String region = rsMake.getString("Region");
                Location idLocation = new Location(country, region);
                if (idLocation.equals(entry)) {
                    return id;
                } else {
                    int locID = updateNew(conn, entry.getCountry(), entry.getRegion());

                    boolean hasRemainingEntries;
                    try (PreparedStatement checkPstmt = conn.prepareStatement(checkRemaining)) {
                        checkPstmt.setInt(1,id);
                        try(ResultSet rs = checkPstmt.executeQuery()) {
                            hasRemainingEntries = rs.getLong(1) > 0;
                        }
                    }

                    // If no Remaining Entries, remove LocID from the Location Table
                    if (!hasRemainingEntries) {
                        try (PreparedStatement removeLocationPstmt = conn.prepareStatement(deleteFromLocationTable)) {
                            removeLocationPstmt.setInt(1, id);
                            removeLocationPstmt.executeUpdate();
                        }
                    }

                    return locID;
                }
            }
        } catch (SQLException e) {
            log.error("Error occurred while updating location for wine record ", e);
        }
        return -1;
    }

    /**
     * Finds a location region pair in the location table and makes a table entry if it doesn't exist
     * @param conn The connection to the database
     * @param country the country from the country region pair being update to
     * @param region the region from the country region pair being update to
     * @return LocID of the country region pair
     */
    public int updateNew(Connection conn, String country, String region) throws SQLException {
        String sqlFindEntry = "SELECT LocID FROM Location WHERE Country=? AND Region=?";
        String sqlAddEntry = "INSERT INTO Location (Country, Region) VALUES (?, ?)";

        try (PreparedStatement pstmtFind = conn.prepareStatement(sqlFindEntry)) {
            pstmtFind.setString(1, country);
            pstmtFind.setString(2, region);
            try (ResultSet rsFind = pstmtFind.executeQuery()) {
                if (rsFind.next()) {
                    return rsFind.getInt("LocID");
                }
            }
        }

        int locId = -1;
        conn.setAutoCommit(false);

        try (PreparedStatement pstmtAddEntry = conn.prepareStatement(sqlAddEntry, Statement.RETURN_GENERATED_KEYS)) {
            pstmtAddEntry.setString(1, country);
            pstmtAddEntry.setString(2, region);
            int rowsAffected = pstmtAddEntry.executeUpdate();
            if (rowsAffected > 0) {
                try (ResultSet generatedKeys = pstmtAddEntry.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        locId = generatedKeys.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            log.error("Error occurred while adding location for wine record", e);
            conn.rollback();
            throw e;
        }
        conn.commit();

        if (locId != -1) {
            return locId;
        }

        return -1;
    }
}