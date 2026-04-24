package com.emploi.ui.controllers;

import com.emploi.models.Application;
import com.emploi.models.User;
import com.emploi.services.ApplicationService;
import com.emploi.utils.AlertUtil;
import com.emploi.utils.SessionManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller for ApplicationsView.fxml — role-aware candidature tracking.
 *
 * CANDIDAT  → sees own applications, status is READ-ONLY
 * RECRUTEUR → sees applications on their offers, CAN change status
 * ADMIN     → sees all applications, CAN change status
 */
public class ApplicationsController implements Initializable {

    @FXML private TableView<Application>            appsTable;
    @FXML private TableColumn<Application,String>   colAppJob;
    @FXML private TableColumn<Application,String>   colAppCompany;
    @FXML private TableColumn<Application,String>   colAppCV;
    @FXML private TableColumn<Application,String>   colAppStatus;
    @FXML private TableColumn<Application,String>   colAppDate;

    @FXML private ComboBox<String>  statusCombo;
    @FXML private Label             detailLabel;
    @FXML private Label             roleInfoLabel;
    @FXML private HBox              statusActionBox;   // hidden for CANDIDAT

    private final ApplicationService appService = new ApplicationService();
    private final ObservableList<Application> appList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colAppJob.setCellValueFactory(new PropertyValueFactory<>("jobTitle"));
        colAppCompany.setCellValueFactory(new PropertyValueFactory<>("company"));
        colAppCV.setCellValueFactory(new PropertyValueFactory<>("cvTitle"));
        colAppStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colAppDate.setCellValueFactory(data -> {
            Application a = data.getValue();
            String date = a.getAppliedAt() != null
                ? a.getAppliedAt().toLocalDate().toString() : "-";
            return new javafx.beans.property.SimpleStringProperty(date);
        });

        appsTable.setItems(appList);

        statusCombo.setItems(FXCollections.observableArrayList(
            "En attente","Envoye","Entretien","Accepte","Refuse"));

        appsTable.getSelectionModel().selectedItemProperty().addListener(
            (obs, old, sel) -> {
                if (sel != null) {
                    statusCombo.setValue(sel.getStatus());
                    detailLabel.setText(sel.getNotes() != null && !sel.getNotes().isBlank()
                        ? sel.getNotes() : "Aucune note.");
                }
            });

        // Role-based UI setup
        configureForRole();
        loadApplications();
    }

    private void configureForRole() {
        User user = SessionManager.getInstance().getCurrentUser();
        String role = user.getRole() != null ? user.getRole() : "CANDIDAT";

        switch (role) {
            case "ADMIN":
                roleInfoLabel.setText("Vue ADMIN - Toutes les candidatures");
                roleInfoLabel.setStyle("-fx-text-fill: #f59e0b; -fx-font-weight: bold; -fx-font-size: 11px;");
                statusActionBox.setVisible(true);
                statusActionBox.setManaged(true);
                break;
            case "RECRUTEUR":
                roleInfoLabel.setText("Vue RECRUTEUR - Candidatures recues sur vos offres");
                roleInfoLabel.setStyle("-fx-text-fill: #06b6d4; -fx-font-weight: bold; -fx-font-size: 11px;");
                statusActionBox.setVisible(true);
                statusActionBox.setManaged(true);
                break;
            default: // CANDIDAT
                roleInfoLabel.setText("Vue CANDIDAT - Vos candidatures (statut en lecture seule)");
                roleInfoLabel.setStyle("-fx-text-fill: #10b981; -fx-font-weight: bold; -fx-font-size: 11px;");
                statusActionBox.setVisible(false);
                statusActionBox.setManaged(false);
                break;
        }
    }

    private void loadApplications() {
        try {
            appList.setAll(appService.getApplicationsForCurrentUser());
        } catch (Exception e) {
            AlertUtil.showError("Erreur", e.getMessage());
        }
    }

    @FXML
    public void handleUpdateStatus() {
        Application app = appsTable.getSelectionModel().getSelectedItem();
        if (app == null) { AlertUtil.showWarning("Selection", "Selectionnez une candidature."); return; }
        try {
            appService.updateStatus(app.getId(), statusCombo.getValue());
            app.setStatus(statusCombo.getValue());
            appsTable.refresh();
            AlertUtil.showInfo("Statut mis a jour", "Statut : " + statusCombo.getValue());
        } catch (IllegalStateException e) {
            AlertUtil.showError("Acces refuse", e.getMessage());
        } catch (Exception e) {
            AlertUtil.showError("Erreur", e.getMessage());
        }
    }

    @FXML
    public void handleDeleteApplication() {
        Application app = appsTable.getSelectionModel().getSelectedItem();
        if (app == null) { AlertUtil.showWarning("Selection", "Selectionnez une candidature."); return; }
        if (!AlertUtil.showConfirm("Supprimer", "Supprimer cette candidature ?")) return;
        try {
            appService.deleteApplication(app.getId());
            loadApplications();
        } catch (Exception e) {
            AlertUtil.showError("Erreur", e.getMessage());
        }
    }

    @FXML public void handleRefresh() { loadApplications(); }
}
