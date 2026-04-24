package com.emploi.ui.controllers;

import com.emploi.models.User;
import com.emploi.services.AdminService;
import com.emploi.utils.AlertUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller for AdminView.fxml — accessible only to ADMIN role.
 * Displays platform statistics and manages users and their roles.
 */
public class AdminController implements Initializable {

    // ── Stat cards ────────────────────────────────────────────
    @FXML private Label statTotalUsers;
    @FXML private Label statCandidats;
    @FXML private Label statRecruteurs;
    @FXML private Label statTotalCVs;
    @FXML private Label statTotalOffers;
    @FXML private Label statTotalApps;
    @FXML private Label statAccepted;
    @FXML private Label statPending;

    // ── Users table ───────────────────────────────────────────
    @FXML private TableView<User>              usersTable;
    @FXML private TableColumn<User,Integer>    colUserId;
    @FXML private TableColumn<User,String>     colUsername;
    @FXML private TableColumn<User,String>     colFullName;
    @FXML private TableColumn<User,String>     colEmail;
    @FXML private TableColumn<User,String>     colRole;

    @FXML private ComboBox<String> roleCombo;

    private final AdminService adminService = new AdminService();
    private final ObservableList<User> userList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colUserId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colUsername.setCellValueFactory(new PropertyValueFactory<>("username"));
        colFullName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colRole.setCellValueFactory(new PropertyValueFactory<>("role"));

        // Color-code roles in table
        colRole.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String role, boolean empty) {
                super.updateItem(role, empty);
                if (empty || role == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(role);
                    switch (role) {
                        case "ADMIN"     -> setStyle("-fx-text-fill: #f59e0b; -fx-font-weight: bold;");
                        case "RECRUTEUR" -> setStyle("-fx-text-fill: #06b6d4; -fx-font-weight: bold;");
                        default          -> setStyle("-fx-text-fill: #10b981; -fx-font-weight: bold;");
                    }
                }
            }
        });

        usersTable.setItems(userList);

        roleCombo.setItems(FXCollections.observableArrayList("ADMIN","RECRUTEUR","CANDIDAT"));
        roleCombo.setValue("CANDIDAT");

        loadStats();
        loadUsers();
    }

    private void loadStats() {
        try {
            statTotalUsers.setText(String.valueOf(adminService.getTotalUsers()));
            statCandidats.setText(String.valueOf(adminService.getCandidats()));
            statRecruteurs.setText(String.valueOf(adminService.getRecruteurs()));
            statTotalCVs.setText(String.valueOf(adminService.getTotalCVs()));
            statTotalOffers.setText(String.valueOf(adminService.getTotalOffers()));
            statTotalApps.setText(String.valueOf(adminService.getTotalApplications()));
            statAccepted.setText(String.valueOf(adminService.getAccepted()));
            statPending.setText(String.valueOf(adminService.getPending()));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadUsers() {
        try {
            userList.setAll(adminService.getAllUsers());
        } catch (Exception e) {
            AlertUtil.showError("Erreur", e.getMessage());
        }
    }

    @FXML
    public void handleChangeRole() {
        User selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected == null) { AlertUtil.showWarning("Selection", "Selectionnez un utilisateur."); return; }
        String newRole = roleCombo.getValue();
        if (!AlertUtil.showConfirm("Changer le role",
            "Changer le role de " + selected.getUsername() + " en " + newRole + " ?")) return;
        try {
            adminService.changeUserRole(selected.getId(), newRole);
            AlertUtil.showInfo("Succes", "Role mis a jour !");
            loadUsers();
            loadStats();
        } catch (Exception e) {
            AlertUtil.showError("Erreur", e.getMessage());
        }
    }

    @FXML
    public void handleDeleteUser() {
        User selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected == null) { AlertUtil.showWarning("Selection", "Selectionnez un utilisateur."); return; }
        if (!AlertUtil.showConfirm("Supprimer",
            "Supprimer l'utilisateur " + selected.getUsername() + " ? Cette action est irreversible.")) return;
        try {
            adminService.deleteUser(selected.getId());
            AlertUtil.showInfo("Succes", "Utilisateur supprime.");
            loadUsers();
            loadStats();
        } catch (Exception e) {
            AlertUtil.showError("Erreur", e.getMessage());
        }
    }

    @FXML public void handleRefresh() { loadStats(); loadUsers(); }
}
