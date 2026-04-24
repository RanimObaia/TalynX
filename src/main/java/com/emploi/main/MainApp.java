package com.emploi.main;

import com.emploi.utils.DatabaseConnection;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * JavaFX application entry point.
 * Loads the Login screen on startup.
 */
public class MainApp extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws IOException {
        primaryStage = stage;
        primaryStage.setTitle("TalynX — Plateforme Intelligente de Carrière");
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(650);

        showLoginScreen();
        primaryStage.show();
    }

    /** Navigates to the Login / Register screen. */
    public static void showLoginScreen() throws IOException {
        Parent root = loadFXML("/fxml/Login.fxml");
        Scene scene = new Scene(root, 900, 660);
        scene.getStylesheets().add(MainApp.class.getResource("/css/style.css").toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.setTitle("Connexion — TalynX");
    }

    /** Navigates to the main Dashboard. */
    public static void showDashboard() throws IOException {
        Parent root = loadFXML("/fxml/Dashboard.fxml");
        Scene scene = new Scene(root, 1100, 720);
        scene.getStylesheets().add(MainApp.class.getResource("/css/style.css").toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.setTitle("Tableau de bord — TalynX");
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    private static Parent loadFXML(String path) throws IOException {
        FXMLLoader loader = new FXMLLoader(MainApp.class.getResource(path));
        return loader.load();
    }

    @Override
    public void stop() {
        DatabaseConnection.close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
