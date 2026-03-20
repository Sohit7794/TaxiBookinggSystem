package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class BookingDAO {

    // get all bookings
    public List<Booking> getAllBookings() {
        List<Booking> list = new ArrayList<>();
        String sql =
            "SELECT * FROM bookings ORDER BY id";
        try {
            Connection conn =
                DatabaseConnection.getConnection();
            Statement stmt =
                conn.createStatement();
            ResultSet rs =
                stmt.executeQuery(sql);
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            System.out.println(
                "Loaded " + list.size()
                + " bookings");
        } catch (Exception e) {
            System.err.println(
                "getAllBookings: "
                + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    // add booking
    public void addBooking(Booking b) {
        String sql =
            "INSERT INTO bookings " +
            "(customer_name, pickup_location, " +
            "destination, fare, driver, status) " +
            "VALUES (?, ?, ?, ?, ?, ?)";
        try {
            Connection conn =
                DatabaseConnection.getConnection();
            PreparedStatement ps =
                conn.prepareStatement(sql);
            ps.setString(1, b.getCustomerName());
            ps.setString(2, b.getPickupLocation());
            ps.setString(3, b.getDestination());
            ps.setDouble(4, b.getFare());
            ps.setString(5, b.getDriver());
            ps.setString(6, b.getStatus());
            ps.executeUpdate();
            System.out.println(
                "Booking added: "
                + b.getCustomerName());
        } catch (Exception e) {
            System.err.println(
                "addBooking: "
                + e.getMessage());
            e.printStackTrace();
        }
    }

    // assign driver
    public void assignDriver(
            int id, String driver) {
        String sql =
            "UPDATE bookings " +
            "SET driver = ?, " +
            "status = 'Assigned' " +
            "WHERE id = ?";
        try {
            Connection conn =
                DatabaseConnection.getConnection();
            PreparedStatement ps =
                conn.prepareStatement(sql);
            ps.setString(1, driver);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (Exception e) {
            System.err.println(
                "assignDriver: "
                + e.getMessage());
            e.printStackTrace();
        }
    }

    // update status
    public void updateStatus(
            int id, String status) {
        String sql =
            "UPDATE bookings " +
            "SET status = ? " +
            "WHERE id = ?";
        try {
            Connection conn =
                DatabaseConnection.getConnection();
            PreparedStatement ps =
                conn.prepareStatement(sql);
            ps.setString(1, status);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (Exception e) {
            System.err.println(
                "updateStatus: "
                + e.getMessage());
            e.printStackTrace();
        }
    }

    // cancel booking
    public void cancelBooking(int id) {
        String sql =
            "DELETE FROM bookings WHERE id = ?";
        try {
            Connection conn =
                DatabaseConnection.getConnection();
            PreparedStatement ps =
                conn.prepareStatement(sql);
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (Exception e) {
            System.err.println(
                "cancelBooking: "
                + e.getMessage());
            e.printStackTrace();
        }
    }

    // search
    public List<Booking> search(String keyword) {
        List<Booking> list = new ArrayList<>();
        String sql =
            "SELECT * FROM bookings WHERE " +
            "customer_name    LIKE ? OR " +
            "pickup_location  LIKE ? OR " +
            "destination      LIKE ? OR " +
            "CAST(id AS CHAR) LIKE ?";
        try {
            Connection conn =
                DatabaseConnection.getConnection();
            PreparedStatement ps =
                conn.prepareStatement(sql);
            String kw = "%" + keyword + "%";
            ps.setString(1, kw);
            ps.setString(2, kw);
            ps.setString(3, kw);
            ps.setString(4, kw);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (Exception e) {
            System.err.println(
                "search: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    // counts
    public int getTotalBookings() {
        return runCount(
            "SELECT COUNT(*) FROM bookings");
    }

    public int getPendingBookings() {
        return runCount(
            "SELECT COUNT(*) FROM bookings " +
            "WHERE status = 'Pending'");
    }

    public double getTotalRevenue() {
        String sql =
            "SELECT COALESCE(SUM(fare), 0) " +
            "FROM bookings";
        try {
            Connection conn =
                DatabaseConnection.getConnection();
            Statement stmt =
                conn.createStatement();
            ResultSet rs =
                stmt.executeQuery(sql);
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (Exception e) {
            System.err.println(
                "getTotalRevenue: "
                + e.getMessage());
        }
        return 0;
    }

    // private helpers
    private Booking mapRow(ResultSet rs)
            throws SQLException {
        return new Booking(
            rs.getInt("id"),
            rs.getString("customer_name"),
            rs.getString("pickup_location"),
            rs.getString("destination"),
            rs.getDouble("fare"),
            rs.getString("driver"),
            rs.getString("status")
        );
    }

    private int runCount(String sql) {
        try {
            Connection conn =
                DatabaseConnection.getConnection();
            Statement stmt =
                conn.createStatement();
            ResultSet rs =
                stmt.executeQuery(sql);
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (Exception e) {
            System.err.println(
                "runCount: " + e.getMessage());
        }
        return 0;
    }
}