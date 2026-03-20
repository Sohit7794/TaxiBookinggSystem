package view;

import application.Main;
import controller.BookingController;
import controller.DriverController;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import model.Booking;
import model.Driver;
import model.User;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class DriverPanelView {

    private final Stage             stage;
    private final User              user;
    private final BookingController bookCtrl = new BookingController();
    private final DriverController  drvCtrl  = new DriverController();

    private Label    ridesLbl;
    private Label    earningsLbl;
    private Label    ratingLbl;
    private Label    clockLbl;
    private Label    lastRefreshLbl;
    private VBox     ridesContainer;
    private Timeline autoRefresh;
    private Timeline clockTick;

    public DriverPanelView(Stage stage, User user) {
        this.stage = stage;
        this.user  = user;
    }

    public Parent getView() {
        BorderPane root = new BorderPane();
        root.setTop(titleBar());

        ScrollPane sp = new ScrollPane(buildContent());
        sp.setFitToWidth(true);
        sp.setStyle(
            "-fx-background-color:#f0f2f5;" +
            "-fx-background:#f0f2f5;");
        root.setCenter(sp);

        root.sceneProperty().addListener((obs, o, n) -> {
            if (n == null) stopTimers();
        });

        return root;
    }

    // ── title bar ─────────────────────────────────────────────────────────────
    private HBox titleBar() {
        HBox bar = new HBox();
        bar.setStyle(
            "-fx-background-color:#2255A4;" +
            "-fx-padding:0 20;" +
            "-fx-min-height:44px;" +
            "-fx-max-height:44px;");
        bar.setAlignment(Pos.CENTER_LEFT);

        Label lbl = new Label("Driver Panel");
        lbl.setStyle(
            "-fx-text-fill:white;" +
            "-fx-font-size:15px;" +
            "-fx-font-weight:bold;");

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        clockLbl = new Label();
        clockLbl.setStyle(
            "-fx-text-fill:rgba(255,255,255,.75);" +
            "-fx-font-size:12px;");
        refreshClock();

        clockTick = new Timeline(
            new KeyFrame(Duration.seconds(1), e -> refreshClock()));
        clockTick.setCycleCount(Timeline.INDEFINITE);
        clockTick.play();

        Button logout = new Button("Logout");
        logout.setStyle(
            "-fx-background-color:#dc3545;" +
            "-fx-text-fill:white;" +
            "-fx-font-size:12px;" +
            "-fx-background-radius:5;" +
            "-fx-padding:5 14;" +
            "-fx-cursor:hand;");
        logout.setOnAction(e -> {
            stopTimers();
            Main.navigateTo(new LoginView(stage).getView(), 920, 630);
        });

        bar.getChildren().addAll(lbl, sp, clockLbl, logout);
        return bar;
    }

    private void refreshClock() {
        clockLbl.setText(
            "  " + LocalTime.now().format(
                DateTimeFormatter.ofPattern("HH:mm:ss")) + "  ");
    }

    private void stopTimers() {
        if (autoRefresh != null) autoRefresh.stop();
        if (clockTick   != null) clockTick.stop();
    }

    // ── main content ──────────────────────────────────────────────────────────
    private VBox buildContent() {
        VBox root = new VBox(20);
        root.setStyle("-fx-background-color:#f0f2f5;");
        root.setPadding(new Insets(25));

        Driver driver = drvCtrl.getDriverByName(user.getUsername());

        // Info card
        VBox infoCard = makeCard();
        HBox topRow   = new HBox();
        topRow.setAlignment(Pos.CENTER_LEFT);

        VBox left = new VBox(7);
        Label wlc = new Label("Welcome, " + cap(user.getUsername()) + "!");
        wlc.setStyle(
            "-fx-font-size:20px;" +
            "-fx-font-weight:bold;" +
            "-fx-text-fill:#2c3e50;");

        Label veh = new Label("Current Vehicle: " +
            (driver != null ? driver.getVehicleNumber() : "N/A"));
        veh.setStyle("-fx-font-size:13px;-fx-text-fill:#555;");

        Label ern = new Label("Today's Earnings: Rs. " +
            (driver != null ? (int) driver.getEarnings() : 0));
        ern.setStyle(
            "-fx-font-size:14px;" +
            "-fx-font-weight:bold;" +
            "-fx-text-fill:#28a745;");

        left.getChildren().addAll(wlc, veh, ern);

        Region gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS);

        Label taxi = new Label("TAXI");
        taxi.setStyle(
            "-fx-font-size:36px;" +
            "-fx-font-weight:bold;" +
            "-fx-text-fill:#e67e22;" +
            "-fx-border-color:#e67e22;" +
            "-fx-border-width:3;" +
            "-fx-border-radius:8;" +
            "-fx-background-color:#fff8f0;" +
            "-fx-background-radius:8;" +
            "-fx-padding:10 20;");

        topRow.getChildren().addAll(left, gap, taxi);
        infoCard.getChildren().add(topRow);

        // Rides card
        VBox ridesCard = makeCard();

        HBox ridesTitleRow = new HBox();
        ridesTitleRow.setAlignment(Pos.CENTER_LEFT);

        Label rt = new Label("My Rides");
        rt.setStyle(
            "-fx-font-size:15px;" +
            "-fx-font-weight:bold;" +
            "-fx-text-fill:#2c3e50;");

        Region sp2 = new Region();
        HBox.setHgrow(sp2, Priority.ALWAYS);

        lastRefreshLbl = new Label();
        lastRefreshLbl.setStyle(
            "-fx-font-size:11px;-fx-text-fill:#aaa;");
        stampRefresh();

        ridesTitleRow.getChildren().addAll(rt, sp2, lastRefreshLbl);

        ridesContainer = new VBox(12);
        loadRides();

        ridesCard.getChildren().addAll(
            ridesTitleRow, new Separator(), ridesContainer);

        // Stats row
        ridesLbl    = statNum(driver != null
            ? String.valueOf(driver.getRidesCompleted()) : "0");
        earningsLbl = statNum(driver != null
            ? "Rs." + (int) driver.getEarnings() : "Rs.0");
        ratingLbl   = statNum(driver != null
            ? driver.getRating() + " *" : "—");

        HBox stats = new HBox(15);
        VBox s1 = miniStat(ridesLbl,    "Total Rides",    "#2255A4");
        VBox s2 = miniStat(earningsLbl, "Total Earnings", "#28a745");
        VBox s3 = miniStat(ratingLbl,   "Rating",         "#e67e22");
        HBox.setHgrow(s1, Priority.ALWAYS);
        HBox.setHgrow(s2, Priority.ALWAYS);
        HBox.setHgrow(s3, Priority.ALWAYS);
        stats.getChildren().addAll(s1, s2, s3);

        root.getChildren().addAll(infoCard, ridesCard, stats);

        // AUTO-REFRESH every 15 seconds
        autoRefresh = new Timeline(
            new KeyFrame(Duration.seconds(15), e -> refreshAll()));
        autoRefresh.setCycleCount(Timeline.INDEFINITE);
        autoRefresh.play();

        return root;
    }

    private void refreshAll() {
        loadRides();
        stampRefresh();
        Driver d = drvCtrl.getDriverByName(user.getUsername());
        if (d != null) {
            ridesLbl.setText(String.valueOf(d.getRidesCompleted()));
            earningsLbl.setText("Rs." + (int) d.getEarnings());
            ratingLbl.setText(d.getRating() + " *");
        }
    }

    private void stampRefresh() {
        lastRefreshLbl.setText(
            "Updated " + LocalTime.now().format(
                DateTimeFormatter.ofPattern("HH:mm:ss")));
    }

    private void loadRides() {
        ridesContainer.getChildren().clear();

        List<Booking> myRides = bookCtrl.getAllBookings()
            .stream()
            .filter(b -> user.getUsername().equalsIgnoreCase(b.getDriver())
                      || "Rajesh".equalsIgnoreCase(b.getDriver()))
            .collect(Collectors.toList());

        if (myRides.isEmpty()) {
            Label none = new Label("No rides assigned currently.");
            none.setStyle("-fx-text-fill:#888;-fx-font-size:13px;");
            ridesContainer.getChildren().add(none);
        } else {
            for (Booking b : myRides) {
                ridesContainer.getChildren().add(rideCard(b));
            }
        }
    }

    // ── individual ride card ──────────────────────────────────────────────────
    private VBox rideCard(Booking b) {
        VBox rc = new VBox(12);
        rc.setStyle(
            "-fx-background-color:#f8f9fa;" +
            "-fx-background-radius:6;" +
            "-fx-border-color:#dee2e6;" +
            "-fx-border-radius:6;" +
            "-fx-border-width:1;" +
            "-fx-padding:15;");

        GridPane g = new GridPane();
        g.setHgap(20);
        g.setVgap(6);
        addRow(g, 0, "Booking ID:", String.valueOf(b.getBookingId()));
        addRow(g, 1, "Customer:",   b.getCustomerName());
        addRow(g, 2, "Pickup:",     b.getPickupLocation());
        addRow(g, 3, "Drop-off:",   b.getDestination());
        addRow(g, 4, "Fare:",       "Rs." + (int) b.getFare());

        Label sk = new Label("Status:");
        sk.setStyle("-fx-font-weight:bold;-fx-text-fill:#555;-fx-font-size:13px;");
        Label sv = new Label(b.getStatus());
        sv.setStyle(statusStyle(b.getStatus()));
        g.add(sk, 0, 5);
        g.add(sv, 1, 5);

        Button ab = rideBtn("Accept Ride",   "#28a745");
        Button sb = rideBtn("Start Ride",    "#2255A4");
        Button cb = rideBtn("Complete Ride", "#e67e22");

        applyBtnState(ab, sb, cb, b.getStatus());

        ab.setOnAction(e -> {
            bookCtrl.updateStatus(b.getBookingId(), "Assigned");
            b.setStatus("Assigned");
            sv.setText("Assigned");
            sv.setStyle(statusStyle("Assigned"));
            applyBtnState(ab, sb, cb, "Assigned");
        });

        sb.setOnAction(e -> {
            if (!"Assigned".equals(b.getStatus())) {
                showInfo("Not Ready", "Please accept the ride first.");
                return;
            }
            bookCtrl.updateStatus(b.getBookingId(), "In Progress");
            b.setStatus("In Progress");
            sv.setText("In Progress");
            sv.setStyle(statusStyle("In Progress"));
            applyBtnState(ab, sb, cb, "In Progress");
        });

        cb.setOnAction(e -> {
            if (!"In Progress".equals(b.getStatus())) {
                showInfo("Not Ready", "Please start the ride first.");
                return;
            }
            bookCtrl.updateStatus(b.getBookingId(), "Completed");
            b.setStatus("Completed");
            sv.setText("Completed");
            sv.setStyle(statusStyle("Completed"));
            applyBtnState(ab, sb, cb, "Completed");

            // Update driver stats in DB
            drvCtrl.updateStats(user.getUsername(), b.getFare());

            // Immediately refresh stat labels
            Driver d = drvCtrl.getDriverByName(user.getUsername());
            if (d != null) {
                ridesLbl.setText(String.valueOf(d.getRidesCompleted()));
                earningsLbl.setText("Rs." + (int) d.getEarnings());
            }
            showInfo("Completed",
                "Booking #" + b.getBookingId() + " completed!");
        });

        HBox btns = new HBox(12, ab, sb, cb);
        btns.setAlignment(Pos.CENTER_LEFT);
        rc.getChildren().addAll(g, btns);
        return rc;
    }

    private void applyBtnState(Button ab, Button sb,
                                Button cb, String status) {
        switch (status) {
            case "Pending":
                ab.setDisable(false);
                sb.setDisable(true);
                cb.setDisable(true);
                break;
            case "Assigned":
                ab.setDisable(true);
                sb.setDisable(false);
                cb.setDisable(true);
                break;
            case "In Progress":
                ab.setDisable(true);
                sb.setDisable(true);
                cb.setDisable(false);
                break;
            case "Completed":
                ab.setDisable(true);
                sb.setDisable(true);
                cb.setDisable(true);
                break;
            default:
                ab.setDisable(false);
                sb.setDisable(false);
                cb.setDisable(false);
        }
    }

    // ── helpers ───────────────────────────────────────────────────────────────
    private void addRow(GridPane g, int row, String k, String v) {
        Label kl = new Label(k);
        kl.setStyle("-fx-font-weight:bold;-fx-text-fill:#555;-fx-font-size:13px;");
        Label vl = new Label(v);
        vl.setStyle("-fx-font-size:13px;-fx-font-weight:bold;-fx-text-fill:#2c3e50;");
        g.add(kl, 0, row);
        g.add(vl, 1, row);
    }

    private String statusStyle(String status) {
        switch (status) {
            case "Assigned":    return "-fx-font-weight:bold;-fx-text-fill:#2255A4;";
            case "In Progress": return "-fx-font-weight:bold;-fx-text-fill:#17a2b8;";
            case "Completed":   return "-fx-font-weight:bold;-fx-text-fill:#28a745;";
            default:            return "-fx-font-weight:bold;-fx-text-fill:#e67e22;";
        }
    }

    private VBox makeCard() {
        VBox c = new VBox(12);
        c.setStyle(
            "-fx-background-color:white;" +
            "-fx-background-radius:8;" +
            "-fx-padding:20;" +
            "-fx-effect:dropshadow(gaussian,rgba(0,0,0,.07),8,0,0,2);");
        return c;
    }

    private Label statNum(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size:18px;-fx-font-weight:bold;-fx-text-fill:white;");
        return l;
    }

    private VBox miniStat(Label numLbl, String label, String color) {
        VBox v = new VBox(5);
        v.setAlignment(Pos.CENTER);
        v.setPadding(new Insets(15));
        v.setStyle("-fx-background-color:" + color + ";-fx-background-radius:8;");
        Label ll = new Label(label);
        ll.setStyle("-fx-font-size:11px;-fx-text-fill:rgba(255,255,255,.88);");
        v.getChildren().addAll(numLbl, ll);
        return v;
    }

    private Button rideBtn(String text, String color) {
        Button b = new Button(text);
        b.setStyle(
            "-fx-background-color:" + color + ";" +
            "-fx-text-fill:white;" +
            "-fx-font-size:12px;" +
            "-fx-font-weight:bold;" +
            "-fx-background-radius:5;" +
            "-fx-padding:8 18;" +
            "-fx-cursor:hand;");
        return b;
    }

    private void showInfo(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        a.setTitle(title);
        a.setHeaderText(null);
        a.showAndWait();
    }

    private String cap(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}