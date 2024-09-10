package seng202.team4.repository;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import seng202.team4.models.Wine;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LocationDAO implements DAOInterface<Wine>{
    private static final Logger log = LogManager.getLogger(WineDAO.class);
    DatabaseManager manager = DatabaseManager.getInstance(false);

    @Override
    public List<Wine> getBatch(List<String> parameters) {

        return null;
    }

    public ArrayList<String> getCountries() {
        String sql = "SELECT DISTINCT Country FROM Location";

        try (Connection conn = manager.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)){
            ResultSet rs = pstmt.executeQuery();

            ResultSetMetaData rsmd = rs.getMetaData();
            int columns = rsmd.getColumnCount();

            ArrayList<String> countries = new ArrayList<>(columns);
            while (rs.next()) {
                int i = 1;
                while (i <= columns) {
                    countries.add(rs.getString(i++));
                }
            }
            return countries;
        }
        catch (SQLException e) {
            log.error("Error occurred while retrieving countries " + e);
        }
        return null;
    }
    @Override
    public Wine getOne(int id) {
        return null;
    }

    @Override
    public boolean add(Wine entry) throws SQLException {
        return false;
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM WineTable WHERE id=?";
        try (Connection conn = manager.connect()) {
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            return rs.rowDeleted();
        } catch (SQLException e) {
            log.error("Error occurred while deleting wine record with ID " + id, e); // TODO display message to user
        }
        return true;
    }

    @Override
    public boolean update(int id, Wine entry) {
        return false;
    }
}
