package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DriverDAO {

    // Get all drivers
    public List<Driver> getAllDrivers() {
        List<Driver> list = new ArrayList<>();
        String sql = "SELECT * FROM drivers ORDER BY id";
        try {
            Connection conn = DatabaseConnection.getConnection();
            Statement  stmt = conn.createStatement();
            ResultSet  rs   = stmt.executeQuery(sql);
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            System.out.println("Loaded " + list.size() + " drivers");
        } catch (Exception e) {
            System.err.println("getAllDrivers: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    // Add driver
    public void addDriver(String name,
                          String vehicleNumber,
                          double earnings,
                          int    rides,
                          double rating) {
        String sql =
            "INSERT INTO drivers " +
            "(name, vehicle_number, earnings, rides_completed, rating, status) " +
            "VALUES (?, ?, ?, ?, ?, 'Online')";
        try {
            Connection        conn = DatabaseConnection.getConnection();
            PreparedStatement ps   = conn.prepareStatement(sql);
            ps.setString(1, name);
            ps.setString(2, vehicleNumber);
            ps.setDouble(3, earnings);
            ps.setInt(4,    rides);
            ps.setDouble(5, rating);
            ps.executeUpdate();
            System.out.println("Driver added: " + name);
        } catch (Exception e) {
            System.err.println("addDriver: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Delete driver by name
    public void deleteDriver(String name) {
        String sql = "DELETE FROM drivers WHERE name = ?";
        try {
            Connection        conn = DatabaseConnection.getConnection();
            PreparedStatement ps   = conn.prepareStatement(sql);
            ps.setString(1, name);
            ps.executeUpdate();
        } catch (Exception e) {
            System.err.println("deleteDriver: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Update driver online/offline status
    public void updateStatus(String name, String status) {
        String sql = "UPDATE drivers SET status = ? WHERE name = ?";
        try {
            Connection        conn = DatabaseConnection.getConnection();
            PreparedStatement ps   = conn.prepareStatement(sql);
            ps.setString(1, status);
            ps.setString(2, name);
            ps.executeUpdate();
        } catch (Exception e) {
            System.err.println("updateStatus: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Increment rides_completed and earnings when a ride is completed
    public void updateStats(String name, double fare) {
        String sql =
            "UPDATE drivers " +
            "SET rides_completed = rides_completed + 1, " +
            "    earnings        = earnings + ? " +
            "WHERE name = ?";
        try {
            Connection        conn = DatabaseConnection.getConnection();
            PreparedStatement ps   = conn.prepareStatement(sql);
            ps.setDouble(1, fare);
            ps.setString(2, name);
            ps.executeUpdate();
        } catch (Exception e) {
            System.err.println("updateStats: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Total driver count
    public int getTotalDrivers() {
        String sql = "SELECT COUNT(*) FROM drivers";
        try {
            Connection conn = DatabaseConnection.getConnection();
            Statement  stmt = conn.createStatement();
            ResultSet  rs   = stmt.executeQuery(sql);
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) {
            System.err.println("getTotalDrivers: " + e.getMessage());
        }
        return 0;
    }

    // Find driver by name
    public Driver getDriverByName(String name) {
        String sql = "SELECT * FROM drivers WHERE name = ?";
        try {
            Connection        conn = DatabaseConnection.getConnection();
            PreparedStatement ps   = conn.prepareStatement(sql);
            ps.setString(1, name);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (Exception e) {
            System.err.println("getDriverByName: " + e.getMessage());
        }
        return null;
    }

    // Map a ResultSet row to a Driver object
    private Driver mapRow(ResultSet rs) throws SQLException {
        // status column may not exist in older DB schemas — default safely
        String status = "Online";
        try {
            status = rs.getString("status");
            if (status == null) status = "Online";
        } catch (SQLException ignored) {}

        return new Driver(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getString("vehicle_number"),
            rs.getDouble("earnings"),
            rs.getInt("rides_completed"),
            rs.getDouble("rating"),
            status
        );
    }
}