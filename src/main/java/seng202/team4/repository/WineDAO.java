package seng202.team4.repository;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.message.ParameterizedMessage;
import seng202.team4.models.Location;
import org.jetbrains.annotations.NotNull;
import seng202.team4.models.Wine;
import java.sql.*;
import java.util.*;

/**
 * An implementation of the DAOInterface designed to access and manipulate database information related to a Wine
 *
 * @author amc525, bir17, for21, hgr82, nsm96, the82
 */
public class WineDAO implements DAOInterface<Wine, Integer>{
    private static final Logger log = LogManager.getLogger(WineDAO.class);
    private final LocationDAO locationDAO = new LocationDAO();
    DatabaseManager manager = DatabaseManager.getInstance(false);
    private final int limitAmount = 14;

    /**
     * Gets a batch of results based on a search function. Builds query dynamically.
     * Called by TableViewController
     * @param parameters List of form [searchBar, country, region, variety, yearMin, yearMax, priceMin, priceMax, sortBy]
     * @return list of wines which match ALL search conditions entered by filters and search bar.
     */
    @Override
    public List<Wine> getBatch(List<String> parameters) {
        List<String> searchWords = getSearchWords(parameters);
        String query;
        query = getQuery(parameters, searchWords);  // Get query for table filter and searching
        List<Wine> wines = new ArrayList<>();
        // Prepare and execute query statement for search bar parameters
        try (Connection conn = manager.connect();
            PreparedStatement stmt = conn.prepareStatement(query)) {
            conn.setAutoCommit(false);
            setPreparedStatementParameters(stmt, parameters, searchWords);
            ResultSet rs = stmt.executeQuery();
            wines = getWinesFromResultSet(rs);
            return wines;

        } catch (SQLException e) {
            log.error("Error occurred while searching", e);
        }
        return wines;
    }

    /**
     * Gets a batch of results based on a search function. Builds query dynamically.
     * Called by TableViewController
     * @param parameters List of form [searchBar, country, region, variety, yearMin, yearMax, priceMin, priceMax, sortBy]
     * @return list of wines which match ALL search conditions entered by filters and search bar.
     */
    public HashMap<String, Integer> getGraphBatch(List<String> parameters, List<String> graphAxis) {
        String query = getQueryAverages(parameters, graphAxis);  // Get query for graphing averages
        // Prepare and execute query statement for search bar parameters
        try (Connection conn = manager.connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            conn.setAutoCommit(false);
            ResultSet rs = stmt.executeQuery();
            HashMap<String, Integer> graphData = getDataMap(rs);
            return graphData;

        } catch (SQLException e) {
            log.error("Error occurred while searching", e);
        }
        return null;
    }

    /**
     * Constructs an SQL query to compute averages of selected wine attributes,
     * applying filters for country, region, variety, vintage, and price range.
     * @param parameters List of filter parameters to apply to the query (e.g., country, region, etc.).
     * @param graphAxis  List specifying the X and Y axes for aggregation (e.g., X: vintage, Y: price).
     * @return The dynamically constructed SQL query string.
     */
    private String getQueryAverages(List<String> parameters, List<String> graphAxis) {
        String axisX = graphAxis.get(0);
        String axisY = graphAxis.get(1);
        // Adding WHERE condition allows us to add statements accordingly
        String query = "SELECT " + axisX + ", " + "ROUND(AVG(" + axisY + "), 0) AS AxisY";
        query += """
                 FROM WineTable 
                    JOIN Location ON WineTable.LocID = Location.LocID 
                    JOIN JudgedBy ON WineTable.id = JudgedBy.WineID 
                WHERE 1+1
                 """;
        String filters = ""; // Add filters (country, region, variety, yearMin, yearMax, priceMin, priceMax) to query
        if (parameters.get(1) != null) {
            filters += " AND (country LIKE '%" + parameters.get(1) + "%')";
        }
        if (parameters.get(2) != null) {
            filters += " AND (region LIKE '%" + parameters.get(2) + "%')";
        }
        if (parameters.get(3) != null) {
            filters += " AND (variety LIKE '%" + parameters.get(3) + "%')";
        }
        if (parameters.get(4) != null) {
            filters += " AND (vintage >= " + parameters.get(4) + ")";
        }
        if (parameters.get(5) != null) {
            filters += " AND (vintage <= " + parameters.get(5) + ")";
        }
        if (parameters.get(6) != null) {
            filters += " AND (price >= " + parameters.get(6) + ")";
        }
        if (parameters.get(7) != null) {
            filters += " AND (price <= " + parameters.get(7) + ")";
        }
        // If filters have been added, add them to the query string:q!
        if (!Objects.equals(filters, "")) {
            query += filters;
        }
        query += "GROUP BY " + axisX;
        return query;
    }

