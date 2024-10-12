package seng202.team4.repository;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.message.ParameterizedMessage;
import seng202.team4.models.Location;
import seng202.team4.models.Wine;
import java.sql.*;
import java.util.*;

/**
 * An implementation of the DAOInterface designed to access and manipulate database information related to a Wine
 *
 * @author amc525, bir17, for21, hgr82, nsm96, the82
 */
public class WineDAO implements DAOInterface<Wine, Integer> {
    private static final Logger log = LogManager.getLogger(WineDAO.class);
    private final LocationDAO locationDAO = new LocationDAO();
    DatabaseManager manager = DatabaseManager.getInstance(false);

    /**
     * Gets a batch of results based on a search function. Builds query dynamically.
     * Called by TableViewController
     *
     * @param parameters List of form [searchBar, country, region, variety, yearMin, yearMax, priceMin, priceMax]
     * @return list of wines which match ALL search conditions entered by filters and search bar.
     */
    @Override
    public List<Wine> getBatch(List<String> parameters) {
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

    /**
     * Builds a dynamic SQL query for retrieving a batch of wines.
     *
     * @param parameters The list of filter and search parameters.
     * @return The SQL query as a string.
     */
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

    /**
     * Adds filter conditions to the SQL query based on provided parameters.
     *
     * @param parameters The list of filter parameters.
     * @param query The SQL query being constructed.
     */
    private void addFiltersToQuery(List<String> parameters, StringBuilder query) {
        if (parameters.get(1) != null) query.append(" AND country LIKE ?");
        if (parameters.get(2) != null) query.append(" AND region LIKE ?");
        if (parameters.get(3) != null) query.append(" AND variety LIKE ?");
        if (parameters.get(4) != null) query.append(" AND vintage >= ?");
        if (parameters.get(5) != null) query.append(" AND vintage <= ?");
        if (parameters.get(6) != null) query.append(" AND price >= ?");
        if (parameters.get(7) != null) query.append(" AND price <= ?");
    }

    /**
     * Adds search conditions to the SQL query for search bar input.
     *
     * @param searchText The search text entered by the user.
     * @param query The SQL query being constructed.
     */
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
     *
     * @param stmt        The PreparedStatement to set the parameters for.
     * @param parameters  The list of parameters for filtering (e.g., country, region, variety, etc.).
     * @param searchWords A list of search terms for querying text fields (e.g., name, variety).
     * @throws SQLException If an error occurs while setting the statement parameters.
     */
    private void setPreparedStatementParameters(PreparedStatement stmt, List<String> parameters, List<String> searchWords) throws SQLException {
        List<String> fields = new ArrayList<>(
                Arrays.asList("name", "variety", "country", "region", "winery", "description"));

        int paramIndex = 1;

        // Set filter parameters for country, region, and variety (string filters)
        for (int i = 1; i <= 3; i++) {
            if (parameters.get(i) != null) {
                stmt.setString(paramIndex++, "%" + parameters.get(i) + "%");
            }
        }

        // Set filter parameters for vintage and price (numeric filters)
        if (parameters.get(4) != null) {
            stmt.setInt(paramIndex++, Integer.parseInt(parameters.get(4)));
        }
        if (parameters.get(5) != null) {
            stmt.setInt(paramIndex++, Integer.parseInt(parameters.get(5)));
        }
        if (parameters.get(6) != null) {
            stmt.setFloat(paramIndex++, Float.parseFloat(parameters.get(6)));
        }
        if (parameters.get(7) != null) {
            stmt.setFloat(paramIndex++, Float.parseFloat(parameters.get(7)));
        }

        // Set search words for each field in the search bar input
        if (searchWords != null && !searchWords.isEmpty()) {
            for (String searchWord : searchWords) {
                for (String field : fields) {
                    stmt.setString(paramIndex++, "%" + searchWord + "%");
                }
            }
        }
    }

    /**
     * Takes a list of filter and search parameters and returns a list of words entered into the search bar by the user
     *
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
     *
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
     *
     * @param parameters List of form [searchBar, country, region, variety, yearMin, yearMax, priceMin, priceMax]
     * @return list of wines which match ALL search conditions entered by filters and search bar.
     */

    public HashMap<String, Integer> getGraphBatch(List<String> parameters, List<String> graphAxis) {
        String query = buildGraphBatchQuery(parameters, graphAxis);
        try (Connection conn = manager.connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            //setParametersForGraphQuery(stmt, parameters);
            setPreparedStatementParameters(stmt, parameters, null);
            ResultSet rs = stmt.executeQuery();
            return extractGraphData(rs);

        } catch (SQLException e) {
            log.error("Error occurred while retrieving data for graphing", e);
        }
        return null;
    }

    /**
     * Builds a dynamic SQL query for retrieving a batch of wines for graphing.
     *
     * @param parameters The list of filter and search parameters.
     * @return The SQL query as a string.
     */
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

    /**
     * Converts the ResultSet from a SQL query into a HashMap.
     *
     * @param rs The ResultSet containing the results of a SQL query.
     * @return A List of Wine objects representing the wines in the ResultSet.
     */
    private HashMap<String, Integer> extractGraphData(ResultSet rs) throws SQLException {
        HashMap<String, Integer> graphData = new HashMap<>();
        while (rs.next()) {
            graphData.put(rs.getString(1), rs.getInt("AxisY"));
        }
        return graphData;
    }

    /**
     * Finds details of a wine given an ID.
     *
     * @param id ID of the wine user is looking to get the details of
     * @return Wine object matching the ID given.
     */
    @Override
    public Wine getOne(Integer id) {
        StringBuilder queryBuild = new StringBuilder();
        queryBuild.append("SELECT * FROM WineTable ")
                .append("INNER JOIN Location ON WineTable.LocID = Location.LocID ")
                .append("LEFT JOIN WineAwards ON WineTable.id = WineAwards.Wine_ID ")
                .append("LEFT JOIN JudgedBy ON WineTable.id = JudgedBy.WineID ")
                .append("LEFT JOIN Taster ON JudgedBy.Taster_ID = Taster.Taster_ID ")
                .append("LEFT JOIN TastingNote ON WineTable.id = TastingNote.Wine_ID ")
                .append("WHERE WINETABLE.ID=?");
        String query = queryBuild.toString();

        try (Connection conn = manager.connect();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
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
     *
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
     *
     * @param rs      The ResultSet containing the wine data.
     * @param awards  A list to store awards related to the wine.
     * @param scores  A list to store scores related to the wine.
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
     *
     * @param rs     The ResultSet containing the award data.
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
     *
     * @param rs      The ResultSet containing the score and taster data.
     * @param scores  The list of scores to update.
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

    /**
     * Adds a new Wine entry to the database.
     *
     * @param entry The Wine object to be added.
     * @return true if the addition is successful, false otherwise.
     */
    @Override
    public boolean add(Wine entry) {
        try (Connection conn = manager.connect()) {
            conn.setAutoCommit(false);

            int locID = insertOrRetrieveLocation(entry, conn);
            int wineID = insertWineEntry(entry, conn, locID);
            updateWineAwards(conn, wineID, entry);
            updateJudgedBy(conn, wineID, entry);
            updateTastingNoteIfExists(conn, wineID, entry);

            conn.commit();
            return true;

        } catch (SQLException e) {
            log.error("Error occurred while adding a new entry", e);
            return false;
        }
    }

    /**
     * Inserts a new location or retrieves an existing one for the given wine.
     *
     * @param entry The Wine object containing location details.
     * @param conn  The database connection.
     * @return The Location ID.
     * @throws SQLException If a database access error occurs.
     */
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

    /**
     * Inserts a new wine entry into the database.
     *
     * @param entry The Wine object containing the wine details.
     * @param conn  The database connection.
     * @param locID The Location ID for the wine.
     * @return The Wine ID of the newly inserted wine.
     * @throws SQLException If a database access error occurs.
     */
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

    /**
     * Deletes a wine entry from the database.
     *
     * @param id The ID of the wine to be deleted.
     * @return true if the deletion is successful, false otherwise.
     */
    @Override
    public boolean delete(Integer id) {
        try (Connection conn = manager.connect()) {
            conn.setAutoCommit(false);

            // Retrieve the Location ID linked to this wine entry
            Integer locID = getLocationIdByWineId(conn, id);
            if (locID == -1) {
                log.warn("No wine found with ID {}", id);
                return false;
            }

            // Delete wine-related data from auxiliary tables
            deleteWineRelatedData(conn, id);

            // Delete the wine entry from WineTable
            deleteFromWineTable(conn, id);

            // Check if any other wines use the same Location ID; delete if none remain
            deleteLocationIfUnused(conn, locID);

            conn.commit();
            return true;

        } catch (SQLException e) {
            log.error(new ParameterizedMessage("Error occurred while deleting wine record with ID {}", id), e);
        }
        return false;
    }

    /**
     * Retrieves the Location ID for a given Wine ID.
     *
     * @param conn   The database connection.
     * @param wineId The ID of the wine whose location is to be retrieved.
     * @return The Location ID or null if the wine does not exist.
     * @throws SQLException If a database access error occurs.
     */
    private Integer getLocationIdByWineId(Connection conn, Integer wineId) throws SQLException {
        String query = "SELECT LocID FROM WineTable WHERE id=?";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, wineId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("LocID");
            }
        }
        return -1;
    }

    /**
     * Deletes all entries related to a given wine from auxiliary tables.
     *
     * @param conn   The database connection.
     * @param wineId The ID of the wine to delete related entries for.
     * @throws SQLException If a database access error occurs.
     */
    private void deleteWineRelatedData(Connection conn, Integer wineId) throws SQLException {
        deleteFromTable(conn, "DELETE FROM WineAwards WHERE Wine_ID=?", wineId);
        deleteFromTable(conn, "DELETE FROM TastingNote WHERE Wine_ID=?", wineId);
        deleteFromTable(conn, "DELETE FROM JudgedBy WHERE WineID=?", wineId);
    }

    /**
     * Deletes a specific wine from the WineTable.
     *
     * @param conn   The database connection.
     * @param wineId The ID of the wine to be deleted.
     * @throws SQLException If a database access error occurs.
     */
    private void deleteFromWineTable(Connection conn, Integer wineId) throws SQLException {
        deleteFromTable(conn, "DELETE FROM WineTable WHERE id=?", wineId);
    }

    /**
     * Deletes a Location ID from the Location table if it is no longer used by any wines.
     *
     * @param conn  The database connection.
     * @param locID The Location ID to be deleted.
     * @throws SQLException If a database access error occurs.
     */
    private void deleteLocationIfUnused(Connection conn, Integer locID) throws SQLException {
        String query = "SELECT COUNT(*) AS count FROM WineTable WHERE LocID=?";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, locID);
            ResultSet rs = stmt.executeQuery();
            if (rs.next() && rs.getInt("count") == 0) {
                deleteFromTable(conn, "DELETE FROM Location WHERE LocID=?", locID);
            }
        }
    }

    /**
     * Deletes entries from a specified table with the given query and parameter.
     *
     * @param conn      The database connection.
     * @param sql       The SQL query for deletion.
     * @param parameter The parameter for the SQL query (e.g., Wine ID, Location ID).
     * @throws SQLException If a database access error occurs.
     */
    private void deleteFromTable(Connection conn, String sql, Integer parameter) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, parameter);
            stmt.executeUpdate();
        }
    }

    /**
     * Updates a wine entry in the database.
     *
     * @param id    The ID of the wine to be updated.
     * @param entry The Wine object containing updated details.
     * @return 0 if the update is successful, 1 if an error occurs.
     */
    @Override
    public int update(Integer id, Wine entry) {
        try (Connection conn = manager.connect()) {
            conn.setAutoCommit(false);

            // Get the current location ID using the shared method
            int currentLocID = getLocationIdByWineId(conn, id);
            if (currentLocID == -1) {
                log.warn("No wine found with ID {}", id);
                return 1; // Return 1 for error if the wine does not exist
            }

            int newLocID = updateLocation(conn, currentLocID, entry);

            // Update wine basic information
            updateWineEntry(conn, id, entry, newLocID);

            // Delete and reinsert awards
            updateWineAwards(conn, id, entry);

            // Update tasting note (insert if does not exist)
            updateTastingNoteIfExists(conn, id, entry);

            // Delete and reinsert tasters and scores
            updateJudgedBy(conn, id, entry);

            deleteLocationIfUnused(conn, currentLocID);

            conn.commit();
            return 0; // Return 0 for success

        } catch (SQLException e) {
            log.error(new ParameterizedMessage("Error occurred while updating wine record with ID {}", id), e);
        }
        return 1; // Return 1 for error
    }


    /**
     * Updates the location entry and returns the new Location ID.
     *
     * @param conn         The database connection.
     * @param currentLocID The current Location ID.
     * @param entry        The Wine entry containing the updated location details.
     * @return The updated Location ID.
     * @throws SQLException If a database access error occurs.
     */
    private int updateLocation(Connection conn, int currentLocID, Wine entry) throws SQLException {
        Location location = new Location(entry.getCountry(), entry.getRegion());
        return locationDAO.update(currentLocID, location);
    }

    /**
     * Updates a wine entry in the database.
     *
     * @param conn   The database connection.
     * @param wineId The wine ID.
     * @param entry  The Wine object containing updated details.
     * @param locID  The updated Location ID.
     * @throws SQLException If a database access error occurs.
     */
    private void updateWineEntry(Connection conn, Integer wineId, Wine entry, int locID) throws SQLException {
        String sql = "UPDATE WineTable SET Name = ?, Vintage = ?, Variety = ?, Price = ?, Winery = ?, Wishlisted = ?, Favourited = ?, Description = ?, LocID = ? WHERE ID = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, entry.getName());
            stmt.setInt(2, entry.getVintage());
            stmt.setString(3, entry.getVariety());
            stmt.setDouble(4, entry.getPrice());
            stmt.setString(5, entry.getWinery());
            stmt.setInt(6, entry.getWishlisted());
            stmt.setInt(7, entry.getFavourited());
            stmt.setString(8, entry.getDescription());
            stmt.setInt(9, locID);
            stmt.setInt(10, wineId);
            stmt.executeUpdate();
        }
    }

    /**
     * Deletes existing awards for a wine and reinserts updated awards.
     *
     * @param conn   The database connection.
     * @param wineId The wine ID.
     * @param entry  The Wine object containing updated award details.
     * @throws SQLException If a database access error occurs.
     */
    private void updateWineAwards(Connection conn, Integer wineId, Wine entry) throws SQLException {
        deleteFromTable(conn, "DELETE FROM WineAwards WHERE Wine_ID=?", wineId);
        String sql = "INSERT INTO WineAwards (Wine_ID, Award) VALUES (?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (String award : entry.getAwards()) {
                stmt.setInt(1, wineId);
                stmt.setString(2, award);
                stmt.executeUpdate();
            }
        }
    }

    /**
     * Updates the tasting note for a wine, or inserts it if it doesn't exist.
     *
     * @param conn   The database connection.
     * @param wineId The wine ID.
     * @param entry  The Wine object containing the updated tasting note.
     * @throws SQLException If a database access error occurs.
     */
    private void updateTastingNoteIfExists(Connection conn, Integer wineId, Wine entry) throws SQLException {
        String checkNoteSql = "SELECT Tasting_Note_ID FROM TastingNote WHERE Wine_ID=?";
        try (PreparedStatement checkStmt = conn.prepareStatement(checkNoteSql)) {
            checkStmt.setInt(1, wineId);
            ResultSet rs = checkStmt.executeQuery();
            if (rs.next()) {
                if (entry.getNote() == null) {
                    deleteFromTable(conn, "DELETE FROM TastingNote WHERE Wine_ID=?", wineId);
                } else {
                    String updateNoteSql = "UPDATE TastingNote SET Note = ? WHERE Wine_ID = ?";
                    try (PreparedStatement updateStmt = conn.prepareStatement(updateNoteSql)) {
                        updateStmt.setString(1, entry.getNote());
                        updateStmt.setInt(2, wineId);
                        updateStmt.executeUpdate();
                    }
                }
            } else if (entry.getNote() != null) {
                String insertNoteSql = "INSERT INTO TastingNote (Note, Wine_ID) VALUES (?, ?)";
                try (PreparedStatement insertStmt = conn.prepareStatement(insertNoteSql)) {
                    insertStmt.setString(1, entry.getNote());
                    insertStmt.setInt(2, wineId);
                    insertStmt.executeUpdate();
                }
            }
        }
    }

    /**
     * Updates the JudgedBy table by deleting existing entries and reinserting updated scores and tasters.
     *
     * @param conn   The database connection.
     * @param wineId The wine ID.
     * @param entry  The Wine object containing updated taster and score details.
     * @throws SQLException If a database access error occurs.
     */
    private void updateJudgedBy(Connection conn, Integer wineId, Wine entry) throws SQLException {
        deleteFromTable(conn, "DELETE FROM JudgedBy WHERE WineID=?", wineId);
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
                stmtJudgedBy.setInt(1, wineId);
                stmtJudgedBy.setInt(2, scores.get(i));
                stmtJudgedBy.setInt(3, tasterID);
                stmtJudgedBy.executeUpdate();
            }
        }
    }


    /**
     * Retrieves the number of wines from a specified region.
     * This method counts how many wine entries exist in the database where the region matches the given parameter.
     *
     * @param region the region to filter wines by.
     * @return the number of wines from the specified region.
     */
    public int getNumWinesFromRegion(String region) {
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
     *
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
     *
     * @param paramter a String that determines whether to retrieve favourited or wishlisted wines.
     *                 Must be either "Favourites" or "Wishlist".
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
        return getWinesByIds(ids);
    }

    /**
     * Retrieves a list of wines that have tasting notes associated with them.
     *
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
        return getWinesByIds(ids);
    }

    private List<Wine> getWinesByIds(List<Integer> ids) {
        List<Wine> wines = new ArrayList<>();
        for (int id : ids) {
            wines.add(getOne(id));
        }
        return wines;
    }


    /**
     * Retrieves the ID of the last wine in the DB.
     *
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

    /**
     * Checks if a wine with the same properties as the provided parameters already exists in the database.
     *
     * @param parameters A list of parameters representing wine properties to check for duplicates [Name, Winery, Country, Variety, Vintage].
     * @return A list of Wine objects that are considered duplicates.
     */
    public List<Wine> checkDuplicate(List<String> parameters) {
        String query = buildDuplicateCheck(parameters);
        try (Connection conn = manager.connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            conn.setAutoCommit(false);
            setDuplicatePreparedStatement(stmt, parameters, null);
            ResultSet rs = stmt.executeQuery();

            return getDuplicatesFromResult(rs);
        } catch (SQLException e) {
            log.error("Error occurred while searching", e);
        }
        return Collections.emptyList();
    }

    /**
     * Builds a SQL query to check for duplicate wines.
     *
     * @param parameters A list of parameters representing wine properties to check for duplicates.
     * @return A string representing the SQL query for duplicate checking.
     */
    private String buildDuplicateCheck(List<String> parameters) {
        StringBuilder query = new StringBuilder();
        query.append("SELECT * FROM WineTable ")
                .append("INNER JOIN Location ON WineTable.LocID = Location.LocID ")
                .append("LEFT JOIN TastingNote ON WineTable.ID = TastingNote.Wine_ID ")
                .append("WHERE 1=1");

        addDuplicateFiltersToQuery(parameters, query);

        return query.toString();
    }

    /**
     * Adds filter conditions to the SQL query to check for duplicate wine entries.
     *
     * @param parameters A list of parameters representing wine properties to check for duplicates.
     * @param query      The SQL query being constructed.
     */
    private void addDuplicateFiltersToQuery(List<String> parameters, StringBuilder query) {
        if (parameters.get(0) != null) query.append(" AND name = ?");
        if (parameters.get(1) != null) query.append(" AND winery = ?");
        if (parameters.get(2) != null) query.append(" AND country = ?");
        if (parameters.get(3) != null) query.append(" AND variety = ?");
        if (parameters.get(4) != null) query.append(" AND vintage = ?");
    }

    /**
     * Sets the parameters for the prepared statement to check for duplicate wine entries.
     *
     * @param stmt       The PreparedStatement to set the parameters for.
     * @param parameters A list of parameters representing wine properties to check for duplicates.
     * @param searchWords Not used in this method, can be null.
     * @throws SQLException If an error occurs while setting the statement parameters.
     */
    private void setDuplicatePreparedStatement(PreparedStatement stmt, List<String> parameters, List<String> searchWords) throws SQLException {
        int paramIndex = 1;

        // Set filter parameters
        for (int i = 0; i <= 4; i++) {
            if (parameters.get(i) != null) {
                stmt.setString(paramIndex++, parameters.get(i));
            }
        }
    }

    /**
     * Converts a ResultSet from a duplicate check query into a list of Wine objects.
     *
     * @param rs The ResultSet containing the results of the duplicate check query.
     * @return A list of Wine objects that are considered duplicates.
     */
    private List<Wine> getDuplicatesFromResult(ResultSet rs) {
        List<Wine> wines = new ArrayList<>();

        try {
            while (rs.next()) {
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

                // Create a Wine object with the basic information to determine if it's a duplicate
                Wine wine = new Wine(id, name, variety, vintage, price, country, region, winery, description, new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), note, wishlisted, favourited);

                // Add the wine to the list of duplicates
                wines.add(wine);
            }
        } catch (SQLException e) {
            log.error("Error occurred while retrieving wines from result set", e);
        }
        return wines;
    }
}