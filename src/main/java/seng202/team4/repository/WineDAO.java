package seng202.team4.repository;

import seng202.team4.models.Wine;

import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class WineDAO implements DAOInterface{
    DatabaseManager manager = DatabaseManager.getInstance();
    @Override
    public List getBatch(List parameters) {
        return null;
    }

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

    @Override
    public int add(Object entry) {
        return 0;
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
    public void update(int id) {

    }
}
