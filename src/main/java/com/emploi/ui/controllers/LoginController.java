package com.emploi.ui.controllers;

import com.emploi.main.MainApp;
import com.emploi.models.User;
import com.emploi.services.UserService;
import com.emploi.utils.AlertUtil;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

/**
 * Controller for Login.fxml
 * Handles both login and registration forms.
 */
public class LoginController {

    // ── Login fields ──────────────────────────────────────────
    @FXML private TextField loginUsernameField;
    @FXML private PasswordField loginPasswordField;
    @FXML private Label loginErrorLabel;

    // ── Register fields ───────────────────────────────────────
    @FXML private TextField regUsernameField;
    @FXML private TextField regEmailField;
    @FXML private PasswordField regPasswordField;
    @FXML private PasswordField regConfirmPasswordField;
    @FXML private TextField regFullNameField;
    @FXML private Label regErrorLabel;

    // ── Tab panes ─────────────────────────────────────────────
    @FXML private VBox loginPane;
    @FXML private VBox registerPane;
    @FXML private TabPane tabPane;

    private final UserService userService = new UserService();

    // ── Login ─────────────────────────────────────────────────

    @FXML
    public void handleLogin(ActionEvent event) {
        String username = loginUsernameField.getText().trim();
        String password = loginPasswordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            loginErrorLabel.setText("Veuillez remplir tous les champs.");
            return;
        }

        try {
            userService.login(username, password);
            loginErrorLabel.setText("");
            MainApp.showDashboard();
        } catch (IllegalArgumentException e) {
            loginErrorLabel.setText(e.getMessage());
        } catch (Exception e) {
            loginErrorLabel.setText("Erreur de connexion: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ── Register ──────────────────────────────────────────────

    @FXML
    public void handleRegister(ActionEvent event) {
        String username  = regUsernameField.getText().trim();
        String email     = regEmailField.getText().trim();
        String password  = regPasswordField.getText();
        String confirm   = regConfirmPasswordField.getText();
        String fullName  = regFullNameField.getText().trim();

        // Basic client-side validation
        if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            regErrorLabel.setText("Veuillez remplir tous les champs obligatoires.");
            return;
        }
        if (!password.equals(confirm)) {
            regErrorLabel.setText("Les mots de passe ne correspondent pas.");
            return;
        }

        try {
            User user = userService.register(username, email, password, fullName);
            AlertUtil.showInfo("Inscription réussie",
                "Bienvenue " + user.getUsername() + " ! Vous pouvez maintenant vous connecter.");
            regErrorLabel.setText("");
            clearRegisterForm();
            // Switch to login tab
            tabPane.getSelectionModel().select(0);
        } catch (IllegalArgumentException e) {
            regErrorLabel.setText(e.getMessage());
        } catch (Exception e) {
            regErrorLabel.setText("Erreur lors de l'inscription: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ── Helpers ───────────────────────────────────────────────

    private void clearRegisterForm() {
        regUsernameField.clear();
        regEmailField.clear();
        regPasswordField.clear();
        regConfirmPasswordField.clear();
        regFullNameField.clear();
    }
}
