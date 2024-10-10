package seng202.team4.repository;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.sqlite.SQLiteException;

import java.io.*;
import java.sql.*;

/**
 * Singleton class that manages database connections and operations.
 *
 * @author amc525, bir17, for21, hgr82, nsm96, the82
 */
public class DatabaseManager {
    private final String url;
    private static DatabaseManager instance;
    private static final Logger log = LogManager.getLogger(DatabaseManager.class);

    /**
     * Private constructor to initialize the database connection.
     * @param testing a boolean indicating if the database is for testing purposes.
     */
    private DatabaseManager(boolean testing) {
        if (testing) {
            url = "jdbc:sqlite:./src/test/resources/DBwNoData.db";
        } else {
            url = "jdbc:sqlite:./DBwTestData.db";
            if (!checkDatabaseExists(url)) {
                createDBFile();
                resetDB();
                populateDB("/sql/Deliv3DBPopulate.sql");
            }
        }
    }

    /**
     * Creates a new database file if it does not already exist.
     */
    private void createDBFile() {
        try (Connection ignored = DriverManager.getConnection(url)) {
            log.info("New Database File Created");
        } catch (SQLException e) {
            log.error("Error Creating Database File", e);
        }
    }

    /**
     * Gets the singleton instance of the DatabaseManager.
     * @param testing a boolean indicating if the database is for testing purposes.
     * @return the singleton instance of the DatabaseManager.
     */
    public static DatabaseManager getInstance(boolean testing) {
        if (instance == null) {
            instance = new DatabaseManager(testing);
        }
        return instance;
    }

    /**
     * Checks if the database file exists.
     * @param url the URL of the database.
     * @return true if the database file exists, false otherwise.
     */
    private boolean checkDatabaseExists(String url) {
        File f = new File(url.substring(12));
        return f.exists();
    }

    /**
     * Establishes a connection to the database.
     * @throws SQLException if exception
     * @return a Connection object if successful, null otherwise.
     */
        public Connection connect() throws SQLException {
        return DriverManager.getConnection(url);
    }

    /**
     * Resets the database by executing the SQL script initialiseDB.sql.
     */
    public void resetDB() {
        try {
            InputStream inputStream = getClass().getResourceAsStream("/sql/initialiseDB.sql");
            executeSQL(inputStream);
            log.info("Database Reset Successful");
        } catch (NullPointerException e) {
            log.error("Error resetting database", e);
        }
    }

    /**
     * Populates the database by executing the that passed in file path to sql script
     * @param data the file path to the sql script.
     */
    public void populateDB(String data) {
        try {
            InputStream inputStream = getClass().getResourceAsStream(data);
            executeSQL(inputStream);
            log.info("Database population successful");
        } catch (NullPointerException e) {
            log.error("Error populating test database", e);
        }
    }

    /**
     * Executes SQL statements read from an input stream.
     * @param script an InputStream containing SQL script to be executed.
     */
    public void executeSQL(InputStream script) {
        StringBuilder exeStatement = new StringBuilder();
        String line;
        int statementsExecuted = 0;
        int batchSize = 8000;
        try (Connection conn = connect();
             BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(script), 65536)) {
            conn.setAutoCommit(false);
            try (Statement statement = conn.createStatement()) {
                while ((line = bufferedReader.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty() || line.startsWith("--")) {
                        continue;  // Skip empty lines or comments
                    }
                    exeStatement.append(line);
                    if (line.endsWith(";")) {
                        statement.addBatch(exeStatement.toString());
                        statementsExecuted++;
                        exeStatement.setLength(0);

                        if (statementsExecuted == batchSize) {
                            try {
                                statement.executeBatch();
                                conn.commit();
                            } catch (SQLiteException e) {
                                log.error("Error executing batch, rolling back", e);
                                conn.rollback();
                            }
                            statementsExecuted = 0;
                        }
                    }
                }
                if (statementsExecuted > 0) {
                    try {
                        statement.executeBatch();
                        conn.commit();
                    } catch (SQLiteException e) {
                        log.error("Error executing final batch, rolling back", e);
                        conn.rollback();
                    }
                }
            }
        } catch (SQLException e) {
            log.error("Error connecting to database when running script", e);
        } catch (IOException e) {
            log.error("Error reading input from the sql file", e);
        }
    }
}