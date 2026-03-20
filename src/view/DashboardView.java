package view;

import application.Main;
import controller.BookingController;
import controller.DriverController;
import controller.VehicleController;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import model.Booking;
import model.Driver;
import model.User;
import model.Vehicle;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class DashboardView {

    private final Stage             stage;
    private final User              user;
    private final BookingController bookCtrl = new BookingController();
    private final DriverController  drvCtrl  = new DriverController();
    private final VehicleController vehCtrl  = new VehicleController();

    private Label              driverCountLbl;
    private Label              vehicleCountLbl;
    private Label              pendingCountLbl;
    private Label              totalCountLbl;
    private Label              pendingNotifLbl;
    private Label              clockLbl;
    private TableView<Booking> recentTable;
    private Timeline           autoRefresh;
    private Timeline           clockTick;
    private Timeline           driverPageRefresh;
    private Timeline           vehiclePageRefresh;
    private BorderPane         root;

    public DashboardView(Stage stage, User user) {
        this.stage = stage;
        this.user  = user;
    }

    public Parent getView() {
        root = new BorderPane();
        root.setTop(titleBar());
        root.setLeft(sidebar());
        root.setCenter(dashHome());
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

        Label title = new Label("Taxi Booking Management System");
        title.setStyle(
            "-fx-text-fill:white;" +
            "-fx-font-size:15px;" +
            "-fx-font-weight:bold;");

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        clockLbl = new Label();
        clockLbl.setStyle(
            "-fx-text-fill:rgba(255,255,255,.80);" +
            "-fx-font-size:12px;");
        refreshClock();

        clockTick = new Timeline(
            new KeyFrame(Duration.seconds(1), e -> refreshClock()));
        clockTick.setCycleCount(Timeline.INDEFINITE);
        clockTick.play();

        Label info = new Label(
            "   |   " + user.getUsername() + "  (" + user.getRole() + ")");
        info.setStyle(
            "-fx-text-fill:rgba(255,255,255,.85);" +
            "-fx-font-size:12px;");

        bar.getChildren().addAll(title, sp, clockLbl, info);
        return bar;
    }

    private void refreshClock() {
        clockLbl.setText(
            LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
    }

    private void stopTimers() {
        if (autoRefresh        != null) autoRefresh.stop();
        if (clockTick          != null) clockTick.stop();
        if (driverPageRefresh  != null) driverPageRefresh.stop();
        if (vehiclePageRefresh != null) vehiclePageRefresh.stop();
    }

    private void stopAutoRefresh() {
        if (autoRefresh        != null) autoRefresh.stop();
        if (driverPageRefresh  != null) driverPageRefresh.stop();
        if (vehiclePageRefresh != null) vehiclePageRefresh.stop();
    }

    // ── sidebar ───────────────────────────────────────────────────────────────
    private VBox sidebar() {
        VBox sb = new VBox(0);
        sb.setStyle(
            "-fx-background-color:#2255A4;" +
            "-fx-min-width:205px;" +
            "-fx-max-width:205px;");

        Button b1 = sbBtn("  Dashboard",          true);
        Button b2 = sbBtn("  Manage Drivers",      false);
        Button b3 = sbBtn("  Manage Vehicles",     false);
        Button b4 = sbBtn("  Booking Management",  false);
        Button b5 = sbBtn("  Reports",             false);
        Button b6 = sbBtn("  User Management",     false);
        Button b7 = sbBtn("  Logout",              false);

        Region gap = new Region();
        VBox.setVgrow(gap, Priority.ALWAYS);
        sb.getChildren().addAll(b1, b2, b3, b4, b5, b6, gap, b7);

        b1.setOnAction(e -> { act(sb, b1); stopAutoRefresh(); root.setCenter(dashHome()); });
        b2.setOnAction(e -> { act(sb, b2); stopAutoRefresh(); root.setCenter(driversPage()); });
        b3.setOnAction(e -> { act(sb, b3); stopAutoRefresh(); root.setCenter(vehiclesPage()); });
        b4.setOnAction(e -> {
            act(sb, b4); stopAutoRefresh();
            root.setCenter(new BookingManagementView(bookCtrl, drvCtrl).getView());
        });
        b5.setOnAction(e -> {
            act(sb, b5); stopAutoRefresh();
            root.setCenter(new ReportsView(bookCtrl, drvCtrl).getView());
        });
        b6.setOnAction(e -> { act(sb, b6); stopAutoRefresh(); root.setCenter(usersPage()); });
        b7.setOnAction(e -> {
            stopTimers();
            Main.navigateTo(new LoginView(stage).getView(), 920, 630);
        });

        return sb;
    }

    // ── dashboard home ────────────────────────────────────────────────────────
    private VBox dashHome() {
        VBox v = new VBox(20);
        v.setStyle("-fx-background-color:#f0f2f5;");
        v.setPadding(new Insets(25));

        Label wlc = new Label("Welcome, " + user.getUsername() + "!");
        wlc.setStyle(
            "-fx-font-size:22px;" +
            "-fx-font-weight:bold;" +
            "-fx-text-fill:#2c3e50;");

        // stat cards with live labels
        driverCountLbl  = bigNum(String.valueOf(drvCtrl.getTotalDrivers()));
        vehicleCountLbl = bigNum(String.valueOf(vehCtrl.getTotalVehicles()));
        pendingCountLbl = bigNum(String.valueOf(bookCtrl.getPendingBookings()));
        totalCountLbl   = bigNum(String.valueOf(bookCtrl.getTotalBookings()));

        HBox cards = new HBox(15);
        cards.getChildren().addAll(
            sCard(driverCountLbl,  "Total Drivers",    "#2255A4"),
            sCard(vehicleCountLbl, "Total Vehicles",   "#28a745"),
            sCard(pendingCountLbl, "Pending Bookings", "#e67e22"),
            sCard(totalCountLbl,   "Total Bookings",   "#17a2b8")
        );

        // notifications
        VBox notif = new VBox(8);
        notif.setStyle(
            "-fx-background-color:white;" +
            "-fx-background-radius:8;" +
            "-fx-padding:18;" +
            "-fx-effect:dropshadow(gaussian,rgba(0,0,0,.07),8,0,0,2);");

        Label notifTitle = new Label("Notifications");
        notifTitle.setStyle(
            "-fx-font-size:15px;" +
            "-fx-font-weight:bold;" +
            "-fx-text-fill:#2c3e50;");

        pendingNotifLbl = nItem(
            "  " + bookCtrl.getPendingBookings() + " New Booking Requests");

        notif.getChildren().addAll(
            notifTitle,
            new Separator(),
            nItem("  System Update Scheduled"),
            pendingNotifLbl,
            nItem("  Driver License Expiry Reminder")
        );

        // quick actions
        HBox qa = new HBox(12);
        qa.setAlignment(Pos.CENTER_LEFT);

        Button ab  = aBtn("+ Add Booking",  "#2255A4");
        Button rb  = aBtn("View Reports",   "#17a2b8");
        Button rfb = aBtn("Refresh Now",    "#6c757d");

        ab.setOnAction(e ->
            root.setCenter(new BookingManagementView(bookCtrl, drvCtrl).getView()));
        rb.setOnAction(e ->
            root.setCenter(new ReportsView(bookCtrl, drvCtrl).getView()));
        rfb.setOnAction(e -> refreshDashStats());

        qa.getChildren().addAll(ab, rb, rfb);

        // recent bookings
        VBox rec = new VBox(12);
        rec.setStyle(
            "-fx-background-color:white;" +
            "-fx-background-radius:8;" +
            "-fx-padding:18;" +
            "-fx-effect:dropshadow(gaussian,rgba(0,0,0,.07),8,0,0,2);");

        Label recTitle = new Label("Recent Bookings");
        recTitle.setStyle(
            "-fx-font-size:15px;" +
            "-fx-font-weight:bold;" +
            "-fx-text-fill:#2c3e50;");

        recentTable = new TableView<>();
        recentTable.setStyle(tStyle());
        recentTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        recentTable.setPrefHeight(175);

        TableColumn<Booking, String> c1 = new TableColumn<>("ID");
        c1.setCellValueFactory(d ->
            new SimpleStringProperty(String.valueOf(d.getValue().getBookingId())));

        TableColumn<Booking, String> c2 = new TableColumn<>("Customer");
        c2.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getCustomerName()));

        TableColumn<Booking, String> c3 = new TableColumn<>("Pickup");
        c3.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getPickupLocation()));

        TableColumn<Booking, String> c4 = new TableColumn<>("Destination");
        c4.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getDestination()));

        TableColumn<Booking, String> c5 = new TableColumn<>("Fare");
        c5.setCellValueFactory(d ->
            new SimpleStringProperty("Rs." + (int) d.getValue().getFare()));

        TableColumn<Booking, String> c6 = new TableColumn<>("Status");
        c6.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getStatus()));
        c6.setCellFactory(col -> new TableCell<Booking, String>() {
            @Override
            protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || s == null) { setText(null); setStyle(""); return; }
                setText(s);
                setStyle(statusStyle(s));
            }
        });

        recentTable.getColumns().addAll(c1, c2, c3, c4, c5, c6);
        loadRecentBookings();

        rec.getChildren().addAll(recTitle, new Separator(), recentTable);
        v.getChildren().addAll(wlc, cards, notif, qa, rec);

        // AUTO-REFRESH every 15 seconds
        autoRefresh = new Timeline(
            new KeyFrame(Duration.seconds(15), e -> refreshDashStats()));
        autoRefresh.setCycleCount(Timeline.INDEFINITE);
        autoRefresh.play();

        return v;
    }

    private void refreshDashStats() {
        driverCountLbl.setText(String.valueOf(drvCtrl.getTotalDrivers()));
        vehicleCountLbl.setText(String.valueOf(vehCtrl.getTotalVehicles()));
        long pending = bookCtrl.getPendingBookings();
        pendingCountLbl.setText(String.valueOf(pending));
        totalCountLbl.setText(String.valueOf(bookCtrl.getTotalBookings()));
        pendingNotifLbl.setText("  " + pending + " New Booking Requests");
        loadRecentBookings();
    }

    private void loadRecentBookings() {
        List<Booking> all  = bookCtrl.getAllBookings();
        int           from = Math.max(0, all.size() - 5);
        recentTable.getItems().setAll(all.subList(from, all.size()));
    }

    // ── manage drivers page ───────────────────────────────────────────────────
    private VBox driversPage() {
        VBox v = page("Manage Drivers");

        ObservableList<Driver> data =
            FXCollections.observableArrayList(drvCtrl.getAllDrivers());

        // ── live status bar ───────────────────────────────────────────────────
        HBox statusBar = new HBox(8);
        statusBar.setAlignment(Pos.CENTER_LEFT);
        statusBar.setPadding(new Insets(0, 0, 6, 0));

        // pulsing green dot (toggled by Timeline)
        Label dotLbl = new Label("●");
        dotLbl.setStyle("-fx-text-fill:#28a745;-fx-font-size:10px;");

        Label syncLbl = new Label("Auto-syncing every 10s");
        syncLbl.setStyle("-fx-font-size:11px;-fx-text-fill:#888;");

        Region statusSp = new Region();
        HBox.setHgrow(statusSp, Priority.ALWAYS);

        Label driverUpdatedLbl = new Label();
        driverUpdatedLbl.setStyle(
            "-fx-font-size:11px;-fx-text-fill:#aaa;");
        stampDriverRefresh(driverUpdatedLbl);

        statusBar.getChildren().addAll(
            dotLbl, syncLbl, statusSp, driverUpdatedLbl);

        // ── toolbar ───────────────────────────────────────────────────────────
        HBox tb = new HBox(10);
        tb.setPadding(new Insets(0, 0, 10, 0));

        Button add    = aBtn("+ Add Driver",   "#2255A4");
        Button del    = aBtn("Delete Driver",  "#dc3545");
        Button toggle = aBtn("Toggle Online",  "#17a2b8");
        Button refBtn = aBtn("Refresh",        "#6c757d");
        tb.getChildren().addAll(add, del, toggle, refBtn);

        // ── table ─────────────────────────────────────────────────────────────
        TableView<Driver> t = new TableView<>(data);
        t.setStyle(tStyle());
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(t, Priority.ALWAYS);

        TableColumn<Driver, String> d1 = new TableColumn<>("Name");
        d1.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getName()));

        TableColumn<Driver, String> d2 = new TableColumn<>("Vehicle");
        d2.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getVehicleNumber()));

        TableColumn<Driver, String> d3 = new TableColumn<>("Earnings");
        d3.setCellValueFactory(d ->
            new SimpleStringProperty("Rs." + (int) d.getValue().getEarnings()));

        TableColumn<Driver, String> d4 = new TableColumn<>("Rides");
        d4.setCellValueFactory(d ->
            new SimpleStringProperty(
                String.valueOf(d.getValue().getRidesCompleted())));

        TableColumn<Driver, String> d5 = new TableColumn<>("Rating");
        d5.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getRating() + " *"));

        TableColumn<Driver, String> d6 = new TableColumn<>("Status");
        d6.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getStatus()));
        d6.setCellFactory(col -> new TableCell<Driver, String>() {
            @Override
            protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || s == null) { setText(null); setStyle(""); return; }
                setText(s);
                setStyle("Online".equals(s)
                    ? "-fx-text-fill:#28a745;-fx-font-weight:bold;"
                    : "-fx-text-fill:#dc3545;-fx-font-weight:bold;");
            }
        });

        t.getColumns().addAll(d1, d2, d3, d4, d5, d6);

        // ── add driver ────────────────────────────────────────────────────────
        add.setOnAction(e -> {
            Dialog<ButtonType> dlg = new Dialog<>();
            dlg.setTitle("Add Driver");
            dlg.setHeaderText("Enter Driver Details");

            VBox form = new VBox(8);
            form.setPadding(new Insets(20));
            form.setMinWidth(340);

            TextField nf  = makeFld("Name");
            TextField vf  = makeFld("Vehicle Number e.g. BA-02-1234");
            TextField ef  = makeFld("Earnings");
            TextField rf  = makeFld("Rides Completed");
            TextField rtf = makeFld("Rating e.g. 4.8");

            form.getChildren().addAll(
                new Label("Name:"),     nf,
                new Label("Vehicle:"),  vf,
                new Label("Earnings:"), ef,
                new Label("Rides:"),    rf,
                new Label("Rating:"),   rtf);

            dlg.getDialogPane().setContent(form);
            dlg.getDialogPane().getButtonTypes()
               .addAll(ButtonType.OK, ButtonType.CANCEL);

            dlg.showAndWait().ifPresent(r -> {
                if (r == ButtonType.OK) {
                    try {
                        drvCtrl.addDriver(
                            nf.getText().trim(),
                            vf.getText().trim(),
                            Double.parseDouble(ef.getText().trim()),
                            Integer.parseInt(rf.getText().trim()),
                            Double.parseDouble(rtf.getText().trim()));
                        data.setAll(drvCtrl.getAllDrivers());
                        stampDriverRefresh(driverUpdatedLbl);
                    } catch (NumberFormatException ex) {
                        showAlert("Enter valid numbers for Earnings, Rides and Rating.");
                    }
                }
            });
        });

        // ── delete driver ─────────────────────────────────────────────────────
        del.setOnAction(e -> {
            Driver sel = t.getSelectionModel().getSelectedItem();
            if (sel == null) { showAlert("Select a driver first."); return; }
            Alert cf = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete " + sel.getName() + "?",
                ButtonType.YES, ButtonType.NO);
            cf.setHeaderText("Confirm Delete");
            cf.showAndWait().ifPresent(r -> {
                if (r == ButtonType.YES) {
                    drvCtrl.deleteDriver(sel.getName());
                    data.setAll(drvCtrl.getAllDrivers());
                    stampDriverRefresh(driverUpdatedLbl);
                }
            });
        });

        // ── toggle online/offline ─────────────────────────────────────────────
        toggle.setOnAction(e -> {
            Driver sel = t.getSelectionModel().getSelectedItem();
            if (sel == null) { showAlert("Select a driver first."); return; }
            String next = "Online".equals(sel.getStatus()) ? "Offline" : "Online";
            drvCtrl.updateStatus(sel.getName(), next);
            data.setAll(drvCtrl.getAllDrivers());
            stampDriverRefresh(driverUpdatedLbl);
        });

        // ── manual refresh ────────────────────────────────────────────────────
        refBtn.setOnAction(e -> {
            data.setAll(drvCtrl.getAllDrivers());
            stampDriverRefresh(driverUpdatedLbl);
        });

        // ── AUTO-REFRESH every 10 seconds ─────────────────────────────────────
        // Stop any existing driver page timeline first
        if (driverPageRefresh != null) driverPageRefresh.stop();

        // Dot pulse: alternates visible/invisible every 1s
        final boolean[] dotVisible = {true};
        driverPageRefresh = new Timeline(
            // Pulse the dot every 1 second
            new KeyFrame(Duration.seconds(1), e -> {
                dotVisible[0] = !dotVisible[0];
                dotLbl.setStyle(dotVisible[0]
                    ? "-fx-text-fill:#28a745;-fx-font-size:10px;"
                    : "-fx-text-fill:transparent;-fx-font-size:10px;");
            }),
            // Reload data every 10 seconds
            new KeyFrame(Duration.seconds(10), e -> {
                data.setAll(drvCtrl.getAllDrivers());
                stampDriverRefresh(driverUpdatedLbl);
            })
        );
        driverPageRefresh.setCycleCount(Timeline.INDEFINITE);
        driverPageRefresh.play();

        // Stop timeline when user navigates away
        v.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene == null && driverPageRefresh != null) {
                driverPageRefresh.stop();
            }
        });

        v.getChildren().addAll(statusBar, tb, t);
        return v;
    }

    private void stampDriverRefresh(Label lbl) {
        lbl.setText("Last updated: " +
            LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
    }

    // ── manage vehicles page ──────────────────────────────────────────────────
    private VBox vehiclesPage() {
        VBox v = page("Manage Vehicles");

        ObservableList<Vehicle> data =
            FXCollections.observableArrayList(vehCtrl.getAllVehicles());

        // ── live status bar ───────────────────────────────────────────────────
        HBox statusBar = new HBox(8);
        statusBar.setAlignment(Pos.CENTER_LEFT);
        statusBar.setPadding(new Insets(0, 0, 6, 0));

        Label dotLbl = new Label("●");
        dotLbl.setStyle("-fx-text-fill:#28a745;-fx-font-size:10px;");

        Label syncLbl = new Label("Auto-syncing every 10s");
        syncLbl.setStyle("-fx-font-size:11px;-fx-text-fill:#888;");

        Region statusSp = new Region();
        HBox.setHgrow(statusSp, Priority.ALWAYS);

        Label vehicleUpdatedLbl = new Label();
        vehicleUpdatedLbl.setStyle("-fx-font-size:11px;-fx-text-fill:#aaa;");
        stampVehicleRefresh(vehicleUpdatedLbl);

        statusBar.getChildren().addAll(
            dotLbl, syncLbl, statusSp, vehicleUpdatedLbl);

        // ── toolbar ───────────────────────────────────────────────────────────
        HBox tb = new HBox(10);
        tb.setPadding(new Insets(0, 0, 10, 0));

        Button add    = aBtn("+ Add Vehicle",  "#2255A4");
        Button del    = aBtn("Delete Vehicle", "#dc3545");
        Button toggle = aBtn("Toggle Status",  "#17a2b8");
        Button refBtn = aBtn("Refresh",        "#6c757d");
        tb.getChildren().addAll(add, del, toggle, refBtn);

        // ── table ─────────────────────────────────────────────────────────────
        TableView<Vehicle> t = new TableView<>(data);
        t.setStyle(tStyle());
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(t, Priority.ALWAYS);

        TableColumn<Vehicle, String> v1 = new TableColumn<>("Plate");
        v1.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getPlateNumber()));

        TableColumn<Vehicle, String> v2 = new TableColumn<>("Model");
        v2.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getModel()));

        TableColumn<Vehicle, String> v3 = new TableColumn<>("Driver");
        v3.setCellValueFactory(d ->
            new SimpleStringProperty(
                d.getValue().getAssignedDriver() != null
                && !d.getValue().getAssignedDriver().isEmpty()
                ? d.getValue().getAssignedDriver() : "—"));

        TableColumn<Vehicle, String> v4 = new TableColumn<>("Status");
        v4.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getStatus()));
        v4.setCellFactory(col -> new TableCell<Vehicle, String>() {
            @Override
            protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || s == null) { setText(null); setStyle(""); return; }
                setText(s);
                if ("Active".equals(s)) {
                    setStyle("-fx-text-fill:#28a745;-fx-font-weight:bold;");
                } else if ("Maintenance".equals(s)) {
                    setStyle("-fx-text-fill:#dc3545;-fx-font-weight:bold;");
                } else {
                    setStyle("-fx-text-fill:#e67e22;-fx-font-weight:bold;");
                }
            }
        });

        t.getColumns().addAll(v1, v2, v3, v4);

        // ── add vehicle ───────────────────────────────────────────────────────
        add.setOnAction(e -> {
            Dialog<ButtonType> dlg = new Dialog<>();
            dlg.setTitle("Add Vehicle");
            dlg.setHeaderText("Enter Vehicle Details");

            VBox form = new VBox(8);
            form.setPadding(new Insets(20));
            form.setMinWidth(320);

            TextField pf = makeFld("Plate Number e.g. BA-05-1234");
            TextField mf = makeFld("Model e.g. Toyota Corolla");
            TextField df = makeFld("Assigned Driver");

            ComboBox<String> cb = new ComboBox<>();
            cb.getItems().addAll("Active", "Idle", "Maintenance");
            cb.setValue("Active");
            cb.setMaxWidth(Double.MAX_VALUE);

            form.getChildren().addAll(
                new Label("Plate:"),  pf,
                new Label("Model:"),  mf,
                new Label("Driver:"), df,
                new Label("Status:"), cb);

            dlg.getDialogPane().setContent(form);
            dlg.getDialogPane().getButtonTypes()
               .addAll(ButtonType.OK, ButtonType.CANCEL);

            dlg.showAndWait().ifPresent(r -> {
                if (r == ButtonType.OK) {
                    if (pf.getText().trim().isEmpty()
                            || mf.getText().trim().isEmpty()) {
                        showAlert("Plate and Model are required.");
                        return;
                    }
                    vehCtrl.addVehicle(
                        pf.getText().trim(),
                        mf.getText().trim(),
                        df.getText().trim(),
                        cb.getValue());
                    data.setAll(vehCtrl.getAllVehicles());
                    stampVehicleRefresh(vehicleUpdatedLbl);
                }
            });
        });

        // ── delete vehicle ────────────────────────────────────────────────────
        del.setOnAction(e -> {
            Vehicle sel = t.getSelectionModel().getSelectedItem();
            if (sel == null) { showAlert("Select a vehicle first."); return; }
            Alert cf = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete vehicle " + sel.getPlateNumber() + "?",
                ButtonType.YES, ButtonType.NO);
            cf.setHeaderText("Confirm Delete");
            cf.showAndWait().ifPresent(r -> {
                if (r == ButtonType.YES) {
                    vehCtrl.deleteVehicle(sel.getId());
                    data.setAll(vehCtrl.getAllVehicles());
                    stampVehicleRefresh(vehicleUpdatedLbl);
                }
            });
        });

        // ── toggle Active/Idle ────────────────────────────────────────────────
        toggle.setOnAction(e -> {
            Vehicle sel = t.getSelectionModel().getSelectedItem();
            if (sel == null) { showAlert("Select a vehicle first."); return; }
            String next = "Active".equals(sel.getStatus()) ? "Idle" : "Active";
            vehCtrl.updateStatus(sel.getId(), next);
            data.setAll(vehCtrl.getAllVehicles());
            stampVehicleRefresh(vehicleUpdatedLbl);
        });

        // ── manual refresh ────────────────────────────────────────────────────
        refBtn.setOnAction(e -> {
            data.setAll(vehCtrl.getAllVehicles());
            stampVehicleRefresh(vehicleUpdatedLbl);
        });

        // ── AUTO-REFRESH every 10 seconds ─────────────────────────────────────
        if (vehiclePageRefresh != null) vehiclePageRefresh.stop();

        final boolean[] dotVisible = {true};
        vehiclePageRefresh = new Timeline(
            new KeyFrame(Duration.seconds(1), e -> {
                dotVisible[0] = !dotVisible[0];
                dotLbl.setStyle(dotVisible[0]
                    ? "-fx-text-fill:#28a745;-fx-font-size:10px;"
                    : "-fx-text-fill:transparent;-fx-font-size:10px;");
            }),
            new KeyFrame(Duration.seconds(10), e -> {
                data.setAll(vehCtrl.getAllVehicles());
                stampVehicleRefresh(vehicleUpdatedLbl);
            })
        );
        vehiclePageRefresh.setCycleCount(Timeline.INDEFINITE);
        vehiclePageRefresh.play();

        v.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene == null && vehiclePageRefresh != null) {
                vehiclePageRefresh.stop();
            }
        });

        v.getChildren().addAll(statusBar, tb, t);
        return v;
    }

    private void stampVehicleRefresh(Label lbl) {
        lbl.setText("Last updated: " +
            LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
    }

    // ── user management page ──────────────────────────────────────────────────
    private VBox usersPage() {
        VBox v = page("User Management");

        TableView<String[]> t = new TableView<>();
        t.setStyle(tStyle());
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(t, Priority.ALWAYS);

        TableColumn<String[], String> uc = new TableColumn<>("Username");
        uc.setCellValueFactory(d -> new SimpleStringProperty(d.getValue()[0]));
        TableColumn<String[], String> rc = new TableColumn<>("Role");
        rc.setCellValueFactory(d -> new SimpleStringProperty(d.getValue()[1]));
        TableColumn<String[], String> sc = new TableColumn<>("Status");
        sc.setCellValueFactory(d -> new SimpleStringProperty(d.getValue()[2]));

        t.getColumns().addAll(uc, rc, sc);
        loadUsers(t);

        HBox tb = new HBox(10);
        tb.setPadding(new Insets(0, 0, 10, 0));
        Button delBtn = aBtn("Delete User", "#dc3545");
        Button refBtn = aBtn("Refresh",     "#6c757d");
        tb.getChildren().addAll(delBtn, refBtn);

        delBtn.setOnAction(e -> {
            String[] sel = t.getSelectionModel().getSelectedItem();
            if (sel == null) { showAlert("Select a user first."); return; }
            if ("admin".equalsIgnoreCase(sel[0])) {
                showAlert("Cannot delete the admin user."); return;
            }
            Alert cf = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete user: " + sel[0] + "?",
                ButtonType.YES, ButtonType.NO);
            cf.setHeaderText("Confirm Delete");
            cf.showAndWait().ifPresent(r -> {
                if (r == ButtonType.YES) {
                    deleteUser(sel[0]);
                    loadUsers(t);
                }
            });
        });

        refBtn.setOnAction(e -> loadUsers(t));
        v.getChildren().addAll(tb, t);
        return v;
    }

    private void loadUsers(TableView<String[]> t) {
        t.getItems().clear();
        String sql =
            "SELECT username, role, " +
            "COALESCE(status,'Active') AS status " +
            "FROM users ORDER BY id";
        try {
            Connection conn  = model.DatabaseConnection.getConnection();
            Statement  stmt  = conn.createStatement();
            ResultSet  rs    = stmt.executeQuery(sql);
            while (rs.next()) {
                t.getItems().add(new String[]{
                    rs.getString("username"),
                    rs.getString("role"),
                    rs.getString("status")
                });
            }
        } catch (Exception e) {
            System.err.println("loadUsers: " + e.getMessage());
        }
    }

    private void deleteUser(String username) {
        try {
            Connection        conn = model.DatabaseConnection.getConnection();
            PreparedStatement ps   =
                conn.prepareStatement("DELETE FROM users WHERE username = ?");
            ps.setString(1, username);
            ps.executeUpdate();
        } catch (Exception e) {
            System.err.println("deleteUser: " + e.getMessage());
        }
    }

    // ── helpers ───────────────────────────────────────────────────────────────
    private VBox sCard(Label numLbl, String label, String color) {
        VBox card = new VBox(6);
        card.setAlignment(Pos.CENTER);
        card.setMinWidth(168);
        card.setStyle(
            "-fx-background-color:" + color + ";" +
            "-fx-background-radius:8;" +
            "-fx-padding:18 25;" +
            "-fx-effect:dropshadow(gaussian,rgba(0,0,0,.18),10,0,0,3);");
        Label ll = new Label(label);
        ll.setStyle("-fx-font-size:12px;-fx-text-fill:rgba(255,255,255,.9);");
        card.getChildren().addAll(numLbl, ll);
        return card;
    }

    private Label bigNum(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size:30px;-fx-font-weight:bold;-fx-text-fill:white;");
        return l;
    }

    private Label nItem(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size:12px;-fx-text-fill:#444;-fx-padding:3 0;");
        return l;
    }

    private Button aBtn(String text, String color) {
        Button b = new Button(text);
        b.setStyle(
            "-fx-background-color:" + color + ";" +
            "-fx-text-fill:white;" +
            "-fx-font-size:13px;" +
            "-fx-font-weight:bold;" +
            "-fx-background-radius:5;" +
            "-fx-padding:9 20;" +
            "-fx-cursor:hand;");
        return b;
    }

    private Button sbBtn(String text, boolean active) {
        Button b = new Button(text);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setStyle(active ? aStyle() : nStyle());
        return b;
    }

    private void act(VBox sb, Button target) {
        sb.getChildren().forEach(n -> {
            if (n instanceof Button) ((Button) n).setStyle(nStyle());
        });
        target.setStyle(aStyle());
    }

    private String nStyle() {
        return "-fx-background-color:transparent;" +
               "-fx-text-fill:rgba(255,255,255,.88);" +
               "-fx-font-size:13px;" +
               "-fx-alignment:center-left;" +
               "-fx-padding:12 20;" +
               "-fx-cursor:hand;" +
               "-fx-background-radius:0;";
    }

    private String aStyle() {
        return "-fx-background-color:rgba(255,255,255,.22);" +
               "-fx-text-fill:white;" +
               "-fx-font-size:13px;" +
               "-fx-font-weight:bold;" +
               "-fx-alignment:center-left;" +
               "-fx-padding:12 20;" +
               "-fx-cursor:hand;" +
               "-fx-background-radius:0;";
    }

    private VBox page(String title) {
        VBox v = new VBox(15);
        v.setStyle("-fx-background-color:#f0f2f5;");
        v.setPadding(new Insets(25));
        Label l = new Label(title);
        l.setStyle("-fx-font-size:22px;-fx-font-weight:bold;-fx-text-fill:#2c3e50;");
        v.getChildren().add(l);
        return v;
    }

    private TextField makeFld(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle(
            "-fx-background-color:white;" +
            "-fx-border-color:#ced4da;" +
            "-fx-border-radius:4;" +
            "-fx-background-radius:4;" +
            "-fx-padding:8 12;" +
            "-fx-font-size:13px;");
        return tf;
    }

    private void showAlert(String msg) {
        Alert a = new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK);
        a.setHeaderText(null);
        a.showAndWait();
    }

    private String statusStyle(String s) {
        switch (s) {
            case "Assigned":    return "-fx-text-fill:#2255A4;-fx-font-weight:bold;";
            case "Pending":     return "-fx-text-fill:#e67e22;-fx-font-weight:bold;";
            case "Completed":   return "-fx-text-fill:#28a745;-fx-font-weight:bold;";
            case "In Progress": return "-fx-text-fill:#17a2b8;-fx-font-weight:bold;";
            default:            return "";
        }
    }

    private String tStyle() {
        return "-fx-background-color:white;" +
               "-fx-background-radius:8;" +
               "-fx-border-color:#dee2e6;" +
               "-fx-border-radius:8;" +
               "-fx-border-width:1;";
    }
}