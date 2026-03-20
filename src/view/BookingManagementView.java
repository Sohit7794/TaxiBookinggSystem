package view;

import controller.BookingController;
import controller.DriverController;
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
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import model.Booking;
import model.Driver;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class BookingManagementView {

    private final BookingController bookCtrl;
    private final DriverController  drvCtrl;

    private TableView<Booking>      table;
    private ObservableList<Booking> data;
    private Timeline                autoRefresh;
    private Label                   lastRefreshLbl;

    public BookingManagementView(BookingController bc, DriverController dc) {
        this.bookCtrl = bc;
        this.drvCtrl  = dc;
    }

    public Parent getView() {
        VBox root = new VBox(15);
        root.setStyle("-fx-background-color:#f0f2f5;");
        root.setPadding(new Insets(20));

        // Header row
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Booking Management");
        title.setStyle(
            "-fx-font-size:22px;" +
            "-fx-font-weight:bold;" +
            "-fx-text-fill:#2c3e50;");

        Region sp0 = new Region();
        HBox.setHgrow(sp0, Priority.ALWAYS);

        lastRefreshLbl = new Label();
        lastRefreshLbl.setStyle(
            "-fx-font-size:11px;" +
            "-fx-text-fill:#aaa;");
        stampRefresh();

        header.getChildren().addAll(title, sp0, lastRefreshLbl);

        // Action bar
        HBox bar = new HBox(10);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(10, 15, 10, 15));
        bar.setStyle(
            "-fx-background-color:white;" +
            "-fx-background-radius:8;" +
            "-fx-effect:dropshadow(gaussian,rgba(0,0,0,.06),6,0,0,2);");

        TextField sf = new TextField();
        sf.setPromptText("Search Bookings...");
        sf.setStyle(
            "-fx-background-color:white;" +
            "-fx-border-color:#ced4da;" +
            "-fx-border-radius:4;" +
            "-fx-background-radius:4;" +
            "-fx-padding:7 12;" +
            "-fx-font-size:13px;" +
            "-fx-pref-height:34px;" +
            "-fx-pref-width:220px;");

        Button srch  = makeBtn("Search",          "#2255A4");
        Button add   = makeBtn("+ Add Booking",   "#2255A4");
        Button asn   = makeBtn("Assign Driver",   "#e67e22");
        Button can   = makeBtn("Cancel Booking",  "#dc3545");
        Button refBt = makeBtn("Refresh",         "#6c757d");

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        bar.getChildren().addAll(sf, srch, sp, add, asn, can, refBt);

        // Table
        table = new TableView<>();
        table.setStyle(
            "-fx-background-color:white;" +
            "-fx-background-radius:8;" +
            "-fx-border-color:#dee2e6;" +
            "-fx-border-radius:8;" +
            "-fx-border-width:1;");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Booking, String> idCol = new TableColumn<>("Booking ID");
        idCol.setCellValueFactory(d ->
            new SimpleStringProperty(String.valueOf(d.getValue().getBookingId())));

        TableColumn<Booking, String> custCol = new TableColumn<>("Customer Name");
        custCol.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getCustomerName()));

        TableColumn<Booking, String> pickupCol = new TableColumn<>("Pickup Location");
        pickupCol.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getPickupLocation()));

        TableColumn<Booking, String> destCol = new TableColumn<>("Destination");
        destCol.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getDestination()));

        TableColumn<Booking, String> fareCol = new TableColumn<>("Fare");
        fareCol.setCellValueFactory(d ->
            new SimpleStringProperty("Rs." + (int) d.getValue().getFare()));

        TableColumn<Booking, String> drvCol = new TableColumn<>("Driver");
        drvCol.setCellValueFactory(d -> {
            String drv = d.getValue().getDriver();
            return new SimpleStringProperty(
                (drv != null && !drv.isEmpty()) ? drv : "—");
        });

        TableColumn<Booking, String> statCol = new TableColumn<>("Status");
        statCol.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getStatus()));
        statCol.setCellFactory(col -> new TableCell<Booking, String>() {
            @Override
            protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || s == null) { setText(null); setStyle(""); return; }
                setText(s);
                switch (s) {
                    case "Assigned":
                        setStyle("-fx-text-fill:#2255A4;-fx-font-weight:bold;"); break;
                    case "Pending":
                        setStyle("-fx-text-fill:#e67e22;-fx-font-weight:bold;"); break;
                    case "Completed":
                        setStyle("-fx-text-fill:#28a745;-fx-font-weight:bold;"); break;
                    case "In Progress":
                        setStyle("-fx-text-fill:#17a2b8;-fx-font-weight:bold;"); break;
                    default:
                        setStyle("");
                }
            }
        });

        table.getColumns().addAll(
            idCol, custCol, pickupCol, destCol, fareCol, drvCol, statCol);

        data = FXCollections.observableArrayList(bookCtrl.getAllBookings());
        table.setItems(data);

        // Wire buttons
        srch.setOnAction(e -> {
            String kw = sf.getText().trim();
            data.setAll(kw.isEmpty()
                ? bookCtrl.getAllBookings()
                : bookCtrl.search(kw));
        });
        sf.setOnAction(e -> srch.fire());

        add.setOnAction(e -> addDialog());

        asn.setOnAction(e -> {
            Booking sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { showAlert("Please select a booking."); return; }
            if ("Completed".equals(sel.getStatus())) {
                showAlert("Booking already completed."); return;
            }
            assignDialog(sel);
        });

        can.setOnAction(e -> {
            Booking sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { showAlert("Please select a booking."); return; }
            Alert cf = new Alert(Alert.AlertType.CONFIRMATION,
                "Cancel booking #" + sel.getBookingId() + "?",
                ButtonType.YES, ButtonType.NO);
            cf.setHeaderText("Confirm Cancellation");
            cf.showAndWait().ifPresent(r -> {
                if (r == ButtonType.YES) {
                    bookCtrl.cancelBooking(sel.getBookingId());
                    refreshData();
                }
            });
        });

        refBt.setOnAction(e -> refreshData());

        root.getChildren().addAll(header, bar, table);

        // AUTO-REFRESH every 15 seconds
        autoRefresh = new Timeline(
            new KeyFrame(Duration.seconds(15), e -> refreshData()));
        autoRefresh.setCycleCount(Timeline.INDEFINITE);
        autoRefresh.play();

        root.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene == null && autoRefresh != null) autoRefresh.stop();
        });

        return root;
    }

    private void refreshData() {
        data.setAll(bookCtrl.getAllBookings());
        stampRefresh();
    }

    private void stampRefresh() {
        lastRefreshLbl.setText(
            "Last updated: " +
            LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
    }

    // Add booking dialog
    private void addDialog() {
        Dialog<ButtonType> dlg = new Dialog<>();
        dlg.setTitle("Add New Booking");
        dlg.setHeaderText("Enter Booking Details");

        VBox form = new VBox(8);
        form.setPadding(new Insets(20));
        form.setMinWidth(360);

        TextField cf = makeFld("Customer Name");
        TextField pf = makeFld("Pickup Location");
        TextField df = makeFld("Destination");
        TextField ff = makeFld("Fare (Rs.)");

        ComboBox<String> drvBox = new ComboBox<>();
        drvBox.getItems().add("— Assign Later —");
        List<Driver> drivers = drvCtrl.getAllDrivers();
        for (Driver d : drivers) {
            drvBox.getItems().add(d.getName());
        }
        drvBox.setValue("— Assign Later —");
        drvBox.setMaxWidth(Double.MAX_VALUE);

        form.getChildren().addAll(
            new Label("Customer Name:"),     cf,
            new Label("Pickup Location:"),   pf,
            new Label("Destination:"),       df,
            new Label("Fare (Rs.):"),        ff,
            new Label("Driver (optional):"), drvBox);

        dlg.getDialogPane().setContent(form);
        dlg.getDialogPane().getButtonTypes()
           .addAll(ButtonType.OK, ButtonType.CANCEL);

        dlg.showAndWait().ifPresent(r -> {
            if (r == ButtonType.OK) {
                try {
                    String c = cf.getText().trim();
                    String p = pf.getText().trim();
                    String d = df.getText().trim();
                    double f = Double.parseDouble(ff.getText().trim());
                    if (c.isEmpty() || p.isEmpty() || d.isEmpty()) {
                        showAlert("Customer, pickup and destination are required.");
                        return;
                    }
                    bookCtrl.addBooking(c, p, d, f);
                    String chosen = drvBox.getValue();
                    if (chosen != null && !chosen.startsWith("—")) {
                        List<Booking> all = bookCtrl.getAllBookings();
                        if (!all.isEmpty()) {
                            int newId = all.get(all.size() - 1).getBookingId();
                            bookCtrl.assignDriver(newId, chosen);
                        }
                    }
                    refreshData();
                } catch (NumberFormatException ex) {
                    showAlert("Enter a valid fare amount.");
                }
            }
        });
    }

    // Assign driver dialog
    private void assignDialog(Booking b) {
        List<Driver> drivers = drvCtrl.getAllDrivers();
        if (drivers.isEmpty()) { showAlert("No drivers available."); return; }

        List<String> names = new ArrayList<>();
        for (Driver d : drivers) names.add(d.getName());

        ChoiceDialog<String> dlg = new ChoiceDialog<>(names.get(0), names);
        dlg.setTitle("Assign Driver");
        dlg.setHeaderText("Booking #" + b.getBookingId()
            + " — " + b.getPickupLocation()
            + " to " + b.getDestination());
        dlg.setContentText("Select Driver:");

        dlg.showAndWait().ifPresent(name -> {
            bookCtrl.assignDriver(b.getBookingId(), name);
            refreshData();
        });
    }

    private Button makeBtn(String text, String color) {
        Button b = new Button(text);
        b.setStyle(
            "-fx-background-color:" + color + ";" +
            "-fx-text-fill:white;" +
            "-fx-font-size:12px;" +
            "-fx-font-weight:bold;" +
            "-fx-background-radius:5;" +
            "-fx-padding:7 16;" +
            "-fx-cursor:hand;");
        return b;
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
}