    /**
     * Processes a ResultSet and maps the results into a HashMap of X-axis values
     * and their corresponding average Y-axis values.
     * @param rs The ResultSet returned by executing an SQL query.
     * @return A HashMap where keys are X-axis values, and values are the corresponding Y-axis averages.
     */
    private HashMap<String, Integer> getDataMap(ResultSet rs){
        HashMap<String, Integer> graphData = new HashMap<>();
        try (Connection conn = manager.connect()) {
            while (rs.next()) {
                String axisX = rs.getString(1);
                int axisY = (int) rs.getFloat("AxisY");
                graphData.put(axisX, axisY);
            }
            return graphData;
        } catch (SQLException e) {
            log.error("Error occurred while retrieving wines", e);
        }
        return null;
    }

    /**
     * Sets the parameters for a prepared SQL statement using the provided filtering values.
     * @param stmt The PreparedStatement to set the parameters for.
     * @param parameters The list of parameters for filtering (e.g., country, region, variety, etc.).
     * @param searchWords A list of search terms for querying text fields (e.g., name, variety).
     * @throws SQLException If an error occurs while setting the statement parameters.
     */
    private void setPreparedStatementParameters(PreparedStatement stmt, List<String> parameters, List<String> searchWords) throws SQLException {
        List<String> fields = new ArrayList<>(
                Arrays.asList("name", "variety", "vintage", "price", "country", "region", "winery", "description", "award", "score", "tname"));

        int paramIndex = 1;

        // Set country, region, variety, etc. parameters
        if (parameters.get(1) != null) {
            stmt.setString(paramIndex++, "%" + parameters.get(1) + "%");
        }
        if (parameters.get(2) != null) {
            stmt.setString(paramIndex++, "%" + parameters.get(2) + "%");
        }
        if (parameters.get(3) != null) {
            stmt.setString(paramIndex++, "%" + parameters.get(3) + "%");
        }
        if (parameters.get(4) != null) {
            stmt.setInt(paramIndex++, Integer.parseInt(parameters.get(4)));
        }
        if (parameters.get(5) != null) {
            stmt.setInt(paramIndex++, Integer.parseInt(parameters.get(5)));
        }
        if (parameters.get(6) != null) {
            stmt.setDouble(paramIndex++, Double.parseDouble(parameters.get(6)));
        }
        if (parameters.get(7) != null) {
            stmt.setDouble(paramIndex++, Double.parseDouble(parameters.get(7)));
        }

        if (!searchWords.isEmpty()) { // Set search words for each field in the search bar input
            for (String searchWord: searchWords) {
                for (String field: fields) {
                    stmt.setString(paramIndex++, "%" + searchWord + "%");
                }
            }
        }
    }

    /**
     * Converts the ResultSet from a SQL query into a List of Wine objects.
     * @param rs The ResultSet containing the results of a SQL query.
     * @return A List of Wine objects representing the wines in the ResultSet.
     */
    private List<Wine> getWinesFromResultSet(ResultSet rs) {
        List<Wine> wines = new ArrayList<>();
        Wine wine = null;
        int lastWineId = -1;  // Keeps track of the last processed WineID
        List<Integer> scores = new ArrayList<>();
        List<String> tasters = new ArrayList<>();
        List<String> awards = new ArrayList<>();

        try (Connection conn = manager.connect()) {
            while (rs.next()) {
                int id = rs.getInt("ID");

                // Check if we're processing a new wine
                if (id != lastWineId) {
                    // If we're starting a new wine, store the previous one
                    if (wine != null) {
                        wine.setAwards(awards);
                        wine.setScores(scores);
                        wine.setTasters(tasters);
                        wines.add(wine);
                    }

                    // Reset the lists for the new wine
                    awards = new ArrayList<>();
                    scores = new ArrayList<>();
                    tasters = new ArrayList<>();

                    // Collect non-list attributes for the new wine
                    String name = rs.getString("Name");
                    String variety = rs.getString("Variety");
                    int vintage = rs.getInt("Vintage");
                    float price = (float) rs.getDouble("Price");
                    String country = rs.getString("Country");
                    String region = rs.getString("Region");
                    String winery = rs.getString("Winery");
                    String description = rs.getString("Description");
                    String note = rs.getString("Note");
                    int wishlisted = rs.getInt("Wishlisted");
                    int favourited = rs.getInt("Favourited");

                    // Create the new Wine object
                    wine = new Wine(id, name, variety, vintage, price, country, region, winery, description, awards, scores, tasters, note, wishlisted, favourited);
                    lastWineId = id;  // Update the last processed WineID
                }

                // Add the award, score, and taster (ensuring no duplicates)
                String award = rs.getString("Award");
                if (award != null && !awards.contains(award)) {
                    awards.add(award);
                }

                int score = rs.getInt("Score");
                String taster = rs.getString("TName");
                if (taster != null && !tasters.contains(taster)) {
                    scores.add(score);
                    tasters.add(taster);
                }
            }

            // Add the final wine after the loop
            if (wine != null) {
                wine.setAwards(awards);
                wine.setScores(scores);
                wine.setTasters(tasters);
                wines.add(wine);
            }

            return wines;
        } catch (SQLException e) {
            log.error("Error occurred while retrieving wines", e);
        }
        return wines;
    }

