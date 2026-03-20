package view;

import application.Main;
import controller.LoginController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import model.User;

public class LoginView {

    private final Stage           stage;
    private final LoginController controller
                                = new LoginController();

    public LoginView(Stage stage) {
        this.stage = stage;
    }

    public Parent getView() {

        // outer background
        StackPane root = new StackPane();
        root.setStyle(
            "-fx-background-color:#dfe6f0;");

        // white card
        VBox card = new VBox();
        card.setStyle(
            "-fx-background-color:white;" +
            "-fx-background-radius:8;" +
            "-fx-effect:dropshadow(gaussian," +
            "rgba(0,0,0,.18),24,0,0,6);");
        card.setMaxWidth(420);
        card.setMinWidth(420);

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
            "Login Screen");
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
            makeLabel("Username:");
        TextField userFld =
            makeTextField("Enter username");

        // password
        Label passLbl =
            makeLabel("Password:");
        PasswordField passFld =
            new PasswordField();
        passFld.setPromptText("Enter password");
        passFld.setStyle(fieldStyle());
        passFld.setMaxWidth(Double.MAX_VALUE);

        // role
        Label roleLbl =
            makeLabel("Select Role:");

        ToggleGroup tg = new ToggleGroup();
        RadioButton r1 =
            makeRadio("Admin",      tg, true);
        RadioButton r2 =
            makeRadio("Manager",    tg, false);
        RadioButton r3 =
            makeRadio("Dispatcher", tg, false);
        RadioButton r4 =
            makeRadio("Driver",     tg, false);

        HBox roleRow = new HBox(
            14, r1, r2, r3, r4);
        roleRow.setAlignment(Pos.CENTER_LEFT);

        // error label
        Label errLbl = new Label();
        errLbl.setStyle(
            "-fx-text-fill:#dc3545;" +
            "-fx-font-size:12px;");
        errLbl.setWrapText(true);
        errLbl.setMaxWidth(Double.MAX_VALUE);

        // ── login button ──────────────────────
        Button loginBtn = new Button("Login");
        loginBtn.setStyle(
            "-fx-background-color:#2255A4;" +
            "-fx-text-fill:white;" +
            "-fx-font-size:13px;" +
            "-fx-font-weight:bold;" +
            "-fx-background-radius:5;" +
            "-fx-padding:9 30;" +
            "-fx-cursor:hand;");
        loginBtn.setMinWidth(110);

        // ── exit button ───────────────────────
        Button exitBtn = new Button("Exit");
        exitBtn.setStyle(
            "-fx-background-color:#dc3545;" +
            "-fx-text-fill:white;" +
            "-fx-font-size:13px;" +
            "-fx-font-weight:bold;" +
            "-fx-background-radius:5;" +
            "-fx-padding:9 30;" +
            "-fx-cursor:hand;");
        exitBtn.setMinWidth(110);

        HBox btnRow = new HBox(
            15, loginBtn, exitBtn);
        btnRow.setAlignment(Pos.CENTER);
        btnRow.setPadding(
            new Insets(8, 0, 0, 0));

        // ── divider line ──────────────────────
        Separator divider = new Separator();
        divider.setStyle(
            "-fx-padding:5 0;");

        // ── register section ──────────────────
        Label registerLbl = new Label(
            "Don't have an account?");
        registerLbl.setStyle(
            "-fx-font-size:12px;" +
            "-fx-text-fill:#888;");

        Button registerBtn =
            new Button("Create Account");
        registerBtn.setStyle(
            "-fx-background-color:transparent;" +
            "-fx-text-fill:#2255A4;" +
            "-fx-font-size:12px;" +
            "-fx-font-weight:bold;" +
            "-fx-cursor:hand;" +
            "-fx-border-color:transparent;" +
            "-fx-padding:0 4;");

        HBox regRow = new HBox(
            6, registerLbl, registerBtn);
        regRow.setAlignment(Pos.CENTER);
        regRow.setPadding(
            new Insets(4, 0, 6, 0));

        // ── add all to form ───────────────────
        form.getChildren().addAll(
            userLbl,    userFld,
            passLbl,    passFld,
            roleLbl,    roleRow,
            errLbl,
            btnRow,
            divider,
            regRow);

        // ── login action ──────────────────────
        loginBtn.setOnAction(e -> {
            String uname =
                userFld.getText().trim();
            String pwd =
                passFld.getText().trim();

            RadioButton sel =
                (RadioButton)
                tg.getSelectedToggle();
            String role =
                sel != null
                ? sel.getText() : "";

            // validate
            if (uname.isEmpty()) {
                errLbl.setText(
                    "Please enter username.");
                userFld.requestFocus();
                return;
            }
            if (pwd.isEmpty()) {
                errLbl.setText(
                    "Please enter password.");
                passFld.requestFocus();
                return;
            }
            if (role.isEmpty()) {
                errLbl.setText(
                    "Please select a role.");
                return;
            }

            // clear old error
            errLbl.setText("");

            // authenticate from DB
            User user =
                controller.authenticate(
                    uname, pwd, role);

            if (user != null) {
                if ("Driver".equalsIgnoreCase(
                        user.getRole())) {
                    DriverPanelView dpv =
                        new DriverPanelView(
                            stage, user);
                    Main.navigateTo(
                        dpv.getView(), 800, 650);
                } else {
                    DashboardView dv =
                        new DashboardView(
                            stage, user);
                    Main.navigateTo(
                        dv.getView(), 1060, 665);
                }
            } else {
                errLbl.setText(
                    "Invalid username, " +
                    "password or role.");
                passFld.clear();
            }
        });

        // ── exit action ───────────────────────
        exitBtn.setOnAction(e ->
            stage.close());

        // ── register action ───────────────────
        registerBtn.setOnAction(e -> {
            RegisterView rv =
                new RegisterView(stage);
            Main.navigateTo(
                rv.getView(), 920, 700);
        });

        // Enter key shortcuts
        passFld.setOnAction(e ->
            loginBtn.fire());
        userFld.setOnAction(e ->
            passFld.requestFocus());

        // ── assemble card ─────────────────────
        card.getChildren().addAll(
            header, form);
        root.getChildren().add(card);
        return root;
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

    private TextField makeTextField(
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