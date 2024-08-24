package seng202.team4.repository;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.ConnectException;
import java.security.PublicKey;
import java.sql.*;


public class DatabaseManager {
    private String url;
    private static DatabaseManager instance;
    private static final Logger log = LogManager.getLogger(DatabaseManager.class);

    private DatabaseManager(boolean testing){
        if (testing){
            url = "jdbc:sqlite:./src/test/resources/DBwNoData.db";
        } else {
            url = "jdbc:sqlite:./src/main/resources/DBwTestData.db";
            // check if the file already exists
            // if it doesn't create db file
            // call resetDB
            // call the method to read the data from te csv
        }

    }

    public static DatabaseManager getInstance(boolean testing){
        if (instance == null) {
            instance = new DatabaseManager(testing);
        }
        return instance;
    }

    public Connection connect(){
        Connection conn = null;
        try {
            conn = DriverManager.getConnection(url);
            return conn;
        } catch (SQLException e) {
            log.error("Error connecting to database " + url, e);
        }
        return conn;
    }
    public void resetDB(){
        try {
            InputStream inputStream = getClass().getResourceAsStream("/sql/initialiseDB.sql");
            executeSQL(inputStream);
            log.debug("Database Reset Successful");
        } catch (NullPointerException e){
            log.error("Error resetting database", e);

        }
    }
    public void populateDB(){
        try {
            InputStream inputStream = getClass().getResourceAsStream("/sql/populate.sql");
            executeSQL(inputStream);
            log.debug("Database population successful");
        } catch (NullPointerException e){
            log.error("Error populating test database", e);
        }
    }
    public void executeSQL(InputStream script) {
        StringBuilder exeStatement = new StringBuilder("");
        String line;
        try (Connection conn = connect();
             BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(script))) {
            while ((line = bufferedReader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("--")) {
                    continue;  // Skip empty lines or lines starting with comments
                }

                exeStatement.append(line);
                if (line.endsWith(";")) {
                    try {
                        Statement statement = conn.createStatement();
                        statement.execute(exeStatement.toString());
                    } catch (SQLException e) {
                        log.error("Error executing the SQL statement " + exeStatement, e);
                    } finally {
                        exeStatement.setLength(0);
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