    /**
     * Takes a list of filter and search parameters and returns a list of words entered into the search bar by the user
     * @param parameters List of form [batchNo, searchBar, country, region, variety, yearMin, yearMax, priceMin, priceMax, sortBy]
     * @return List of space-separated words from the search bar, to be used by getBatch() to search database.
     */
    private List<String> getSearchWords(List<String> parameters) {
        String searchText = parameters.get(0);
        List<String> searchWords = List.of();
        if (searchText != null) {
            searchWords = List.of(searchText.split("\\s+")); // Regex splits by whitespace
        }
        return searchWords;
    }

    /**
     * Creates query string which searches each WineTable attribute for contents of search string.
     * @param parameters A list of String words entered by user in the search bar.
     * @return string of SQL query which will search each attribute of table for each word in search string.
     */
    @NotNull
    private String getQuery(List<String> parameters, List<String> searchWords) {
        List<String> fields = new ArrayList<>(
                Arrays.asList("name", "variety", "vintage", "price", "country", "region", "winery", "description", "award", "score", "tname"));
        String query;
        // Adding WHERE condition allows us to add statements accordingly
        query = "SELECT *";
        query += """
                 FROM WineTable 
                INNER JOIN Location ON WineTable.LocID = Location.LocID 
                LEFT JOIN WineAwards ON WineTable.id = WineAwards.Wine_ID 
                LEFT JOIN JudgedBy ON WineTable.id = JudgedBy.WineID 
                LEFT JOIN Taster ON JudgedBy.Taster_ID = Taster.Taster_ID
                LEFT JOIN TastingNote ON WineTable.id = TastingNote.Wine_ID 
                WHERE 1+1
                 """; // Left join allows us to include wines that may not have any awards

        // Add filters (country, region, variety, yearMin, yearMax, priceMin, priceMax) to query
        if (parameters.get(1) != null && !parameters.get(1).isEmpty()) {
            query += " AND country LIKE ?";
        }
        if (parameters.get(2) != null && !parameters.get(2).isEmpty()) {
            query += " AND region LIKE ?";
        }
        if (parameters.get(3) != null && !parameters.get(3).isEmpty()) {
            query += " AND variety LIKE ?";
        }
        if (parameters.get(4) != null && !parameters.get(4).isEmpty()) {
            query += " AND vintage >= ?";
        }
        if (parameters.get(5) != null && !parameters.get(5).isEmpty()) {
            query += " AND vintage <= ?";
        }
        if (parameters.get(6) != null && !parameters.get(6).isEmpty()) {
            query += " AND price >= ?";
        }
        if (parameters.get(7) != null && !parameters.get(7).isEmpty()) {
            query += " AND price <= ?";
        }
        query = extendQuerySearchWords(query, searchWords, fields);
        return query;
    }

    /**
     * Extends a SQL query by appending search conditions for specified search words across multiple fields.
     * For each search word, it creates a group of conditions that checks if the word matches any of the provided fields.
     * @param query The initial SQL query to be extended.
     * @param searchWords A list of search words to be used in the query conditions.
     * @param fields A list of database fields to be searched for each search word.
     * @return The extended SQL query with appended conditions for the search words.
     */
    public String extendQuerySearchWords(String query, List<String> searchWords, List<String> fields) {
        if (!searchWords.isEmpty()) {
            for (String searchWord : searchWords) {
                query += " AND (";  // Start a group for this search word
                boolean firstField = true;

                for (String field : fields) {
                    if (!firstField) {
                        query += " OR ";
                    }
                    query += field + " LIKE ?";
                    firstField = false;
                }
                query += ")";  // Close group for this search word
            }
        }
        return query;
    }

