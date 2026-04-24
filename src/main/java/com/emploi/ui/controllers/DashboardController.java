package com.emploi.ui.controllers;

import com.emploi.main.MainApp;
import com.emploi.models.User;
import com.emploi.utils.AlertUtil;
import com.emploi.utils.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * Dashboard controller with role-based navigation.
 *
 * ADMIN     → all menus + admin panel + CV + AI chat
 * RECRUTEUR → offers, applications (received), profile. NO CV, NO AI chat
 * CANDIDAT  → CV, offers (no delete), applications (read-only), AI tools + chat
 */
public class DashboardController implements Initializable {

    @FXML private StackPane contentArea;
    @FXML private Label     userNameLabel;
    @FXML private Label     userEmailLabel;
    @FXML private Label     userRoleLabel;
    @FXML private Button    adminMenuBtn;
    @FXML private Button    cvMenuBtn;
    @FXML private Button    aiMenuBtn;
    @FXML private Button    aiChatMenuBtn;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        User user = SessionManager.getInstance().getCurrentUser();
        if (user == null) return;

        String name = (user.getFullName() != null && !user.getFullName().isBlank())
            ? user.getFullName() : user.getUsername();
        userNameLabel.setText(name);
        userEmailLabel.setText(user.getEmail());

        String role = user.getRole() != null ? user.getRole() : "CANDIDAT";
        userRoleLabel.setText(role);

        switch (role) {
            case "ADMIN" -> {
                userRoleLabel.setStyle(
                    "-fx-text-fill: #f59e0b; -fx-font-size: 10px; -fx-font-weight: bold;" +
                    "-fx-background-color: rgba(245,158,11,0.15); -fx-padding: 2 8; -fx-background-radius: 10;");
                adminMenuBtn.setVisible(true);  adminMenuBtn.setManaged(true);
                cvMenuBtn.setVisible(true);     cvMenuBtn.setManaged(true);
                aiMenuBtn.setVisible(true);     aiMenuBtn.setManaged(true);
                aiChatMenuBtn.setVisible(true); aiChatMenuBtn.setManaged(true);
            }
            case "RECRUTEUR" -> {
                userRoleLabel.setStyle(
                    "-fx-text-fill: #06b6d4; -fx-font-size: 10px; -fx-font-weight: bold;" +
                    "-fx-background-color: rgba(6,182,212,0.15); -fx-padding: 2 8; -fx-background-radius: 10;");
                adminMenuBtn.setVisible(false);  adminMenuBtn.setManaged(false);
                cvMenuBtn.setVisible(false);     cvMenuBtn.setManaged(false);
                aiMenuBtn.setVisible(false);     aiMenuBtn.setManaged(false);
                aiChatMenuBtn.setVisible(false); aiChatMenuBtn.setManaged(false);
                // Load job offers by default for recruiters
                loadView("/fxml/JobOffersView.fxml");
                return;
            }
            default -> { // CANDIDAT
                userRoleLabel.setStyle(
                    "-fx-text-fill: #10b981; -fx-font-size: 10px; -fx-font-weight: bold;" +
                    "-fx-background-color: rgba(16,185,129,0.15); -fx-padding: 2 8; -fx-background-radius: 10;");
                adminMenuBtn.setVisible(false);  adminMenuBtn.setManaged(false);
                cvMenuBtn.setVisible(true);      cvMenuBtn.setManaged(true);
                aiMenuBtn.setVisible(true);      aiMenuBtn.setManaged(true);
                aiChatMenuBtn.setVisible(true);  aiChatMenuBtn.setManaged(true);
            }
        }
        loadView("/fxml/CVView.fxml");
    }

    // ── Navigation ────────────────────────────────────────────

    @FXML public void showCVView()            { loadView("/fxml/CVView.fxml"); }
    @FXML public void showJobOffersView()     { loadView("/fxml/JobOffersView.fxml"); }
    @FXML public void showApplicationsView()  { loadView("/fxml/ApplicationsView.fxml"); }
    @FXML public void showProfileView()       { loadView("/fxml/ProfileView.fxml"); }
    @FXML public void showAIView()            { loadView("/fxml/AIView.fxml"); }
    @FXML public void showAIChatView()        { loadView("/fxml/AIChatView.fxml"); }

    @FXML
    public void showAdminView() {
        User user = SessionManager.getInstance().getCurrentUser();
        if (user == null || !"ADMIN".equals(user.getRole())) {
            AlertUtil.showError("Acces refuse", "Droits administrateur requis.");
            return;
        }
        loadView("/fxml/AdminView.fxml");
    }

    @FXML
    public void handleLogout() {
        if (AlertUtil.showConfirm("Deconnexion", "Voulez-vous vous deconnecter ?")) {
            SessionManager.getInstance().logout();
            try { MainApp.showLoginScreen(); }
            catch (IOException e) { e.printStackTrace(); }
        }
    }

    private void loadView(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Node view = loader.load();
            contentArea.getChildren().setAll(view);
        } catch (IOException e) {
            AlertUtil.showError("Erreur", "Impossible de charger: " + fxmlPath);
            e.printStackTrace();
        }
    }
}
