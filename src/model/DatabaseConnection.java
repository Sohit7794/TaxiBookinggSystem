package model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL =
        "jdbc:mysql://localhost:3306/taxi_booking_db"
      + "?useSSL=false&serverTimezone=UTC";

    private static final String USER     = "root";
    private static final String PASSWORD = "SohitLama988@";

    private static Connection connection = null;

    public static Connection getConnection() {
        try {
            if (connection == null
                    || connection.isClosed()) {
                Class.forName(
                    "com.mysql.cj.jdbc.Driver");
                connection =
                    DriverManager.getConnection(
                        URL, USER, PASSWORD);
                System.out.println(
                    "DB connected successfully.");
            }
        } catch (ClassNotFoundException e) {
            System.err.println(
                "Driver not found: "
                + e.getMessage());
        } catch (SQLException e) {
            System.err.println(
                "Connection failed: "
                + e.getMessage());
        }
        return connection;
    }

    public static void close() {
        try {
            if (connection != null
                    && !connection.isClosed()) {
                connection.close();
                System.out.println(
                    "DB connection closed.");
            }
        } catch (SQLException e) {
            System.err.println(
                "Close error: "
                + e.getMessage());
        }
    }
}