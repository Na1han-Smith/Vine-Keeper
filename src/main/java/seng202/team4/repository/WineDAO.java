package seng202.team4.repository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import seng202.team4.models.Wine;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * An implementation of the DAOInterface designed to access and manipulate database information related to a Wine
 * */
public class WineDAO implements DAOInterface<Wine>{
    private static final Logger log = LogManager.getLogger(WineDAO.class);
    DatabaseManager manager = DatabaseManager.getInstance(false);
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
    public Wine getOne(int id)  {
        String sql = "SELECT ID, Name, Vintage, Variety, Price, Winery, Wishlisted, Favourited, Description, Country, Region, Note, Score, TName, Award " +
                "FROM WineTable " +
                "LEFT join main.JudgedBy JB on WineTable.ID = JB.WineID " +
                "LEFT join main.TastingNote TN on WineTable.ID = TN.Wine_ID " +
                "join main.Location L on L.LocID = WineTable.LocID " +
                "join main.Taster T on T.Taster_ID = JB.Taster_ID " +
                "LEFT join main.WineAwards WA on WineTable.ID = WA.Wine_ID " +
                "WHERE WineTable.ID=?"; // joining all the tables to access their attributes

        try (Connection conn = manager.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)){
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            Wine wine = null;
            // initialising the lists to store the tasters, score and awards
            List<Integer> scores = new ArrayList<>();
            List<String> tasters = new ArrayList<>();
            List<String> awards = new ArrayList<>();
            while (rs.next()) {
                if (wine == null){
                    // Collect the none list attributes
                    String name = rs.getString("Name");
                    String variety = rs.getString("Variety");
                    int vintage = rs.getInt("Vintage");
                    float price = (float) rs.getDouble("Price");
                    String country = rs.getString("Country");
                    String region = rs.getString("Region");
                    String winery = rs.getString("Winery");
                    String description = rs.getString("Description");
                    String note =  rs.getString("Note");
                    int wishlisted = rs.getInt("Wishlisted");
                    int favourited = rs.getInt("Favoutited");

                    // Set non list attributes
                    wine = new Wine(id,
                            name,
                            variety,
                            vintage,
                            price,
                            country,
                            region,
                            winery,
                            description,
                            awards,
                            scores,
                            tasters,
                            note,
                            wishlisted,
                            favourited);
                }

                // adds new award/taster/score if it hasn't been seen
                String award = rs.getString("Award");
                if (award != null && !awards.contains(award)) {
                    awards.add(award);
                }
                int score = rs.getInt("Score");
                String taster = rs.getString("TName");
                if (!tasters.contains(taster)) {
                    scores.add(score);
                    tasters.add(taster);
                }

            }
            // set the wines awards, tasters and scores attributes to aggregated values
            if (wine != null) {
                wine.setAwards(awards);
                wine.setScores(scores);
                wine.setTasters(tasters);
            }
            return wine;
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

            var names = new String[]{
                    "name",
                    "variety",
                    "vintage",
                    "price",
                    "country",
                    "region",
                    "winery",
                    "description",
                    "awards",
                    "scores",
                    "tasters",
                    "note"
            };

            // Add to Location table
            String sqlLocation = "INSERT INTO Location (country, region) VALUES (?, ?)";
            PreparedStatement stmtLocation = conn.prepareStatement(sqlLocation, Statement.RETURN_GENERATED_KEYS);
            stmtLocation.setString(1, entry.getCountry());
            stmtLocation.setString(2, entry.getRegion());
            stmtLocation.executeUpdate();

            // Retrieve key of added location entry to add to WineTable
            ResultSet locKeys = stmtLocation.getGeneratedKeys();
            int locID = -1;
            if (locKeys.next()) {
                locID = locKeys.getInt(1);
            }

            // Insert into WineTable
            String sqlWine = "INSERT INTO WineTable (name, vintage, variety, price, winery, wishlisted, favourited, description, locID) VALUES(?,?,?,?,?,?,?,?,?)";
            PreparedStatement stmtWine = conn.prepareStatement(sqlWine, Statement.RETURN_GENERATED_KEYS);

            String awardsList = String.join(", ", entry.getAwards());

            // Set fields of the WineTable entry
            stmtWine.setString(1, entry.getName());
            stmtWine.setInt(2, entry.getVintage());
            stmtWine.setString(3, entry.getVariety());
            stmtWine.setDouble(4, entry.getPrice());
            stmtWine.setString(5, entry.getWinery());
            stmtWine.setBoolean(6, false); // Set wishlist bool
            stmtWine.setBoolean(7, false); // Set favourite bool
            stmtWine.setString(8, entry.getDescription());
            stmtWine.setInt(9, locID);

            // Execute update and check the number of affected rows
            int rowsAffected = stmtWine.executeUpdate();

            // Add to WineAwards table
            String sqlAwards = "INSERT INTO WineAwards (award) VALUES (?)";
            PreparedStatement stmtAwards = conn.prepareStatement(sqlAwards, Statement.RETURN_GENERATED_KEYS);

            // Loop through list of awards, inserting each as a new entry into WineAwards table
            for (String award : entry.getAwards()) {
                stmtAwards.setString(1, award);
                stmtAwards.executeUpdate();
            }

            // Add to Taster table
            String sqlTaster = "INSERT INTO Taster (tname) VALUES (?)";
            PreparedStatement stmtTaster = conn.prepareStatement(sqlTaster, Statement.RETURN_GENERATED_KEYS);

            for (String tname : entry.getTasters()) {
                stmtTaster.setString(1, tname);
                stmtTaster.executeUpdate();
            }

            // Add to JudgedBy table
            String sqlJudgedBy = "INSERT INTO JudgedBy (wineID, score, tasterId) VALUES (?, ?, ?)";
            PreparedStatement stmtJudgedBy = conn.prepareStatement(sqlJudgedBy, Statement.RETURN_GENERATED_KEYS);

            // Retrieve wineID and tasterID keys to add to JudgedBy
            ResultSet wineKeys = stmtWine.getGeneratedKeys();
            ResultSet tasterKeys = stmtTaster.getGeneratedKeys();
            int wineID = -1;
            int tasterID = -1;
            if (wineKeys.next()) {
                wineID = wineKeys.getInt(1);
            }
            if (tasterKeys.next()) {
                tasterID = tasterKeys.getInt(1);
            }
            stmtJudgedBy.setInt(1, wineID);
            stmtJudgedBy.setInt(3, tasterID);

            for (int score : entry.getScores()) {
                stmtJudgedBy.setInt(2, score);
                stmtJudgedBy.executeUpdate();
            }

            // Add to TastingNote
            String sqlTastingNote = "INSERT INTO TastingNote (note, wineID) VALUES (?, ?, ?)";
            PreparedStatement stmtTastingNote = conn.prepareStatement(sqlTastingNote, Statement.RETURN_GENERATED_KEYS);

            stmtTastingNote.setString(1, entry.getNote());
            stmtTastingNote.setInt(2, wineID);

            // Retrieve any generated keys
            try (ResultSet rs = stmtWine.getGeneratedKeys()) {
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
        String sql = "DELETE FROM WineTable WHERE id=?";
        String sqlGetLoc = "SELECT LocID FROM WineTable Where id=?";
        String sqlCheckLoc = "SELECT id FROM WineTable Where LocID=?";
        String sqlDeleteLocation = "DELETE FROM Locatiom WHERE LocId=?";

        try (Connection conn = manager.connect()) {

            int locId = -1;

            PreparedStatement pstmtGetLoc = conn.prepareStatement(sqlGetLoc);
            pstmtGetLoc.setInt(1, id);
            ResultSet rsGetLoc = pstmtGetLoc.executeQuery();
            if (rsGetLoc.next()) {
                locId = rsGetLoc.getInt("LocID");
            }

             PreparedStatement pstmt = conn.prepareStatement(sql);
             pstmt.setInt(1, id);
             ResultSet rs = pstmt.executeQuery();

             if (locId != -1){
                 PreparedStatement pstmtCheck = conn.prepareStatement(sqlCheckLoc);
                 pstmtCheck.setInt(1, locId);
                 ResultSet rsCheck = pstmtCheck.executeQuery();
                 if (!rsCheck.next()) {
                    PreparedStatement pstmtDeleteLocation = conn.prepareStatement(sqlDeleteLocation);
                    pstmtDeleteLocation.setInt(1, locId);
                    ResultSet rsDeleteLocation = pstmtDeleteLocation.executeQuery();
                 }
             }

             return rs.rowDeleted();
        } catch (SQLException e) {
            log.error("Error occurred while deleting wine record with ID " + id, e); // TODO display message to user
        }
        return true;
    }

    @Override
    public int update(int id, Wine entry) {
        // SQL UPDATE statement with placeholders for parameters
        String sql = "UPDATE WineTable " +
                "SET Name = ?, Vintage = ?, Variety = ?, Price = ?, Winery = ?, Wishlisted = ?, Favourited = ?, Description = ?, Country = ?, Region = ?, Note = ? " +
                "WHERE ID = ?";

        try (Connection conn = manager.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Set parameters for the SQL statement using values from the Wine object
            pstmt.setString(1, entry.getName());
            pstmt.setInt(2, entry.getVintage());
            pstmt.setString(3, entry.getVariety());
            pstmt.setDouble(4, entry.getPrice());
            pstmt.setString(5, entry.getWinery());
            pstmt.setInt(6, entry.getWishlisted());
            pstmt.setInt(7, entry.getFavourited());
            pstmt.setString(8, entry.getDescription());
            pstmt.setString(9, entry.getCountry());
            pstmt.setString(10, entry.getRegion());
            pstmt.setString(11, entry.getNote());
            // getScore
            // getTasters
            // getAwards
            pstmt.setInt(13, id);

            // Execute the update and check the number of affected rows
            int rowsAffected = pstmt.executeUpdate();
            return 1;  // Return true if at least one row was updated

        } catch (SQLException e) {
            log.error("Error occurred while updating wine record with ID " + id, e);
        }
        return 0;
    }
}
