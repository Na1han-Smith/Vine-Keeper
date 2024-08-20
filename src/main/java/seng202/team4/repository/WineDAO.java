package seng202.team4.repository;

import seng202.team4.models.Wine;

import java.sql.*;
import java.util.Arrays;
import java.util.List;

public class WineDAO implements DAOInterface<Wine>{
    DatabaseManager manager = DatabaseManager.getInstance();
    @Override
    public List getBatch(List parameters) {
        return null;
    }
    /**
     * Concrete implementation of the getOne method defined in the wineDAO
     * @param id the unique id of the item to be returned from the database
     * @return wine the Wine data transfer object
     */
    @Override
    public Wine getOne(int id) {
        String sql = "SELECT * FROM wine WHERE id=?";
        try {
            Connection conn = manager.connect("jdbc:sqlite:./src/main/resources/wine.db");
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                String name = rs.getString("name");
                String variety = rs.getString("variety");
                int score = rs.getInt("points");
                float price = (float) rs.getDouble("price");
                String country = rs.getString("country");
                String region = rs.getString("region");
                String winery = rs.getString("winery");
                String description = rs.getString("description");
                List<String> awards = Arrays.asList(rs.getString("awards").split(","));
                List<String> taster = Arrays.asList("test taster the taste tester");

                Wine wine = new Wine(name, variety, score, price, country, region, winery, description, awards, score, taster);
                manager.closeConnection(conn);
                return wine;

            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    /**
     * Adds a single entry of type Wine to the SQL database's wine table
     * @param entry an entry for the database of type Wine
     * @return boolean of whether the current row is detected to be inserted
     */
    @Override
    public boolean add(Wine entry) throws SQLException {

        try {
            // Initialise a connection
            Connection conn = manager.connect("jdbc:sqlite:./src/main/resources/wine.db");
            // Declare arrays storing warehouse names and capacities
            var names = new String[]{"name", "description", "awards", "country", "region", "variety", "points", "price", "winery"};

            String sql = "INSERT INTO wine (name, description, awards, country, region, variety, points, price,  winery) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

            String awardsList = String.join(", ", entry.getAwards());

            // Set fields of the wine entry
            stmt.setString(1, entry.getName());
            stmt.setString(2, entry.getDescription());
            stmt.setString(3, awardsList); // TEST THIS
            stmt.setString(4, entry.getCountry());
            stmt.setString(5, entry.getRegion());
            stmt.setString(6, entry.getVariety());
            stmt.setInt(7, entry.getScore());
            stmt.setDouble(8, entry.getPrice());
            stmt.setString(9, entry.getWinery());

            // Execute update and check the number of affected rows
            int rowsAffected = stmt.executeUpdate();

            // Retrieve any generated keys
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    // Use rs.getGeneratedKeys() if you need the generated key
                    int generatedId = rs.getInt(1);
                    // Could return or log the ID
                }
            }

            // If at least one row was inserted, returns true
            return rowsAffected > 0;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM wine WHERE id=?";
        try {
            Connection conn = manager.connect("jdbc:sqlite:./src/main/resources/wine.db");
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            manager.closeConnection(conn);
            return rs.rowDeleted();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean update(int id) {
        return false;
    }
}
