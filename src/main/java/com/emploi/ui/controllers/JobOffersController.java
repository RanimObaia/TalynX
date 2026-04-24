package com.emploi.ui.controllers;

import com.emploi.models.CV;
import com.emploi.models.JobOffer;
import com.emploi.models.User;
import com.emploi.services.ApplicationService;
import com.emploi.services.CVService;
import com.emploi.services.JobOfferService;
import com.emploi.utils.AlertUtil;
import com.emploi.utils.SessionManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controller for JobOffersView.fxml — browse and post job offers, apply with a CV.
 */
public class JobOffersController implements Initializable {

    // ── Table ─────────────────────────────────────────────────
    @FXML private TableView<JobOffer>               offersTable;
    @FXML private TableColumn<JobOffer,String>      colTitle;
    @FXML private TableColumn<JobOffer,String>      colCompany;
    @FXML private TableColumn<JobOffer,String>      colLocation;
    @FXML private TableColumn<JobOffer,String>      colContract;

    // ── Detail panel ──────────────────────────────────────────
    @FXML private Label      detailTitle;
    @FXML private Label      detailCompany;
    @FXML private Label      detailLocation;
    @FXML private Label      detailContract;
    @FXML private Label      detailSalary;
    @FXML private TextArea   detailDescription;
    @FXML private TextArea   detailRequiredSkills;

    // ── Apply panel ───────────────────────────────────────────
    @FXML private ComboBox<CV> cvComboBox;
    @FXML private TextArea     applyNotesArea;

    // ── Add offer form ────────────────────────────────────────
    @FXML private TextField  newTitleField;
    @FXML private TextField  newCompanyField;
    @FXML private TextField  newLocationField;
    @FXML private TextArea   newDescriptionArea;
    @FXML private TextArea   newRequiredSkillsArea;
    @FXML private TextField  newSalaryField;
    @FXML private ComboBox<String> newContractCombo;

    // ── Search ────────────────────────────────────────────────
    @FXML private TextField searchField;

    // ── Role-restricted controls ──────────────────────────────
    @FXML private Button deleteOfferBtn;
    @FXML private VBox   addOfferPanel;

    private final JobOfferService    jobOfferService    = new JobOfferService();
    private final ApplicationService applicationService = new ApplicationService();
    private final CVService          cvService          = new CVService();

    private final ObservableList<JobOffer> offersList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        colCompany.setCellValueFactory(new PropertyValueFactory<>("company"));
        colLocation.setCellValueFactory(new PropertyValueFactory<>("location"));
        colContract.setCellValueFactory(new PropertyValueFactory<>("contractType"));

        offersTable.setItems(offersList);

        offersTable.getSelectionModel().selectedItemProperty().addListener(
            (obs, old, selected) -> { if (selected != null) showOfferDetails(selected); });

        newContractCombo.setItems(FXCollections.observableArrayList(
            "CDI","CDD","Stage","Freelance","Alternance"));
        newContractCombo.setValue("CDI");

