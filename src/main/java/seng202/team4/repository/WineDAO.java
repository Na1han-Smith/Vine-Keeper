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

    /**
     * Gets a batch of results based on a search function. Builds query dynamically.
     * Called by TableViewController
     * @param parameters List of form [searchBar, country, region, variety, yearMin, yearMax, priceMin, priceMax]
     * @return list of wines which match ALL search conditions entered by filters and search bar.
     */

    @Override
    public List<Wine> getBatch(List<String> parameters) {
        //System.out.println(parameters);
        String query = buildWineBatchQuery(parameters);
        try (Connection conn = manager.connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            conn.setAutoCommit(false);
            setPreparedStatementParameters(stmt, parameters, getSearchWords(parameters));
            ResultSet rs = stmt.executeQuery();

            return getWinesFromResultSet(rs);
        } catch (SQLException e) {
            log.error("Error occurred while searching", e);
        }
        return Collections.emptyList();
    }

    private String buildWineBatchQuery(List<String> parameters) {
        StringBuilder query = new StringBuilder();
        query.append("SELECT * FROM WineTable ")
                .append("INNER JOIN Location ON WineTable.LocID = Location.LocID ")
                .append("LEFT JOIN WineAwards ON WineTable.id = WineAwards.Wine_ID ")
                .append("LEFT JOIN JudgedBy ON WineTable.id = JudgedBy.WineID ")
                .append("LEFT JOIN Taster ON JudgedBy.Taster_ID = Taster.Taster_ID ")
                .append("LEFT JOIN TastingNote ON WineTable.id = TastingNote.Wine_ID ")
                .append("WHERE 1=1");

        addFiltersToQuery(parameters, query);
        addSearchConditionsToQuery(parameters.get(0), query);

        return query.toString();
    }

    private void addFiltersToQuery(List<String> parameters, StringBuilder query) {
        if (parameters.get(1) != null) query.append(" AND country LIKE ?");
        if (parameters.get(2) != null) query.append(" AND region LIKE ?");
        if (parameters.get(3) != null) query.append(" AND variety LIKE ?");
        if (parameters.get(4) != null) query.append(" AND vintage >= ?");
        if (parameters.get(5) != null) query.append(" AND vintage <= ?");
        if (parameters.get(6) != null) query.append(" AND price >= ?");
        if (parameters.get(7) != null) query.append(" AND price <= ?");
    }

    private void addSearchConditionsToQuery(String searchText, StringBuilder query) {
        if (searchText != null && !searchText.isEmpty()) {
            // Split the search text into individual terms by whitespace
            String[] searchTerms = searchText.trim().split("\\s+");
            List<String> fields = Arrays.asList("name", "variety", "country", "region", "winery", "description");

            // Begin the search conditions
            query.append(" AND (");

            for (int termIndex = 0; termIndex < searchTerms.length; termIndex++) {
                if (termIndex > 0) {
                    query.append(" AND ");
                }
                query.append("(");
                // Add LIKE clauses for each field for the current search term
                for (int fieldIndex = 0; fieldIndex < fields.size(); fieldIndex++) {
                    if (fieldIndex > 0) {
                        query.append(" OR ");
                    }
                    query.append(fields.get(fieldIndex)).append(" LIKE ?");
                }
                query.append(")");
            }
            query.append(")");
        }
    }

    /**
     * Sets the parameters for a prepared SQL statement using the provided filtering values.
     * @param stmt The PreparedStatement to set the parameters for.
     * @param parameters The list of parameters for filtering (e.g., country, region, variety, etc.).
     * @param searchWords A list of search terms for querying text fields (e.g., name, variety).
     * @throws SQLException If an error occurs while setting the statement parameters.
     */
    private void setPreparedStatementParameters(PreparedStatement stmt, List<String> parameters, List<String> searchWords) throws SQLException {
        //System.out.println(stmt);
        //System.out.println(searchWords);
        List<String> fields = new ArrayList<>(
                Arrays.asList("name", "variety", "country", "region", "winery", "description"));

        int paramIndex = 1;

        // Set filter parameters
        for (int i = 1; i <= 7; i++) {
            if (parameters.get(i) != null) {
                stmt.setString(paramIndex++, "%" + parameters.get(i) + "%");
            }
        }

        // Set search words for each field in the search bar input
        if (!searchWords.isEmpty()) {
            for (String searchWord : searchWords) {
                for (String field : fields) {
                    stmt.setString(paramIndex++, "%" + searchWord + "%");
                }
            }
        }
    }

    /**
     * Takes a list of filter and search parameters and returns a list of words entered into the search bar by the user
     * @param parameters List of form [searchBar, country, region, variety, yearMin, yearMax, priceMin, priceMax]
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
     * Converts the ResultSet from a SQL query into a List of Wine objects.
     * @param rs The ResultSet containing the results of a SQL query.
     * @return A List of Wine objects representing the wines in the ResultSet.
     */
    private List<Wine> getWinesFromResultSet(ResultSet rs) {
        List<Wine> wines = new ArrayList<>();
        Wine wine = null;
        int lastWineId = -1;
        List<Integer> scores = new ArrayList<>();
        List<String> tasters = new ArrayList<>();
        List<String> awards = new ArrayList<>();

        try {
            while (rs.next()) {
                int id = rs.getInt("ID");

                if (id != lastWineId) {
                    if (wine != null) {
                        wine.setAwards(awards);
                        wine.setScores(scores);
                        wine.setTasters(tasters);
                        wines.add(wine);
                    }

                    awards = new ArrayList<>();
                    scores = new ArrayList<>();
                    tasters = new ArrayList<>();

                    String name = rs.getString("Name");
                    String variety = rs.getString("Variety");
                    int vintage = rs.getInt("Vintage");
                    float price = rs.getFloat("Price");
                    String country = rs.getString("Country");
                    String region = rs.getString("Region");
                    String winery = rs.getString("Winery");
                    String description = rs.getString("Description");
                    String note = rs.getString("Note");
                    int wishlisted = rs.getInt("Wishlisted");
                    int favourited = rs.getInt("Favourited");

                    wine = new Wine(id, name, variety, vintage, price, country, region, winery, description, awards, scores, tasters, note, wishlisted, favourited);
                    lastWineId = id;
                }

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

            if (wine != null) {
                wine.setAwards(awards);
                wine.setScores(scores);
                wine.setTasters(tasters);
                wines.add(wine);
            }

        } catch (SQLException e) {
            log.error("Error occurred while retrieving wines from result set", e);
        }
        return wines;
    }


    /**
     * Gets a batch of results based on a search function. Builds query dynamically.
     * Called by TableViewController
     * @param parameters List of form [searchBar, country, region, variety, yearMin, yearMax, priceMin, priceMax]
     * @return list of wines which match ALL search conditions entered by filters and search bar.
     */

    public HashMap<String, Integer> getGraphBatch(List<String> parameters, List<String> graphAxis) {
        String query = buildGraphBatchQuery(parameters, graphAxis);
        try (Connection conn = manager.connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            setParametersForGraphQuery(stmt, parameters);
            ResultSet rs = stmt.executeQuery();
            return extractGraphData(rs);

        } catch (SQLException e) {
            log.error("Error occurred while retrieving data for graphing", e);
        }
        return null;
    }

    private String buildGraphBatchQuery(List<String> parameters, List<String> graphAxis) {
        String axisX = graphAxis.get(0);
        String axisY = graphAxis.get(1);

        StringBuilder query = new StringBuilder("SELECT ").append(axisX).append(", ROUND(AVG(").append(axisY).append("), 0) AS AxisY ")
                .append("FROM WineTable ")
                .append("JOIN Location ON WineTable.LocID = Location.LocID ")
                .append("JOIN JudgedBy ON WineTable.id = JudgedBy.WineID ")
                .append("WHERE 1=1");

        addFiltersToQuery(parameters, query);
        query.append(" GROUP BY ").append(axisX);

        return query.toString();
    }

    private void setParametersForGraphQuery(PreparedStatement stmt, List<String> parameters) throws SQLException {
        int paramIndex = 1;
        for (int i = 1; i <= 7; i++) {
            if (parameters.get(i) != null) {
                stmt.setString(paramIndex++, "%" + parameters.get(i) + "%");
            }
        }
    }

    private HashMap<String, Integer> extractGraphData(ResultSet rs) throws SQLException {
        HashMap<String, Integer> graphData = new HashMap<>();
        while (rs.next()) {
            graphData.put(rs.getString(1), rs.getInt("AxisY"));
        }
        //System.out.println("Data: " + graphData);
        return graphData;
    }


    @Override
    public Wine getOne(Integer id) {
        String sql = "SELECT ID, Name, Vintage, Variety, Price, Winery, Wishlisted, Favourited, Description, Country, Region, Note, Score, TName, Award " +
                "FROM WineTable " +
                "LEFT JOIN main.JudgedBy JB on WineTable.ID = JB.WineID " +
                "LEFT JOIN main.TastingNote TN on WineTable.ID = TN.Wine_ID " +
                "LEFT JOIN main.Location L on L.LocID = WineTable.LocID " +
                "LEFT JOIN main.Taster T on T.Taster_ID = JB.Taster_ID " +
                "LEFT JOIN main.WineAwards WA on WineTable.ID = WA.Wine_ID " +
                "WHERE WineTable.ID=?";

        try (Connection conn = manager.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            return processWineResultSet(rs);
        } catch (SQLException e) {
            log.error(new ParameterizedMessage("Error occurred while retrieving wine record with ID {}", id), e);
        }
        return null;
    }

    /**
     * Processes a ResultSet to extract wine data and create a Wine object.
     * @param rs The ResultSet containing the wine data.
     * @return A Wine object populated with the data from the ResultSet.
     * @throws SQLException If an error occurs while processing the ResultSet.
     */
    private Wine processWineResultSet(ResultSet rs) throws SQLException {
        Wine wine = null;
        List<Integer> scores = new ArrayList<>();
        List<String> tasters = new ArrayList<>();
        List<String> awards = new ArrayList<>();

        while (rs.next()) {
            if (wine == null) {
                wine = initializeWine(rs, awards, scores, tasters);
            }

            addAwardIfNotExists(rs, awards);
            addScoreAndTasterIfNotExists(rs, scores, tasters);
        }

        if (wine != null) {
            wine.setAwards(awards);
            wine.setScores(scores);
            wine.setTasters(tasters);
        }

        return wine;
    }

    /**
     * Initializes a Wine object with basic information from the ResultSet.
     * @param rs The ResultSet containing the wine data.
     * @param awards A list to store awards related to the wine.
     * @param scores A list to store scores related to the wine.
     * @param tasters A list to store tasters related to the wine.
     * @return A Wine object populated with the basic data from the ResultSet.
     * @throws SQLException If an error occurs while reading the ResultSet.
     */
    private Wine initializeWine(ResultSet rs, List<String> awards, List<Integer> scores, List<String> tasters) throws SQLException {
        int id = rs.getInt("ID");
        String name = rs.getString("Name");
        String variety = rs.getString("Variety");
        int vintage = rs.getInt("Vintage");
        float price = rs.getFloat("Price");
        String country = rs.getString("Country");
        String region = rs.getString("Region");
        String winery = rs.getString("Winery");
        String description = rs.getString("Description");
        String note = rs.getString("Note");
        int wishlisted = rs.getInt("Wishlisted");
        int favourited = rs.getInt("Favourited");

        return new Wine(id, name, variety, vintage, price, country, region, winery, description, awards, scores, tasters, note, wishlisted, favourited);
    }

    /**
     * Adds an award to the list if it doesn't already exist.
     * @param rs The ResultSet containing the award data.
     * @param awards The list of awards to update.
     * @throws SQLException If an error occurs while reading the ResultSet.
     */
    private void addAwardIfNotExists(ResultSet rs, List<String> awards) throws SQLException {
        String award = rs.getString("Award");
        if (award != null && !awards.contains(award)) {
            awards.add(award);
        }
    }

    /**
     * Adds a score and taster to the lists if they don't already exist.
     * @param rs The ResultSet containing the score and taster data.
     * @param scores The list of scores to update.
     * @param tasters The list of tasters to update.
     * @throws SQLException If an error occurs while reading the ResultSet.
     */
    private void addScoreAndTasterIfNotExists(ResultSet rs, List<Integer> scores, List<String> tasters) throws SQLException {
        int score = rs.getInt("Score");
        String taster = rs.getString("TName");
        if (taster != null && !tasters.contains(taster)) {
            scores.add(score);
            tasters.add(taster);
        }
    }

    @Override
    public boolean add(Wine entry) {
        try (Connection conn = manager.connect()) {
            conn.setAutoCommit(false);

            int locID = insertOrRetrieveLocation(entry, conn);
            int wineID = insertWineEntry(entry, conn, locID);
            insertWineAwards(entry, conn, wineID);
            insertJudgedBy(entry, conn, wineID);
            insertTastingNoteIfExists(entry, conn, wineID);

            conn.commit();
            return true;

        } catch (SQLException e) {
            log.error("Error occurred while adding a new entry", e);
            return false;
        }
    }

    private int insertOrRetrieveLocation(Wine entry, Connection conn) throws SQLException {
        String sqlFindLocation = "SELECT LocID FROM Location WHERE Country=? AND Region=?";
        try (PreparedStatement stmtFindLocation = conn.prepareStatement(sqlFindLocation)) {
            stmtFindLocation.setString(1, entry.getCountry());
            stmtFindLocation.setString(2, entry.getRegion());
            ResultSet rsFind = stmtFindLocation.executeQuery();

            if (rsFind.next()) {
                return rsFind.getInt("LocID");
            }
        }

        String sqlAddLocation = "INSERT INTO Location (Country, Region) VALUES (?, ?)";
        try (PreparedStatement stmtAddLocation = conn.prepareStatement(sqlAddLocation, Statement.RETURN_GENERATED_KEYS)) {
            stmtAddLocation.setString(1, entry.getCountry());
            stmtAddLocation.setString(2, entry.getRegion());
            stmtAddLocation.executeUpdate();
            ResultSet locKeys = stmtAddLocation.getGeneratedKeys();
            if (locKeys.next()) {
                return locKeys.getInt(1);
            }
        }
        throw new SQLException("Failed to insert or retrieve location");
    }

    private int insertWineEntry(Wine entry, Connection conn, int locID) throws SQLException {
        String sqlWine = "INSERT INTO WineTable (Name, Vintage, Variety, Price, Winery, Wishlisted, Favourited, Description, LocID) VALUES(?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement stmtWine = conn.prepareStatement(sqlWine, Statement.RETURN_GENERATED_KEYS)) {
            stmtWine.setString(1, entry.getName());
            stmtWine.setInt(2, entry.getVintage());
            stmtWine.setString(3, entry.getVariety());
            stmtWine.setDouble(4, entry.getPrice());
            stmtWine.setString(5, entry.getWinery());
            stmtWine.setInt(6, 0);
            stmtWine.setInt(7, 0);
            stmtWine.setString(8, entry.getDescription());
            stmtWine.setInt(9, locID);
            stmtWine.executeUpdate();

            ResultSet wineKeys = stmtWine.getGeneratedKeys();
            if (wineKeys.next()) {
                return wineKeys.getInt(1);
            }
        }
        throw new SQLException("Failed to insert wine entry");
    }

    private void insertWineAwards(Wine entry, Connection conn, int wineID) throws SQLException {
        String sqlAwards = "INSERT INTO WineAwards (Wine_ID, Award) VALUES (?, ?)";
        try (PreparedStatement stmtAwards = conn.prepareStatement(sqlAwards)) {
            for (String award : entry.getAwards()) {
                stmtAwards.setInt(1, wineID);
                stmtAwards.setString(2, award);
                stmtAwards.executeUpdate();
            }
        }
    }

    private void insertJudgedBy(Wine entry, Connection conn, int wineID) throws SQLException {
        String sqlFindTaster = "SELECT Taster_ID FROM Taster WHERE Tname = ?";
        String sqlInsertTaster = "INSERT INTO Taster (Tname) VALUES (?)";
        String sqlJudgedBy = "INSERT INTO JudgedBy (WineID, Score, Taster_ID) VALUES (?, ?, ?)";

        try (PreparedStatement stmtFindTaster = conn.prepareStatement(sqlFindTaster);
             PreparedStatement stmtInsertTaster = conn.prepareStatement(sqlInsertTaster, Statement.RETURN_GENERATED_KEYS);
             PreparedStatement stmtJudgedBy = conn.prepareStatement(sqlJudgedBy)) {

            List<String> tasters = entry.getTasters();
            List<Integer> scores = entry.getScores();

            if (tasters.size() != scores.size()) {
                throw new SQLException("Mismatch between the number of tasters and scores");
            }

            for (int i = 0; i < tasters.size(); i++) {
                String tasterName = tasters.get(i);
                int tasterID;

                // Try to find an existing taster in the Taster table
                stmtFindTaster.setString(1, tasterName);
                ResultSet rs = stmtFindTaster.executeQuery();
                if (rs.next()) {
                    tasterID = rs.getInt("Taster_ID");
                } else {
                    // If the taster doesn't exist, insert the taster into the Taster table
                    stmtInsertTaster.setString(1, tasterName);
                    stmtInsertTaster.executeUpdate();

                    // Get the generated Taster ID
                    ResultSet tasterKeys = stmtInsertTaster.getGeneratedKeys();
                    if (tasterKeys.next()) {
                        tasterID = tasterKeys.getInt(1);
                    } else {
                        throw new SQLException("Failed to insert new taster");
                    }
                }

                // Insert into JudgedBy table with the corresponding score and taster ID
                stmtJudgedBy.setInt(1, wineID);
                stmtJudgedBy.setInt(2, scores.get(i));
                stmtJudgedBy.setInt(3, tasterID);
                stmtJudgedBy.executeUpdate();
            }
        }
    }

    private void insertTastingNoteIfExists(Wine entry, Connection conn, int wineID) throws SQLException {
        if (entry.getNote() != null && !entry.getNote().isEmpty()) {
            String sqlTastingNote = "INSERT INTO TastingNote (note, wine_ID) VALUES (?, ?)";
            try (PreparedStatement stmtTastingNote = conn.prepareStatement(sqlTastingNote)) {
                stmtTastingNote.setString(1, entry.getNote());
                stmtTastingNote.setInt(2, wineID);
                stmtTastingNote.executeUpdate();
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
            List<T> attributes = new ArrayList<>();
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
        return null;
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
            return null;
        }
        List<Wine> wines = new ArrayList<>();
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

        List<Integer> ids = new ArrayList<>();
        try (Connection conn = manager.connect()) {
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                ids.add(rs.getInt("Wine_ID"));
            }
        } catch (SQLException e) {
            log.error("Error occurred while getting wine ids for favourites or wishlist " + e);
            return null;
        }
        List<Wine> wines = new ArrayList<>();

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