    /**
     * Concrete implementation of the getOne method defined in the wineDAO
     * @param id the unique id of the item to be returned from the database
     * @return wine the Wine data transfer object
     */
    @Override
    public Wine getOne(Integer id)  {
        String sql = "SELECT ID, Name, Vintage, Variety, Price, Winery, Wishlisted, Favourited, Description, Country, Region, Note, Score, TName, Award " +
                "FROM WineTable " +
                "LEFT join main.JudgedBy JB on WineTable.ID = JB.WineID " +
                "LEFT join main.TastingNote TN on WineTable.ID = TN.Wine_ID " +
                "LEFT join main.Location L on L.LocID = WineTable.LocID " +
                "LEFT join main.Taster T on T.Taster_ID = JB.Taster_ID " +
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
                    int favourited = rs.getInt("Favourited");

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
                if (!tasters.contains(taster) && taster != null) {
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
            log.error(new ParameterizedMessage("Error occurred while retrieving wine record with {} ", id, e));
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
        Connection conn = null;
        try {
            conn = manager.connect();
            conn.setAutoCommit(false);

            // Add to Location table
            String sqlAddLocation = "INSERT INTO Location (Country, Region) VALUES (?, ?)";
            PreparedStatement stmtAddLocation = conn.prepareStatement(sqlAddLocation, Statement.RETURN_GENERATED_KEYS);

            String sqlFindLocation = "SELECT LocID FROM Location WHERE Country=? AND Region=?";
            PreparedStatement stmtFindLocation = conn.prepareStatement(sqlFindLocation);
            stmtFindLocation.setString(1, entry.getCountry());
            stmtFindLocation.setString(2, entry.getRegion());
            ResultSet rsFind = stmtFindLocation.executeQuery();

            int locID = -1;
            if (rsFind.next()) {
                conn.commit();
                locID = rsFind.getInt("LocID");
            } else {
                stmtAddLocation.setString(1, entry.getCountry());
                stmtAddLocation.setString(2, entry.getRegion());
                stmtAddLocation.executeUpdate();

                // Retrieve key of added location entry to add to WineTable
                ResultSet locKeys = stmtAddLocation.getGeneratedKeys();
                if (locKeys.next()) {
                    locID = locKeys.getInt(1);
                }
            }

            // Insert into WineTable
            String sqlWine = "INSERT INTO WineTable (Name, Vintage, Variety, Price, Winery, Wishlisted, Favourited, Description, LocID) VALUES(?,?,?,?,?,?,?,?,?)";
            PreparedStatement stmtWine = conn.prepareStatement(sqlWine, Statement.RETURN_GENERATED_KEYS);

            // Set fields of the WineTable entry
            stmtWine.setString(1, entry.getName());
            stmtWine.setInt(2, entry.getVintage());
            stmtWine.setString(3, entry.getVariety());
            stmtWine.setDouble(4, entry.getPrice());
            stmtWine.setString(5, entry.getWinery());
            stmtWine.setInt(6, 0); // Set wishlist bool
            stmtWine.setInt(7, 0); // Set favourite bool
            stmtWine.setString(8, entry.getDescription());
            stmtWine.setInt(9, locID);

            // Execute update and check the number of affected rows
            int rowsAffected = stmtWine.executeUpdate();

            // Add to WineAwards table
            String sqlAwards = "INSERT INTO WineAwards (Wine_ID, Award) VALUES (?, ?)";
            PreparedStatement stmtAwards = conn.prepareStatement(sqlAwards, Statement.RETURN_GENERATED_KEYS);

            ResultSet wineKeys = stmtWine.getGeneratedKeys();
            int wineID = -1;
            if (wineKeys.next()) {
                wineID = wineKeys.getInt(1); // Retrieve wineID key
            }

            // Loop through list of awards, inserting each as a new entry into WineAwards table
            for (String award : entry.getAwards()) {
                stmtAwards.setInt(1, wineID);
                stmtAwards.setString(2, award);
                stmtAwards.executeUpdate();
            }

            // Add each taster in list to Taster table, then use its key to add to JudgedBy table
            String sqlFindTaster = "SELECT Taster_ID FROM Taster WHERE Tname = ?";
            PreparedStatement stmtFindTaster = conn.prepareStatement(sqlFindTaster);

            String sqlTaster = "INSERT INTO Taster (Tname) VALUES (?)";
            PreparedStatement stmtTaster = conn.prepareStatement(sqlTaster, Statement.RETURN_GENERATED_KEYS);

            // Statement to insert into JudgedBy table
            String sqlJudgedBy = "INSERT INTO JudgedBy (WineID, Score, Taster_ID) VALUES (?, ?, ?)";
            PreparedStatement stmtJudgedBy = conn.prepareStatement(sqlJudgedBy, Statement.RETURN_GENERATED_KEYS);

            // Ensure the sizes of the tasters and scores lists are the same
            List<String> tasters = entry.getTasters();
            List<Integer> scores = entry.getScores();

            if (scores.size() != 0) {
                if (tasters.size() == scores.size()) {
                    for (int i = 0; i < tasters.size(); i++) {
                        int tasterID;
                        stmtFindTaster.setString(1, tasters.get(i));
                        ResultSet rsTaster = stmtFindTaster.executeQuery();

                        // Insert the taster into the Taster table
                        stmtTaster.setString(1, tasters.get(i));
                        stmtTaster.executeUpdate();

                        // Retrieve the generated tasterID key
                        ResultSet tasterKeys = stmtTaster.getGeneratedKeys();
                        if (tasterKeys.next()) {
                            tasterID = tasterKeys.getInt(1);

                            // Insert the wineID, score, and tasterID into the JudgedBy table
                            stmtJudgedBy.setInt(1, wineID);
                            stmtJudgedBy.setInt(2, scores.get(i));  // Match score with taster
                            stmtJudgedBy.setInt(3, tasterID);
                            stmtJudgedBy.executeUpdate();
                        }
                    }
                } else {
                    // Handle the case where the lists are not the same size
                    throw new SQLException("Mismatch between the number of tasters and scores");
                }
            }

            // Add to TastingNote
            String sqlTastingNote = "INSERT INTO TastingNote (note, wine_ID) VALUES (?, ?)";
            PreparedStatement stmtTastingNote = conn.prepareStatement(sqlTastingNote, Statement.RETURN_GENERATED_KEYS);
            if (entry.getNote() != null) {
                stmtTastingNote.setString(1, entry.getNote());
                stmtTastingNote.setInt(2, wineID);
                stmtTastingNote.executeUpdate();
            }

            conn.commit();

            // If at least one row was inserted, returns true
            if (rowsAffected == 0) {
                conn.rollback();
                return false;
            } else {
                return true; // Insert successful
            }
        } catch (SQLException e) {
            // Rollback in case of an error
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    log.error("Failed to rollback transaction", ex);
                }
            }
            log.error("Error occurred while adding a new entry", e); // TODO show this wasn't complete on the add entry page
            return false;
        }
        finally {
            // Close the connection if it's not null
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    log.error("Failed to close connection", e);
                }
            }
        }
    }

    /**
     * Deletes a single entry of type Wine from the SQL's database by id
     * @param id id of the wine to be deleted
     * @return boolean of whether the current row is detected to be deleted
     */
    @Override
    public boolean delete(Integer id) {
        // Statements for upcoming DB Actions
        String deleteFromWineTable = "DELETE FROM main.WineTable WHERE id=?";
        String storeLocID = "SELECT LocID FROM main.WineTable WHERE id=?";
        String checkRemaining = "SELECT COUNT(*) FROM main.WineTable WHERE LocID=?";
        String deleteFromLocationTable = "DELETE FROM Location WHERE LocID=?";
        String deleteFromWineAwardsTable = "DELETE FROM WineAwards WHERE Wine_ID=?";
        String deleteFromTastingNotesTable = "DELETE FROM TastingNote WHERE Wine_ID=?";

        // Try to connect to the DB
        try (Connection conn = manager.connect()) {
            // Find the Location ID for the given Wine ID and store it for future use
            int locID;
            try (PreparedStatement storePstmt = conn.prepareStatement(storeLocID)) {
                storePstmt.setInt(1,id);
                try(ResultSet rs = storePstmt.executeQuery()) {
                    if (rs.next()) {
                        locID = rs.getInt("LocID");
                    } else {
                        return false;
                    }
                }
            }
            // Delete Wine of given ID from WineTable and Tables that connect to it through foreign keys
            try (PreparedStatement deletePstmt = conn.prepareStatement(deleteFromWineTable)) {
                deletePstmt.setInt(1, id);
                deletePstmt.executeUpdate();
            }

            // Check if there are still wines that have the stored Location ID
            boolean hasRemainingEntries;
            try (PreparedStatement checkPstmt = conn.prepareStatement(checkRemaining)) {
                checkPstmt.setInt(1,locID);
                try(ResultSet rs = checkPstmt.executeQuery()) {
                    hasRemainingEntries = rs.getLong(1) > 0;
                }
            }

            // If no Remaining Entries, remove LocID from the Location Table
            if (!hasRemainingEntries) {
                try (PreparedStatement removeLocationPstmt = conn.prepareStatement(deleteFromLocationTable)) {
                    removeLocationPstmt.setInt(1, locID);
                    removeLocationPstmt.executeUpdate();
                }
            }

            // Delete from the WineAwards Table all awards associated with deleted wine
            try (PreparedStatement removeAwardsPstmt = conn.prepareStatement(deleteFromWineAwardsTable)) {
                removeAwardsPstmt.setInt(1, id);
                removeAwardsPstmt.executeUpdate();
            }

            // Delete from the TastingNotes Table all notes associated with deleted wine
            try (PreparedStatement removeNotePstmt = conn.prepareStatement(deleteFromTastingNotesTable)) {
                removeNotePstmt.setInt(1, id);
                removeNotePstmt.executeUpdate();
            }

            return true;
        } catch (SQLException e) {
            log.error(new ParameterizedMessage("Error occurred while deleting wine record with {} ", id, e));
        }
        return false;
    }

    /**
     * Updates a wine record in the database along with its awards, tasting notes, location and a tasters' and
     * scores pair. Updates tables for a given WineID with the provided information from the given `Wine` object.
     * @param id The ID of the wine record to update.
     * @param entry The `Wine` object containing the new details.
     * @return 0 if the update was successful; 1 if an error occurred.
     */
    @Override
    public int update(Integer id, Wine entry) {
        String sqlGetLocation = "SELECT LocID " +
                "FROM WineTable " +
                "WHERE ID = ?";


        String sqlWineTable = "UPDATE WineTable " +
                "SET Name = ?, Vintage = ?, Variety = ?, Price = ?, Winery = ?, Wishlisted = ?, Favourited = ?, Description = ? , LocID = ? " +
                "WHERE ID = ?";

        String deleteFromWineAwardsTable = "DELETE FROM WineAwards WHERE Wine_ID=?";

        String sqlAwards = "INSERT INTO WineAwards (Wine_ID, Award) VALUES (?, ?)";


        String sqlCheckTastingNotes = "SELECT Tasting_Note_ID FROM TastingNote WHERE Wine_ID=? ";

        String sqlTastingNotes = "UPDATE TastingNote " +
                "SET Note = ? " +
                "WHERE Wine_ID = ?";

        String sqlMakeTastingNote = "INSERT INTO TastingNote (Note, Wine_ID) VALUES (?, ?) ";

        String sqlDeleteNote = "DELETE FROM TastingNote Where Wine_ID=? ";

        String sqlFindTaster = "SELECT Taster_ID FROM Taster WHERE Tname = ?";

        String sqlTaster = "INSERT INTO Taster (Tname) VALUES (?)";

        String sqlJudgedBy = "INSERT INTO JudgedBy (WineID, Score, Taster_ID) VALUES (?, ?, ?)";

        String deleteFromJudgedBy = "DELETE FROM JudgedBy WHERE WineID=?";

        // get prepared statements
        try (Connection conn = manager.connect()) {
            PreparedStatement pstmtWineTable = conn.prepareStatement(sqlWineTable);
            PreparedStatement pstmTastingNotes = conn.prepareStatement(sqlTastingNotes);
            PreparedStatement stmtJudgedBy = conn.prepareStatement(sqlJudgedBy, Statement.RETURN_GENERATED_KEYS);
            PreparedStatement pstmtCheckTatstingNotes = conn.prepareStatement(sqlCheckTastingNotes);
            PreparedStatement stmtFindTaster = conn.prepareStatement(sqlFindTaster);
            PreparedStatement pstmtMakeTastingNote = conn.prepareStatement(sqlMakeTastingNote);
            PreparedStatement pstmtDeleteNote = conn.prepareStatement(sqlDeleteNote);
            PreparedStatement stmtTaster = conn.prepareStatement(sqlTaster, Statement.RETURN_GENERATED_KEYS);
            PreparedStatement pstmtLocation = conn.prepareStatement(sqlGetLocation);
            PreparedStatement removeAwardsPstmt = conn.prepareStatement(deleteFromWineAwardsTable);
            PreparedStatement stmtAwards = conn.prepareStatement(sqlAwards);
            PreparedStatement removeScoresPstmt = conn.prepareStatement(deleteFromJudgedBy);


            // update country and region from LocationDAO
            int currentLocID = -1;
            pstmtLocation.setInt(1, id);
            try (ResultSet rs = pstmtLocation.executeQuery()) {
                if (rs.next()) {
                    currentLocID = rs.getInt("LocID");
                }
            }
            Location location = new Location(entry.getCountry(), entry.getRegion());
            int newLocID = locationDAO.update(currentLocID, location);

            // Set parameters for WineTable
            pstmtWineTable.setString(1, entry.getName());
            pstmtWineTable.setInt(2, entry.getVintage());
            pstmtWineTable.setString(3, entry.getVariety());
            pstmtWineTable.setDouble(4, entry.getPrice());
            pstmtWineTable.setString(5, entry.getWinery());
            pstmtWineTable.setInt(6, entry.getWishlisted());
            pstmtWineTable.setInt(7, entry.getFavourited());
            pstmtWineTable.setString(8, entry.getDescription());
            pstmtWineTable.setInt(9, newLocID);
            pstmtWineTable.setInt(10, id);
            pstmtWineTable.executeUpdate();

            // Delete all awards that were originally associated with the wine
            removeAwardsPstmt.setInt(1, id);
            removeAwardsPstmt.executeUpdate();

            // Go through the list of awards provided and add them to the wine
            for (String award : entry.getAwards()) {
                stmtAwards.setInt(1, id);
                stmtAwards.setString(2, award);
                stmtAwards.executeUpdate();
            }

            // Set parameters for TastingNotes
            int rowsAffectedTastingNotes = 0;
            pstmtCheckTatstingNotes.setInt(1, id);
            ResultSet rsCheck = pstmtCheckTatstingNotes.executeQuery();
            if (rsCheck.next()) {
                if (entry.getNote() == null) {
                    pstmtDeleteNote.setInt(1, id);
                    rowsAffectedTastingNotes = pstmtDeleteNote.executeUpdate();
                } else {
                    pstmTastingNotes.setString(1, entry.getNote());
                    pstmTastingNotes.setInt(2, id);
                    rowsAffectedTastingNotes = pstmTastingNotes.executeUpdate();
                }
            } else {
                if (entry.getNote() != null) {
                    pstmtMakeTastingNote.setString(1, entry.getNote());
                    pstmtMakeTastingNote.setInt(2, id);
                    rowsAffectedTastingNotes = pstmtMakeTastingNote.executeUpdate();
                }
            }

            // Delete all scores that were originally associated with the wine
            removeScoresPstmt.setInt(1, id);
            removeScoresPstmt.executeUpdate();

            // Ensure the sizes of the tasters and scores lists are the same
            List<String> tasters = entry.getTasters();
            List<Integer> scores = entry.getScores();

            if (scores.size() != 0) {
                if (tasters.size() == scores.size()) {
                    for (int i = 0; i < tasters.size(); i++) {
                        int tasterID;
                        stmtFindTaster.setString(1, tasters.get(i));
                        ResultSet rsTaster = stmtFindTaster.executeQuery();

                        // Insert the taster into the Taster table
                        stmtTaster.setString(1, tasters.get(i));
                        stmtTaster.executeUpdate();

                        // Retrieve the generated tasterID key
                        ResultSet tasterKeys = stmtTaster.getGeneratedKeys();
                        if (tasterKeys.next()) {
                            tasterID = tasterKeys.getInt(1);

                            // Insert the wineID, score, and tasterID into the JudgedBy table
                            stmtJudgedBy.setInt(1, id);
                            stmtJudgedBy.setInt(2, scores.get(i));  // Match score with taster
                            stmtJudgedBy.setInt(3, tasterID);
                            stmtJudgedBy.executeUpdate();
                        }
                    }
                } else {
                    // Handle the case where the lists are not the same size
                    throw new SQLException("Mismatch between the number of tasters and scores");
                }
            }

            // Check total rows affected
            if (currentLocID != newLocID) {
                return 0;
            }
            return 0; // Return 0 for success if at least one row was updated
        } catch (SQLException e) {
            log.error(new ParameterizedMessage("Error occurred while updating wine record with ID " + id, e));
            return 1; // Return 1 for error
        }
    }

    /**
     * Retrieves the number of wines from a specified region.
     * This method counts how many wine entries exist in the database where the region matches the given parameter.
     * @param region the region to filter wines by.
     * @return the number of wines from the specified region.
     */
    public int getNumWinesFromRegion(String region){
        int numWines = 0;
        String selectStatement = "SELECT COUNT(*) AS num_wines " +
                "FROM WineTable " +
                "WHERE WineTable.LocID in (SELECT LocID FROM Location WHERE Region=?)";
        PreparedStatement pstmt;

        try (Connection conn = manager.connect()) {
            pstmt = conn.prepareStatement(selectStatement);
            pstmt.setString(1, region);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                numWines = rs.getInt("num_wines");
            }
        } catch (SQLException e) {
            log.error("Error occurred while retrieving regions " + e);
        }
        return numWines;
    }


    /**
     * Retrieves a list of unique attributes from the `WineTable` based on the specified parameter.
     * @param parameters A string that specifies the attribute to query ("Variety", "Price", or "Vintage").
     * @return A list of unique attributes of type T, or `null` if an error occurs.
     * @throws ClassCastException If a type mismatch occurs while casting the result.
     */
    public <T> List<T> getUniqueAttributes(String parameters) {
        String sqlVariety = "SELECT DISTINCT Variety FROM WineTable";
        String sqlVintage = "SELECT DISTINCT Vintage FROM WineTable";
        String sqlPrice = "SELECT DISTINCT Price FROM WineTable";
        List<T> attributes = new ArrayList<>();
        PreparedStatement pstmt;
        try (Connection conn = manager.connect()) {
            if (Objects.equals(parameters, "Variety")) {
                pstmt = conn.prepareStatement(sqlVariety);
            } else if (Objects.equals(parameters, "Price")) {
                pstmt = conn.prepareStatement(sqlPrice);
            } else {
                pstmt = conn.prepareStatement(sqlVintage);
            }

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Object value;
                if (Objects.equals(parameters, "Variety")) {
                    value = rs.getString("Variety");
                } else if (Objects.equals(parameters, "Price")) {
                    value = rs.getDouble("Price");
                } else {
                    value = rs.getInt("Vintage");
                }
                attributes.add((T) value);
            }
            return attributes;
        } catch (SQLException e) {
            log.error(new ParameterizedMessage("Error occurred while retrieving attributes: " + e));
        } catch (ClassCastException e) {
            log.error(new ParameterizedMessage("Type mismatch in casting: " + e));
        }
        return attributes;
    }

    /**
     * Sorts by the given parameter from dropdown ("None", "Vintage", "Price", "Score").
     * Called by WineService's sortBy method from TableViewController's onSortBySelected method.
     * Table rows in the GUI are then refreshed with the sorted list within TableViewController.
     * @param sortByValue Given parameter from dropdown
     * @return list of Wine objects in sorted order.
     */
    public List<Wine> sortBy(String sortByValue) {
        String sortQuery = """
                SELECT * FROM WineTable 
                INNER JOIN Location ON WineTable.LocID = Location.LocID 
                LEFT JOIN WineAwards ON WineTable.id = WineAwards.Wine_ID 
                LEFT JOIN JudgedBy ON WineTable.id = JudgedBy.WineID 
                LEFT JOIN Taster ON JudgedBy.Taster_ID = Taster.Taster_ID 
                LEFT JOIN TastingNote ON WineTable.id = TastingNote.Wine_ID
                """;
        if (!Objects.equals(sortByValue, "None")) {
            sortQuery += "ORDER BY " + sortByValue;
        }
        sortQuery += " LIMIT " + limitAmount;
        try (Connection conn = manager.connect()){
            PreparedStatement stmt = conn.prepareStatement(sortQuery);
            ResultSet rs = stmt.executeQuery();
            return getWinesFromResultSet(rs);
        } catch (SQLException e) {
            log.error("An error occurred trying to sort from dropdown ", e);
            List<Wine> emptyWineList = new ArrayList<>();
            return emptyWineList;
        }
    }

    /**
     * Retrieves a list of Wine objects that are either favourited or wishlisted based on the specified parameter.
     * This method executes a SQL query to retrieve the IDs of wines that are marked as either favourited or wishlisted
     * in the database, depending on the value of the parameter. It then fetches the Wine objects associated with these
     * IDs and returns them in a list.
     * @param paramter a String that determines whether to retrieve favourited or wishlisted wines.
     * Must be either "Favourites" or "Wishlist".
     * @return a list of Wine objects that are either favourited or wishlisted, or null if an error occurs
     * during the database query.
     */
    public List<Wine> getFaveWish(String paramter) {
        String sqlFaves = "SELECT ID FROM WineTable WHERE Favourited=?";
        String sqlWish = "SELECT ID FROM WineTable WHERE Wishlisted=?";
        List<Integer> ids = new ArrayList<>();
        ResultSet rs;
        List<Wine> wines = new ArrayList<>();
        try (Connection conn = manager.connect()) {
            if (Objects.equals(paramter, "Favourites")) {
                PreparedStatement pstmt = conn.prepareStatement(sqlFaves);
                pstmt.setInt(1, 1);
                rs = pstmt.executeQuery();
            } else {
                PreparedStatement pstmt = conn.prepareStatement(sqlWish);
                pstmt.setInt(1, 1);
                rs = pstmt.executeQuery();
            }
            while (rs.next()) {
                ids.add(rs.getInt("ID"));
            }
        } catch (SQLException e) {
            log.error("Error occurred while getting wine ids for favourites or wishlist " + e);
            return wines;
        }
        for (int id: ids) {
            wines.add(getOne(id));
        }
        return wines;
    }

    /**
     * Retrieves a list of wines that have tasting notes associated with them.
     * @return a list containing wine objects
     */
    public List<Wine> getNotedWines() {
        String sql = "SELECT Wine_ID FROM TASTINGNOTE";
        List<Wine> wines = new ArrayList<>();
        List<Integer> ids = new ArrayList<>();
        try (Connection conn = manager.connect()) {
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                ids.add(rs.getInt("Wine_ID"));
            }
        } catch (SQLException e) {
            log.error("Error occurred while getting wine ids for favourites or wishlist " + e);
            return wines;
        }
        for (int id: ids) {
            wines.add(getOne(id));
        }
        return wines;
    }
    /**
     * Retrieves the ID of the last wine in the DB.
     * @return an integer which is the ID of the last wine.
     */
    public int getLastID() {
        int lastID = -1;
        DatabaseManager manager = DatabaseManager.getInstance(false);
        String getLastID = "SELECT MAX(ID) AS last_id FROM WineTable";
        try (Connection conn = manager.connect()) {
            try (PreparedStatement storePstmt = conn.prepareStatement(getLastID)) {
                try (ResultSet rs = storePstmt.executeQuery()) {
                    if (rs.next()) {
                        lastID = rs.getInt("last_id");
                    }
                }
            }
        } catch (SQLException e) {
            log.error(new ParameterizedMessage("Error getting last ID in the DB ", e));
        }
        return lastID;
    }
}