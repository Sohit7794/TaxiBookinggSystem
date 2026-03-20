package application;

import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import model.DatabaseConnection;
import view.LoginView;

public class Main extends Application {

    public static Stage primaryStage;

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        primaryStage.setTitle(
            "Taxi Booking Management System");
        primaryStage.setResizable(false);

        LoginView loginView =
            new LoginView(primaryStage);

        Scene scene = new Scene(
            loginView.getView(), 920, 630);
        scene.getStylesheets().add(
            getClass().getResource(
                "/application/application.css")
            .toExternalForm());

        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void navigateTo(
            Parent root,
            double width,
            double height) {
        Scene scene = new Scene(
            root, width, height);
        scene.getStylesheets().add(
            Main.class.getResource(
                "/application/application.css")
            .toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
    }

    @Override
    public void stop() {
        DatabaseConnection.close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}