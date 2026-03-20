package view;

import controller.BookingController;
import controller.DriverController;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import model.Driver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class ReportsView {

    private final BookingController bookCtrl;
    private final DriverController  drvCtrl;

    private Label              totalBookingsLbl;
    private Label              totalRevenueLbl;
    private Label              lastRefreshLbl;
    private TableView<Driver>  driverTable;
    private Timeline           autoRefresh;

    public ReportsView(BookingController bc, DriverController dc) {
        this.bookCtrl = bc;
        this.drvCtrl  = dc;
    }

    public Parent getView() {
        VBox root = new VBox(18);
        root.setStyle("-fx-background-color:#f0f2f5;");
        root.setPadding(new Insets(20));

        // Header
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Reports");
        title.setStyle(
            "-fx-font-size:22px;" +
            "-fx-font-weight:bold;" +
            "-fx-text-fill:#2c3e50;");

        Region sp0 = new Region();
        HBox.setHgrow(sp0, Priority.ALWAYS);

        lastRefreshLbl = new Label();
        lastRefreshLbl.setStyle("-fx-font-size:11px;-fx-text-fill:#aaa;");
        stampRefresh();

        header.getChildren().addAll(title, sp0, lastRefreshLbl);

        // Date filter bar
        HBox filter = new HBox(12);
        filter.setAlignment(Pos.CENTER_LEFT);
        filter.setPadding(new Insets(12, 18, 12, 18));
        filter.setStyle(
            "-fx-background-color:white;" +
            "-fx-background-radius:8;" +
            "-fx-effect:dropshadow(gaussian,rgba(0,0,0,.06),6,0,0,2);");

        Label fromLbl  = filterLabel("From:");
        DatePicker fromDate = makeDatePicker();
        Label toLbl    = filterLabel("To:");
        DatePicker toDate   = makeDatePicker();

        Button applyBtn = actionBtn("Apply",   "#2255A4");
        Button refBtn   = actionBtn("Refresh", "#6c757d");

        applyBtn.setOnAction(e -> {
            refreshStats();
            showInfo("Filter Applied", "Showing updated data.");
        });
        refBtn.setOnAction(e -> refreshStats());

        filter.getChildren().addAll(
            fromLbl, fromDate, toLbl, toDate, applyBtn, refBtn);

        // Stat cards with live labels
        totalBookingsLbl = bigNum(String.valueOf(bookCtrl.getTotalBookings()));
        totalRevenueLbl  = bigNum("Rs." + (int) bookCtrl.getTotalRevenue());
        Label perfLbl    = bigNum("Excellent");

        HBox statsRow = new HBox(15);
        VBox s1 = sCard(totalBookingsLbl, "Total Bookings",    "#2255A4");
        VBox s2 = sCard(totalRevenueLbl,  "Total Revenue",     "#28a745");
        VBox s3 = sCard(perfLbl,          "Driver Performance","#17a2b8");
        HBox.setHgrow(s1, Priority.ALWAYS);
        HBox.setHgrow(s2, Priority.ALWAYS);
        HBox.setHgrow(s3, Priority.ALWAYS);
        statsRow.getChildren().addAll(s1, s2, s3);

        // Driver performance table
        VBox tableCard = new VBox(12);
        tableCard.setStyle(
            "-fx-background-color:white;" +
            "-fx-background-radius:8;" +
            "-fx-padding:20;" +
            "-fx-effect:dropshadow(gaussian,rgba(0,0,0,.07),8,0,0,2);");

        Label tTitle = new Label("Driver Performance");
        tTitle.setStyle(
            "-fx-font-size:15px;" +
            "-fx-font-weight:bold;" +
            "-fx-text-fill:#2c3e50;");

        driverTable = new TableView<>();
        driverTable.setStyle(
            "-fx-background-color:white;" +
            "-fx-border-color:#dee2e6;" +
            "-fx-border-radius:8;" +
            "-fx-border-width:1;");
        driverTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        driverTable.setPrefHeight(220);

        TableColumn<Driver, String> nameCol = new TableColumn<>("Driver Name");
        nameCol.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getName()));

        TableColumn<Driver, String> ridesCol = new TableColumn<>("Rides Completed");
        ridesCol.setCellValueFactory(d ->
            new SimpleStringProperty(
                String.valueOf(d.getValue().getRidesCompleted())));

        TableColumn<Driver, String> earnCol = new TableColumn<>("Earnings (Rs.)");
        earnCol.setCellValueFactory(d ->
            new SimpleStringProperty(
                "Rs." + (int) d.getValue().getEarnings()));

        TableColumn<Driver, String> ratingCol = new TableColumn<>("Ratings");
        ratingCol.setCellValueFactory(d ->
            new SimpleStringProperty(
                String.valueOf(d.getValue().getRating())));
        ratingCol.setCellFactory(col -> new TableCell<Driver, String>() {
            @Override
            protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || s == null) { setText(null); return; }
                setText(s + " *");
                try {
                    double val = Double.parseDouble(s);
                    if      (val >= 4.7) setStyle("-fx-text-fill:#28a745;-fx-font-weight:bold;");
                    else if (val >= 4.4) setStyle("-fx-text-fill:#e67e22;-fx-font-weight:bold;");
                    else                 setStyle("-fx-text-fill:#dc3545;-fx-font-weight:bold;");
                } catch (NumberFormatException ignored) {}
            }
        });

        TableColumn<Driver, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(d ->
            new SimpleStringProperty(d.getValue().getStatus()));
        statusCol.setCellFactory(col -> new TableCell<Driver, String>() {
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

        driverTable.getColumns().addAll(
            nameCol, ridesCol, earnCol, ratingCol, statusCol);
        driverTable.setItems(
            FXCollections.observableArrayList(drvCtrl.getAllDrivers()));

        tableCard.getChildren().addAll(tTitle, new Separator(), driverTable);

        // Export buttons
        HBox exportRow = new HBox(12);
        exportRow.setAlignment(Pos.CENTER_RIGHT);

        Button printBtn = actionBtn("Print Report", "#6c757d");
        Button csvBtn   = actionBtn("Export CSV",   "#28a745");

        printBtn.setOnAction(e ->
            showInfo("Print", "Sending to printer..."));
        csvBtn.setOnAction(e -> exportCSV());

        exportRow.getChildren().addAll(printBtn, csvBtn);

        root.getChildren().addAll(
            header, filter, statsRow, tableCard, exportRow);

        // AUTO-REFRESH every 20 seconds
        autoRefresh = new Timeline(
            new KeyFrame(Duration.seconds(20), e -> refreshStats()));
        autoRefresh.setCycleCount(Timeline.INDEFINITE);
        autoRefresh.play();

        root.sceneProperty().addListener((obs, o, n) -> {
            if (n == null && autoRefresh != null) autoRefresh.stop();
        });

        return root;
    }

    private void refreshStats() {
        totalBookingsLbl.setText(
            String.valueOf(bookCtrl.getTotalBookings()));
        totalRevenueLbl.setText(
            "Rs." + (int) bookCtrl.getTotalRevenue());
        driverTable.setItems(
            FXCollections.observableArrayList(drvCtrl.getAllDrivers()));
        stampRefresh();
    }

    private void stampRefresh() {
        lastRefreshLbl.setText(
            "Updated " + LocalTime.now().format(
                DateTimeFormatter.ofPattern("HH:mm:ss")));
    }

    private void exportCSV() {
        StringBuilder sb = new StringBuilder();
        sb.append("Driver Name,Rides Completed,Earnings (Rs.),Rating,Status\n");
        for (Driver d : driverTable.getItems()) {
            sb.append(d.getName()).append(",")
              .append(d.getRidesCompleted()).append(",")
              .append((int) d.getEarnings()).append(",")
              .append(d.getRating()).append(",")
              .append(d.getStatus()).append("\n");
        }
        try {
            Path path = Paths.get(
                System.getProperty("user.home"), "taxi_report.csv");
            Files.writeString(path, sb.toString());
            showInfo("Export CSV",
                "Exported successfully to:\n" + path.toAbsolutePath());
        } catch (IOException e) {
            showInfo("Export CSV", "Export failed: " + e.getMessage());
        }
    }

    // ── helpers ───────────────────────────────────────────────────────────────
    private VBox sCard(Label numLbl, String label, String color) {
        VBox c = new VBox(6);
        c.setAlignment(Pos.CENTER);
        c.setPadding(new Insets(20, 25, 20, 25));
        c.setStyle(
            "-fx-background-color:" + color + ";" +
            "-fx-background-radius:8;" +
            "-fx-effect:dropshadow(gaussian,rgba(0,0,0,.18),10,0,0,3);");
        Label l = new Label(label);
        l.setStyle("-fx-font-size:12px;-fx-text-fill:rgba(255,255,255,.9);");
        c.getChildren().addAll(numLbl, l);
        return c;
    }

    private Label bigNum(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size:22px;-fx-font-weight:bold;-fx-text-fill:white;");
        return l;
    }

    private Label filterLabel(String text) {
        Label l = new Label(text);
        l.setStyle(
            "-fx-font-size:13px;" +
            "-fx-font-weight:bold;" +
            "-fx-text-fill:#495057;");
        return l;
    }

    private DatePicker makeDatePicker() {
        DatePicker dp = new DatePicker();
        dp.setPrefWidth(145);
        dp.setStyle("-fx-font-size:13px;");
        return dp;
    }

    private Button actionBtn(String text, String color) {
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
}