        loadOffers();
        loadUserCVs();
        configureForRole();
    }

    private void configureForRole() {
        User user = SessionManager.getInstance().getCurrentUser();
        String role = user != null && user.getRole() != null ? user.getRole() : "CANDIDAT";
        boolean canManage = "ADMIN".equals(role) || "RECRUTEUR".equals(role);
        if (deleteOfferBtn != null) {
            deleteOfferBtn.setVisible(canManage);
            deleteOfferBtn.setManaged(canManage);
        }
        if (addOfferPanel != null) {
            addOfferPanel.setVisible(canManage);
            addOfferPanel.setManaged(canManage);
        }
    }

    // ── Load ──────────────────────────────────────────────────

    private void loadOffers() {
        try {
            offersList.setAll(jobOfferService.getAllOffers());
        } catch (Exception e) {
            AlertUtil.showError("Erreur", e.getMessage());
        }
    }

    private void loadUserCVs() {
        try {
            int userId = SessionManager.getInstance().getCurrentUser().getId();
            List<CV> cvs = cvService.getCVsForUser(userId);
            cvComboBox.setItems(FXCollections.observableArrayList(cvs));
            if (!cvs.isEmpty()) cvComboBox.setValue(cvs.get(0));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ── Search ────────────────────────────────────────────────

    @FXML
    public void handleSearch() {
        String kw = searchField.getText().trim();
        try {
            offersList.setAll(jobOfferService.searchOffers(kw));
        } catch (Exception e) {
            AlertUtil.showError("Erreur", e.getMessage());
        }
    }

    // ── Detail ────────────────────────────────────────────────

    private void showOfferDetails(JobOffer offer) {
        detailTitle.setText(offer.getTitle());
        detailCompany.setText(offer.getCompany());
        detailLocation.setText(offer.getLocation() != null ? offer.getLocation() : "—");
        detailContract.setText(offer.getContractType());
        detailSalary.setText(offer.getSalaryRange() != null ? offer.getSalaryRange() : "Non précisé");
        detailDescription.setText(offer.getDescription() != null ? offer.getDescription() : "");
        detailRequiredSkills.setText(offer.getRequiredSkills() != null ? offer.getRequiredSkills() : "");
    }

    // ── Apply ─────────────────────────────────────────────────

    @FXML
    public void handleApply() {
        JobOffer offer = offersTable.getSelectionModel().getSelectedItem();
        CV cv = cvComboBox.getValue();

        if (offer == null) { AlertUtil.showWarning("Sélection", "Veuillez sélectionner une offre."); return; }
        if (cv == null)    { AlertUtil.showWarning("CV manquant", "Veuillez sélectionner un CV."); return; }

        try {
            int userId = SessionManager.getInstance().getCurrentUser().getId();
            applicationService.apply(userId, cv.getId(), offer.getId(), applyNotesArea.getText().trim());
            AlertUtil.showInfo("Candidature envoyée",
                "Votre candidature pour \"" + offer.getTitle() + "\" a été enregistrée !");
            applyNotesArea.clear();
        } catch (Exception e) {
            AlertUtil.showError("Erreur", "Candidature déjà soumise ou erreur: " + e.getMessage());
        }
    }

    // ── Add offer ─────────────────────────────────────────────

    @FXML
    public void handleAddOffer() {
        if (newTitleField.getText().isBlank() || newCompanyField.getText().isBlank()) {
            AlertUtil.showWarning("Champs manquants", "Titre et entreprise sont obligatoires.");
            return;
        }
        try {
            int userId = SessionManager.getInstance().getCurrentUser().getId();
            JobOffer offer = new JobOffer();
            offer.setTitle(newTitleField.getText().trim());
            offer.setCompany(newCompanyField.getText().trim());
            offer.setLocation(newLocationField.getText().trim());
            offer.setDescription(newDescriptionArea.getText().trim());
            offer.setRequiredSkills(newRequiredSkillsArea.getText().trim());
            offer.setSalaryRange(newSalaryField.getText().trim());
            offer.setContractType(newContractCombo.getValue());
            offer.setPostedBy(userId);

            jobOfferService.createOffer(offer);
            AlertUtil.showInfo("Succès", "Offre ajoutée avec succès !");
            clearAddForm();
            loadOffers();
        } catch (Exception e) {
            AlertUtil.showError("Erreur", e.getMessage());
        }
    }

    @FXML
    public void handleDeleteOffer() {
        JobOffer offer = offersTable.getSelectionModel().getSelectedItem();
        if (offer == null) { AlertUtil.showWarning("Sélection", "Sélectionnez une offre."); return; }
        if (!AlertUtil.showConfirm("Supprimer", "Supprimer cette offre ?")) return;
        try {
            jobOfferService.deleteOffer(offer.getId());
            loadOffers();
        } catch (Exception e) {
            AlertUtil.showError("Erreur", e.getMessage());
        }
    }

    private void clearAddForm() {
        newTitleField.clear(); newCompanyField.clear(); newLocationField.clear();
        newDescriptionArea.clear(); newRequiredSkillsArea.clear(); newSalaryField.clear();
        newContractCombo.setValue("CDI");
    }
}
