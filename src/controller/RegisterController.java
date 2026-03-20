package controller;

import model.UserDAO;

public class RegisterController {

    private final UserDAO userDAO =
        new UserDAO();

    // register new user
    public boolean register(
            String username,
            String password,
            String confirmPassword,
            String role,
            String email,
            String phone) {

        // validation
        if (username == null
                || username.trim().isEmpty()) {
            System.out.println(
                "Username is empty.");
            return false;
        }
        if (password == null
                || password.trim().isEmpty()) {
            System.out.println(
                "Password is empty.");
            return false;
        }
        if (!password.equals(confirmPassword)) {
            System.out.println(
                "Passwords do not match.");
            return false;
        }
        if (password.length() < 6) {
            System.out.println(
                "Password too short.");
            return false;
        }
        if (role == null
                || role.trim().isEmpty()) {
            System.out.println(
                "Role not selected.");
            return false;
        }

        return userDAO.register(
            username.trim(),
            password.trim(),
            role.trim(),
            email  == null ? "" : email.trim(),
            phone  == null ? "" : phone.trim());
    }

    // check if username already taken
    public boolean usernameExists(
            String username) {
        return userDAO.usernameExists(username);
    }
}