package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    // ── authenticate ──────────────────────────
    public User authenticate(
            String username,
            String password,
            String role) {

        String sql =
            "SELECT * FROM users " +
            "WHERE username = ? " +
            "AND password = ? " +
            "AND role = ?";

        try {
            Connection conn =
                DatabaseConnection.getConnection();
            if (conn == null) {
                System.err.println(
                    "DB connection is null!");
                return null;
            }
            PreparedStatement ps =
                conn.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, role);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                System.out.println(
                    "Login success: "
                    + rs.getString("username"));
                System.out.println(
                    "Login success! Role: "
                    + rs.getString("role"));
                return new User(
                    rs.getString("username"),
                    rs.getString("password"),
                    rs.getString("role")
                );
            } else {
                System.out.println(
                    "X Wrong credentials for: "
                    + username);
            }
        } catch (SQLException e) {
            System.err.println(
                "UserDAO.authenticate: "
                + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    // ── register new user ─────────────────────
    public boolean register(
            String username,
            String password,
            String role,
            String email,
            String phone) {

        // check username already exists
        if (usernameExists(username)) {
            System.out.println(
                "Username already exists: "
                + username);
            return false;
        }

        String sql =
            "INSERT INTO users " +
            "(username, password, role, " +
            "email, phone, status) " +
            "VALUES (?, ?, ?, ?, ?, 'Active')";

        try {
            Connection conn =
                DatabaseConnection.getConnection();
            PreparedStatement ps =
                conn.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, role);
            ps.setString(4, email);
            ps.setString(5, phone);
            ps.executeUpdate();
            System.out.println(
                "User registered: " + username);
            return true;
        } catch (Exception e) {
            System.err.println(
                "UserDAO.register: "
                + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // ── check username exists ─────────────────
    public boolean usernameExists(
            String username) {
        String sql =
            "SELECT COUNT(*) FROM users " +
            "WHERE username = ?";
        try {
            Connection conn =
                DatabaseConnection.getConnection();
            PreparedStatement ps =
                conn.prepareStatement(sql);
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (Exception e) {
            System.err.println(
                "usernameExists: "
                + e.getMessage());
        }
        return false;
    }

    // ── get all users ─────────────────────────
    public List<User> getAllUsers() {
        List<User> list = new ArrayList<>();
        String sql =
            "SELECT * FROM users ORDER BY id";
        try {
            Connection conn =
                DatabaseConnection.getConnection();
            Statement stmt =
                conn.createStatement();
            ResultSet rs =
                stmt.executeQuery(sql);
            while (rs.next()) {
                list.add(new User(
                    rs.getString("username"),
                    rs.getString("password"),
                    rs.getString("role")
                ));
            }
        } catch (Exception e) {
            System.err.println(
                "getAllUsers: "
                + e.getMessage());
        }
        return list;
    }

    // ── delete user ───────────────────────────
    public void deleteUser(String username) {
        String sql =
            "DELETE FROM users " +
            "WHERE username = ?";
        try {
            Connection conn =
                DatabaseConnection.getConnection();
            PreparedStatement ps =
                conn.prepareStatement(sql);
            ps.setString(1, username);
            ps.executeUpdate();
            System.out.println(
                "User deleted: " + username);
        } catch (Exception e) {
            System.err.println(
                "deleteUser: "
                + e.getMessage());
        }
    }
}