package view;

import application.Main;
import controller.RegisterController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class RegisterView {

    private final Stage              stage;
    private final RegisterController controller
                                   = new RegisterController();

    public RegisterView(Stage stage) {
        this.stage = stage;
    }

    public Parent getView() {

        // outer background
        StackPane root = new StackPane();
        root.setStyle(
            "-fx-background-color:#dfe6f0;");

        // scroll pane for small screens
        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.setStyle(
            "-fx-background-color:#dfe6f0;" +
            "-fx-background:#dfe6f0;");

        // white card
        VBox card = new VBox();
        card.setStyle(
            "-fx-background-color:white;" +
            "-fx-background-radius:8;" +
            "-fx-effect:dropshadow(gaussian," +
            "rgba(0,0,0,.18),24,0,0,6);");
        card.setMaxWidth(480);
        card.setMinWidth(480);

        // ── blue header ───────────────────────
        VBox header = new VBox(4);
        header.setAlignment(Pos.CENTER);
        header.setStyle(
            "-fx-background-color:#2255A4;" +
            "-fx-background-radius:8 8 0 0;" +
            "-fx-padding:20 30;");

        Label titleLbl = new Label(
            "Taxi Booking Management System");
        titleLbl.setStyle(
            "-fx-text-fill:white;" +
            "-fx-font-size:15px;" +
            "-fx-font-weight:bold;");

        Label subLbl = new Label(
            "Create New Account");
        subLbl.setStyle(
            "-fx-text-fill:" +
            "rgba(255,255,255,.88);" +
            "-fx-font-size:12px;");

        header.getChildren().addAll(
            titleLbl, subLbl);

        // ── form body ─────────────────────────
        VBox form = new VBox(10);
        form.setPadding(
            new Insets(28, 35, 24, 35));

        // username
        Label userLbl =
            makeLabel("Username: *");
        TextField userFld =
            makeField("Enter username");

        // full name
        Label nameLbl =
            makeLabel("Full Name:");
        TextField nameFld =
            makeField("Enter full name");

        // email
        Label emailLbl =
            makeLabel("Email Address:");
        TextField emailFld =
            makeField("Enter email address");

        // phone
        Label phoneLbl =
            makeLabel("Phone Number:");
        TextField phoneFld =
            makeField("Enter phone number");

        // password
        Label passLbl =
            makeLabel("Password: *");
        PasswordField passFld =
            new PasswordField();
        passFld.setPromptText(
            "Min 6 characters");
        passFld.setStyle(fieldStyle());
        passFld.setMaxWidth(Double.MAX_VALUE);

        // confirm password
        Label confirmLbl =
            makeLabel("Confirm Password: *");
        PasswordField confirmFld =
            new PasswordField();
        confirmFld.setPromptText(
            "Re-enter password");
        confirmFld.setStyle(fieldStyle());
        confirmFld.setMaxWidth(Double.MAX_VALUE);

        // role
        Label roleLbl =
            makeLabel("Select Role: *");

        ToggleGroup tg = new ToggleGroup();
        RadioButton r1 =
            makeRadio("Admin",      tg, false);
        RadioButton r2 =
            makeRadio("Manager",    tg, false);
        RadioButton r3 =
            makeRadio("Dispatcher", tg, true);
        RadioButton r4 =
            makeRadio("Driver",     tg, false);

        HBox roleRow = new HBox(
            14, r1, r2, r3, r4);
        roleRow.setAlignment(Pos.CENTER_LEFT);

        // password strength indicator
        Label strengthLbl = new Label();
        strengthLbl.setStyle(
            "-fx-font-size:11px;");

        passFld.textProperty().addListener(
            (obs, oldVal, newVal) -> {
                updateStrength(
                    strengthLbl, newVal);
            });

        // password match indicator
        Label matchLbl = new Label();
        matchLbl.setStyle(
            "-fx-font-size:11px;");

        confirmFld.textProperty().addListener(
            (obs, oldVal, newVal) -> {
                String pwd =
                    passFld.getText();
                if (newVal.isEmpty()) {
                    matchLbl.setText("");
                } else if (
                        newVal.equals(pwd)) {
                    matchLbl.setText(
                        "Passwords match");
                    matchLbl.setStyle(
                        "-fx-font-size:11px;" +
                        "-fx-text-fill:#28a745;");
                } else {
                    matchLbl.setText(
                        "Passwords do not match");
                    matchLbl.setStyle(
                        "-fx-font-size:11px;" +
                        "-fx-text-fill:#dc3545;");
                }
            });

        // error label
        Label errLbl = new Label();
        errLbl.setStyle(
            "-fx-text-fill:#dc3545;" +
            "-fx-font-size:12px;");
        errLbl.setWrapText(true);
        errLbl.setMaxWidth(Double.MAX_VALUE);

        // success label
        Label successLbl = new Label();
        successLbl.setStyle(
            "-fx-text-fill:#28a745;" +
            "-fx-font-size:12px;" +
            "-fx-font-weight:bold;");
        successLbl.setWrapText(true);
        successLbl.setMaxWidth(Double.MAX_VALUE);

        // ── register button ───────────────────
        Button registerBtn =
            new Button("Register");
        registerBtn.setStyle(
            "-fx-background-color:#28a745;" +
            "-fx-text-fill:white;" +
            "-fx-font-size:13px;" +
            "-fx-font-weight:bold;" +
            "-fx-background-radius:5;" +
            "-fx-padding:9 30;" +
            "-fx-cursor:hand;");
        registerBtn.setMaxWidth(
            Double.MAX_VALUE);

        // ── back to login button ──────────────
        Button backBtn =
            new Button("Back to Login");
        backBtn.setStyle(
            "-fx-background-color:#2255A4;" +
            "-fx-text-fill:white;" +
            "-fx-font-size:13px;" +
            "-fx-font-weight:bold;" +
            "-fx-background-radius:5;" +
            "-fx-padding:9 30;" +
            "-fx-cursor:hand;");
        backBtn.setMaxWidth(
            Double.MAX_VALUE);

        // required note
        Label reqNote = new Label(
            "* Required fields");
        reqNote.setStyle(
            "-fx-font-size:11px;" +
            "-fx-text-fill:#888;");

        form.getChildren().addAll(
            userLbl,    userFld,
            nameLbl,    nameFld,
            emailLbl,   emailFld,
            phoneLbl,   phoneFld,
            passLbl,    passFld,
            strengthLbl,
            confirmLbl, confirmFld,
            matchLbl,
            roleLbl,    roleRow,
            reqNote,
            errLbl,
            successLbl,
            registerBtn,
            backBtn);

        // ── register action ───────────────────
        registerBtn.setOnAction(e -> {
            errLbl.setText("");
            successLbl.setText("");

            String uname =
                userFld.getText().trim();
            String name  =
                nameFld.getText().trim();
            String email =
                emailFld.getText().trim();
            String phone =
                phoneFld.getText().trim();
            String pwd =
                passFld.getText();
            String confirm =
                confirmFld.getText();

            RadioButton sel =
                (RadioButton)
                tg.getSelectedToggle();
            String role =
                sel != null
                ? sel.getText() : "";

            // ── validate ──────────────────────
            if (uname.isEmpty()) {
                errLbl.setText(
                    "Username is required.");
                userFld.requestFocus();
                return;
            }
            if (uname.length() < 3) {
                errLbl.setText(
                    "Username must be at " +
                    "least 3 characters.");
                userFld.requestFocus();
                return;
            }
            if (pwd.isEmpty()) {
                errLbl.setText(
                    "Password is required.");
                passFld.requestFocus();
                return;
            }
            if (pwd.length() < 6) {
                errLbl.setText(
                    "Password must be at " +
                    "least 6 characters.");
                passFld.requestFocus();
                return;
            }
            if (!pwd.equals(confirm)) {
                errLbl.setText(
                    "Passwords do not match.");
                confirmFld.requestFocus();
                return;
            }
            if (role.isEmpty()) {
                errLbl.setText(
                    "Please select a role.");
                return;
            }
            if (!email.isEmpty()
                    && !email.contains("@")) {
                errLbl.setText(
                    "Please enter a valid " +
                    "email address.");
                emailFld.requestFocus();
                return;
            }

            // check username taken
            if (controller.usernameExists(
                    uname)) {
                errLbl.setText(
                    "Username already taken. " +
                    "Choose another.");
                userFld.requestFocus();
                return;
            }

            // ── register ──────────────────────
            boolean success =
                controller.register(
                    uname, pwd, confirm,
                    role, email, phone);

            if (success) {
                successLbl.setText(
                    "Account created successfully! " +
                    "You can now login.");

                // clear form
                userFld.clear();
                nameFld.clear();
                emailFld.clear();
                phoneFld.clear();
                passFld.clear();
                confirmFld.clear();
                strengthLbl.setText("");
                matchLbl.setText("");
                errLbl.setText("");

            } else {
                errLbl.setText(
                    "Registration failed. " +
                    "Please try again.");
            }
        });

        // ── back to login ─────────────────────
        backBtn.setOnAction(e -> {
            LoginView lv =
                new LoginView(stage);
            Main.navigateTo(
                lv.getView(), 920, 630);
        });

        card.getChildren().addAll(
            header, form);

        // center card in scroll pane
        StackPane wrapper = new StackPane(card);
        wrapper.setPadding(
            new Insets(30));
        wrapper.setStyle(
            "-fx-background-color:#dfe6f0;");

        scroll.setContent(wrapper);
        root.getChildren().add(scroll);
        return root;
    }

    // ── password strength checker ─────────────
    private void updateStrength(
            Label lbl, String pwd) {
        if (pwd.isEmpty()) {
            lbl.setText("");
            return;
        }
        int score = 0;
        if (pwd.length() >= 6)  score++;
        if (pwd.length() >= 10) score++;
        if (pwd.matches(
                ".*[A-Z].*"))   score++;
        if (pwd.matches(
                ".*[0-9].*"))   score++;
        if (pwd.matches(
                ".*[!@#$%].*")) score++;

        if (score <= 1) {
            lbl.setText("Strength: Weak");
            lbl.setStyle(
                "-fx-font-size:11px;" +
                "-fx-text-fill:#dc3545;");
        } else if (score <= 3) {
            lbl.setText("Strength: Medium");
            lbl.setStyle(
                "-fx-font-size:11px;" +
                "-fx-text-fill:#e67e22;");
        } else {
            lbl.setText("Strength: Strong");
            lbl.setStyle(
                "-fx-font-size:11px;" +
                "-fx-text-fill:#28a745;");
        }
    }

    // ── helpers ───────────────────────────────
    private Label makeLabel(String text) {
        Label l = new Label(text);
        l.setStyle(
            "-fx-font-size:13px;" +
            "-fx-font-weight:bold;" +
            "-fx-text-fill:#495057;");
        return l;
    }

    private TextField makeField(
            String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle(fieldStyle());
        tf.setMaxWidth(Double.MAX_VALUE);
        return tf;
    }

    private RadioButton makeRadio(
            String text,
            ToggleGroup g,
            boolean selected) {
        RadioButton rb = new RadioButton(text);
        rb.setToggleGroup(g);
        rb.setSelected(selected);
        rb.setStyle(
            "-fx-font-size:12px;" +
            "-fx-text-fill:#495057;");
        return rb;
    }

    private String fieldStyle() {
        return
            "-fx-background-color:white;" +
            "-fx-border-color:#ced4da;" +
            "-fx-border-radius:4;" +
            "-fx-background-radius:4;" +
            "-fx-padding:8 12;" +
            "-fx-font-size:13px;" +
            "-fx-pref-height:36px;";
    }
}