package com.emploi.ui.controllers;

import com.emploi.models.User;
import com.emploi.services.UserService;
import com.emploi.utils.AlertUtil;
import com.emploi.utils.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller for ProfileView.fxml — edit user profile and change password.
 */
public class ProfileController implements Initializable {

    @FXML private TextField  fullNameField;
    @FXML private TextField  emailField;
    @FXML private TextField  phoneField;
    @FXML private TextField  addressField;
    @FXML private Label      usernameLabel;

    @FXML private PasswordField currentPasswordField;
    @FXML private PasswordField newPasswordField;
    @FXML private PasswordField confirmPasswordField;

    private final UserService userService = new UserService();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        User user = SessionManager.getInstance().getCurrentUser();
        if (user != null) {
            usernameLabel.setText("@" + user.getUsername());
            fullNameField.setText(user.getFullName() != null ? user.getFullName() : "");
            emailField.setText(user.getEmail() != null ? user.getEmail() : "");
            phoneField.setText(user.getPhone() != null ? user.getPhone() : "");
            addressField.setText(user.getAddress() != null ? user.getAddress() : "");
        }
    }

    @FXML
    public void handleSaveProfile() {
        User user = SessionManager.getInstance().getCurrentUser();
        user.setFullName(fullNameField.getText().trim());
        user.setEmail(emailField.getText().trim());
        user.setPhone(phoneField.getText().trim());
        user.setAddress(addressField.getText().trim());

        try {
            userService.updateProfile(user);
            AlertUtil.showInfo("Profil mis à jour", "Vos informations ont été sauvegardées.");
        } catch (Exception e) {
            AlertUtil.showError("Erreur", e.getMessage());
        }
    }

    @FXML
    public void handleChangePassword() {
        String current = currentPasswordField.getText();
        String newPwd  = newPasswordField.getText();
        String confirm = confirmPasswordField.getText();

        if (!newPwd.equals(confirm)) {
            AlertUtil.showWarning("Erreur", "Les nouveaux mots de passe ne correspondent pas.");
            return;
        }

        try {
            User user = SessionManager.getInstance().getCurrentUser();
            userService.changePassword(user, current, newPwd);
            AlertUtil.showInfo("Succès", "Mot de passe modifié.");
            currentPasswordField.clear(); newPasswordField.clear(); confirmPasswordField.clear();
        } catch (Exception e) {
            AlertUtil.showError("Erreur", e.getMessage());
        }
    }
}
