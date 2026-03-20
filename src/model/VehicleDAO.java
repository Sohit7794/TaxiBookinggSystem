package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class VehicleDAO {

    // Get all vehicles
    public List<Vehicle> getAllVehicles() {
        List<Vehicle> list = new ArrayList<>();
        String sql = "SELECT * FROM vehicles ORDER BY id";
        try {
            Connection conn = DatabaseConnection.getConnection();
            Statement  stmt = conn.createStatement();
            ResultSet  rs   = stmt.executeQuery(sql);
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            System.out.println("Loaded " + list.size() + " vehicles");
        } catch (Exception e) {
            System.err.println("getAllVehicles: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    // Add vehicle
    public void addVehicle(String plate,
                           String model,
                           String driver,
                           String status) {
        String sql =
            "INSERT INTO vehicles " +
            "(plate_number, model, assigned_driver, status) " +
            "VALUES (?, ?, ?, ?)";
        try {
            Connection        conn = DatabaseConnection.getConnection();
            PreparedStatement ps   = conn.prepareStatement(sql);
            ps.setString(1, plate);
            ps.setString(2, model);
            ps.setString(3, driver);
            ps.setString(4, status);
            ps.executeUpdate();
            System.out.println("Vehicle added: " + plate);
        } catch (Exception e) {
            System.err.println("addVehicle: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Delete vehicle by id
    public void deleteVehicle(int id) {
        String sql = "DELETE FROM vehicles WHERE id = ?";
        try {
            Connection        conn = DatabaseConnection.getConnection();
            PreparedStatement ps   = conn.prepareStatement(sql);
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (Exception e) {
            System.err.println("deleteVehicle: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Update vehicle status
    public void updateStatus(int id, String status) {
        String sql = "UPDATE vehicles SET status = ? WHERE id = ?";
        try {
            Connection        conn = DatabaseConnection.getConnection();
            PreparedStatement ps   = conn.prepareStatement(sql);
            ps.setString(1, status);
            ps.setInt(2,    id);
            ps.executeUpdate();
        } catch (Exception e) {
            System.err.println("updateVehicleStatus: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Total vehicle count
    public int getTotalVehicles() {
        String sql = "SELECT COUNT(*) FROM vehicles";
        try {
            Connection conn = DatabaseConnection.getConnection();
            Statement  stmt = conn.createStatement();
            ResultSet  rs   = stmt.executeQuery(sql);
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) {
            System.err.println("getTotalVehicles: " + e.getMessage());
        }
        return 0;
    }

    // Map a ResultSet row to a Vehicle object
    private Vehicle mapRow(ResultSet rs) throws SQLException {
        return new Vehicle(
            rs.getInt("id"),
            rs.getString("plate_number"),
            rs.getString("model"),
            rs.getString("assigned_driver"),
            rs.getString("status")
        );
    }
}