package seng202.team4.repository;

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
    private DatabaseManager(boolean testing){
        if (testing){
            url = "jdbc:sqlite:./src/test/resources/testDB.db";
        } else {
            url = "jdbc:sqlite:./src/main/resources/wine.db";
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
            // log the error as connection failed
        }
        return conn;
    }
    public void populateDB(){
        try {
            InputStream inputStream = getClass().getResourceAsStream("/sql/populate.sql");
            executeSQL(inputStream);
        } catch (NullPointerException e){
            // log the error
        }
    }
    public void resetDB(){
        try {
            InputStream inputStream = getClass().getResourceAsStream("/sql/initialiseDB.sql");
            executeSQL(inputStream);
        } catch (NullPointerException e){
            // log the error
        }
    }
    public void executeSQL(InputStream script){
        StringBuilder exeStatement = new StringBuilder("");
        String line;
        try (Connection conn =  connect();
             BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(script))){
            while ((line = bufferedReader.readLine()) != null){
                if (line.isEmpty() || line.startsWith("--")){
                    if (line.contentEquals("--SPLIT")) {
                        try {
                            Statement statement = conn.createStatement();
                            statement.execute(exeStatement.toString());
                        } catch (SQLException e) {
                            // log this exception as an error executing the sql statement
                        } finally {
                            exeStatement.setLength(0);
                        }
                    }
                } else {
                    exeStatement.append(line);
                }
            }
        } catch (SQLException e){
            // Log this as an error connecting to the database
        } catch (IOException e){
            // log this an error reading input from the sql file
        }
    }
}
