package seng202.team4.repository;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import seng202.team4.App;
import seng202.team4.models.Wine;

import java.sql.*;
import java.util.Arrays;
import java.util.List;

public class WineDAO implements DAOInterface<Wine>{
    private static final Logger log = LogManager.getLogger(WineDAO.class);
    DatabaseManager manager = DatabaseManager.getInstance(false);
    @Override
    public List getBatch(List parameters) {
        return null;
    } // this is only used for populating the table?

    /**
     * Concrete implementation of the getOne method defined in the wineDAO
     * @param id the unique id of the item to be returned from the database
     * @return wine the Wine data transfer object
     */
    @Override
    public Wine getOne(int id)  {
        String sql = "SELECT * " +
                "FROM WineTable join main.JudgedBy JB on WineTable.ID = JB.WineID " +
                "join main.TastingNote TN on WineTable.ID = TN.Wine_ID " +
                "join main.Location L on L.LocID = WineTable.LocID " +
                "join main.Taster T on T.ID = JB.Taster_ID " +
                "join main.WineAwards WA on WineTable.ID = WA.Wine_ID " +
                "WHERE WineTable.ID=?";
        try (Connection conn = manager.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)){
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                String name = rs.getString("Name");
                String variety = rs.getString("Variety");
                int score = rs.getInt("Score"); // this will need to be changed to a list
                int vintage = rs.getInt("Vintage");
                float price = (float) rs.getDouble("Price");
                String country = rs.getString("Country");
                String region = rs.getString("Region");
                String winery = rs.getString("Winery");
                String description = rs.getString("Description");
                List<String> awards = Arrays.asList(rs.getString("Award")); // need to figure out how to get the all of the awards
                List<String> taster = Arrays.asList(rs.getString("TasterName")); // same here
                String note =  rs.getString("Note");

                Wine wine = new Wine(name,
                        variety,
                        vintage,
                        price,
                        country,
                        region,
                        winery,
                        description,
                        awards,
                        score,
                        taster,
                        note);
                return wine;
            }
        } catch (SQLException e) {
            log.error("Error occurred while retrieving wine record with ID " + id, e);

        }
        return null;
    }

    /**
     * Adds a single entry of type Wine to the SQL database's wine table
     * @param entry an entry for the database of type Wine
     * @return boolean of whether the current row is detected to be inserted
     */
    @Override
    public boolean add(Wine entry){

        try (Connection conn = manager.connect()){
            // Declare arrays storing warehouse names and capacities
            var names = new String[]{"name", "description", "awards", "country", "region", "variety", "points", "price", "winery"};

            String sql = "INSERT INTO WineTable (name, description, awards, country, region, variety, points, price,  winery) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?)";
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
            log.error("Error occurred while adding a new entry", e); // TODO show this wasn't complete on the add entry page
        }
        return false;
    }

    /**
     * Deletes a single entry of type Wine from the SQL's database by id
     * @param id id of the wine to be deleted
     * @return boolean of whether the current row is detected to be deleted
     */
    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM wine WHERE id=?";
        try (Connection conn = manager.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)){
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            return rs.rowDeleted();
        } catch (SQLException e) {
            log.error("Error occurred while deleting wine record with ID " + id, e); // TODO display message to user
        }
        return false;
    }

    @Override
    public boolean update(int id) {
        return false;
    }
}
