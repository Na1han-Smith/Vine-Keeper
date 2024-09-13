package seng202.team4.repository;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import seng202.team4.models.Location;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class LocationDAO implements DAOInterface<Location> {
    private static final Logger log = LogManager.getLogger(LocationDAO.class);
    DatabaseManager manager = DatabaseManager.getInstance(false);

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

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM WineTable WHERE id=?";

        try (Connection conn = manager.connect();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            return rs.rowDeleted();
        } catch (SQLException e) {
            log.error("Error occurred while deleting wine record with ID " + id, e); // TODO display message to user
        }
        return true;
    }

    @Override
    public int update(int id, Location entry) {
        String sqlMakeLocation = "SELECT Country, Region FROM Location WHERE LocID=?";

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
                    return updateNew(entry.getCountry(), entry.getRegion());
                }
            }
        } catch (SQLException e) {
            log.error("Error occurred while updating location for wine record ", e);
        }
        return -1;
    }

    public int updateNew(String country, String region) throws SQLException {
        String sqlFindEntry = "SELECT LocID FROM Location WHERE Country=? AND Region=?";
        String sqlAddEntry = "INSERT INTO Location (Country, Region) VALUES (?, ?)";

        Connection conn = null;
        try {
            conn = manager.connect();
            conn.setAutoCommit(false);
            PreparedStatement pstmtFind = conn.prepareStatement(sqlFindEntry);
            pstmtFind.setString(1, country);
            pstmtFind.setString(2, region);
            ResultSet rsFind = pstmtFind.executeQuery();
            if (rsFind.next()) {
                conn.commit();
                return rsFind.getInt("LocID");
            } else {
                PreparedStatement pstmtAddEntry = conn.prepareStatement(sqlAddEntry, Statement.RETURN_GENERATED_KEYS);
                pstmtAddEntry.setString(1, country);
                pstmtAddEntry.setString(2, region);
                int rowsAffected = pstmtAddEntry.executeUpdate();
                if (rowsAffected > 0) {
                    try (ResultSet generatedKeys = pstmtAddEntry.getGeneratedKeys()) {
                        if (generatedKeys.next()) {
                            return generatedKeys.getInt(1);
                        }
                    }
                }
            }
        } catch (SQLException e) {
            log.error("Error occurred while updating location for wine record ", e);
            try {
                if (conn != null) conn.rollback();  // Rollback if there's an error
            } catch (SQLException rollbackException) {
                rollbackException.printStackTrace();
            }
        } finally {
            if (conn != null && !conn.isClosed()) {
                conn.close();
            }
        }
        return 0;
    }
}