package seng202.team4.repository;

import java.security.PublicKey;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseManager {
    private static final DatabaseManager instance = new DatabaseManager();
    private DatabaseManager(){}

    public static DatabaseManager getInstance(){
        return instance;
    }

    public Connection connect(String url){
        Connection conn = null;
        try {
            conn = DriverManager.getConnection(url);
            System.out.println("Connection Successful");
            return conn;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    public void closeConnection(Connection conn) {
        try {
            conn.close();
            System.out.println("Connection Closed Successfully");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

}
