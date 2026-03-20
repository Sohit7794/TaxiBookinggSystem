package controller;

import model.User;
import model.UserDAO;

public class LoginController {

    private final UserDAO userDAO =
        new UserDAO();

    public User authenticate(
            String username,
            String password,
            String role) {

        System.out.println(
            "=== Login Attempt ===");
        System.out.println(
            "Username: " + username);
        System.out.println(
            "Password: " + password);
        System.out.println(
            "Role: "     + role);
        System.out.println(
            "====================");

        return userDAO.authenticate(
            username, password, role);
    }
}