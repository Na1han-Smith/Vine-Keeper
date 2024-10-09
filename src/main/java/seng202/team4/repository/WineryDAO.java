package seng202.team4.repository;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import seng202.team4.models.Location;
import seng202.team4.models.Position;
import seng202.team4.models.Winery;

import javax.lang.model.element.Name;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class WineryDAO implements DAOInterface<Winery, String>{
    private static final Logger log = LogManager.getLogger(LocationDAO.class);
    DatabaseManager manager = DatabaseManager.getInstance(false);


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
        return null;
    }

    @Override
    public Winery getOne(String name) {
        String selectStatement = "SELECT * FROM Wineries WHERE country=?";
        try (Connection conn = manager.connect();
             PreparedStatement pstmt = conn.prepareStatement(selectStatement)) {
            pstmt.setString(1, name);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new Winery(rs.getString("Name"), rs.getString("Country"), rs.getDouble("Latitude"), rs.getDouble("Longitude"));            }
        } catch (SQLException e) {
            log.error("Error occurred when retrieving winery", e);
        }
        return null;
    }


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

    @Override
    public int update(String name, Winery entry) {
        return 0;
    }
}
