package com.emploi.ui.controllers;

import com.emploi.models.CV;
import com.emploi.models.Skill;
import com.emploi.models.User;
import com.emploi.services.CVService;
import com.emploi.services.PDFExportService;
import com.emploi.utils.AlertUtil;
import com.emploi.utils.SessionManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;

import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controller for CVView.fxml — manages the CV list and the CV editor form.
 */
public class CVController implements Initializable {

    // ── CV List ───────────────────────────────────────────────
    @FXML private TableView<CV>          cvTable;
    @FXML private TableColumn<CV,String> colCvTitle;
    @FXML private TableColumn<CV,String> colCvUpdated;

    // ── Editor form ───────────────────────────────────────────
    @FXML private TextField  cvTitleField;
    @FXML private TextArea   cvSummaryArea;
    @FXML private TextArea   cvEducationArea;
    @FXML private TextArea   cvExperienceArea;
    @FXML private TextArea   cvLanguagesArea;
    @FXML private TextArea   cvHobbiesArea;
    @FXML private Label      formTitleLabel;

    // ── Skills sub-panel ──────────────────────────────────────
    @FXML private ListView<Skill>  skillListView;
    @FXML private TextField        skillNameField;
    @FXML private ComboBox<String> skillLevelCombo;

    private final CVService          cvService  = new CVService();
    private final PDFExportService   pdfService = new PDFExportService();
    private final ObservableList<CV> cvList     = FXCollections.observableArrayList();
    private final ObservableList<Skill> skillList = FXCollections.observableArrayList();

    private CV selectedCV = null;   // null = creating new CV

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Configure table columns
        colCvTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        colCvUpdated.setCellValueFactory(data -> {
            CV cv = data.getValue();
            String date = cv.getUpdatedAt() != null
                ? cv.getUpdatedAt().toLocalDate().toString() : "—";
            return new javafx.beans.property.SimpleStringProperty(date);
        });
        cvTable.setItems(cvList);

        // Skill level options
        skillLevelCombo.setItems(FXCollections.observableArrayList(
            "Débutant", "Intermédiaire", "Avancé", "Expert"));
        skillLevelCombo.setValue("Intermédiaire");
        skillListView.setItems(skillList);

        // Selection listener — load CV into form
        cvTable.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldVal, newVal) -> { if (newVal != null) loadCVIntoForm(newVal); });

        loadCVList();
    }

    // ── CRUD ──────────────────────────────────────────────────

    @FXML
    public void handleNewCV() {
        selectedCV = null;
        formTitleLabel.setText("Nouveau CV");
        clearForm();
    }

    @FXML
    public void handleSaveCV() {
        if (cvTitleField.getText().isBlank()) {
            AlertUtil.showWarning("Champ manquant", "Le titre du CV est obligatoire.");
            return;
        }

        User user = SessionManager.getInstance().getCurrentUser();
        List<Skill> skills = new ArrayList<>(skillList);

        try {
            if (selectedCV == null) {
                // Create
                CV cv = new CV();
                cv.setUserId(user.getId());
                populateCVFromForm(cv);
                cvService.createCV(cv, skills);
                AlertUtil.showInfo("Succès", "CV créé avec succès !");
            } else {
                // Update
                populateCVFromForm(selectedCV);
                cvService.updateCV(selectedCV, skills);
                AlertUtil.showInfo("Succès", "CV mis à jour !");
            }
            loadCVList();
            clearForm();
        } catch (Exception e) {
            AlertUtil.showError("Erreur", e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void handleDeleteCV() {
        CV cv = cvTable.getSelectionModel().getSelectedItem();
        if (cv == null) { AlertUtil.showWarning("Sélection", "Veuillez sélectionner un CV."); return; }
        if (!AlertUtil.showConfirm("Supprimer", "Supprimer ce CV ?")) return;

        try {
            cvService.deleteCV(cv.getId());
            loadCVList();
            clearForm();
        } catch (Exception e) {
            AlertUtil.showError("Erreur", e.getMessage());
        }
    }

    @FXML
    public void handleExportPDF() {
        CV cv = cvTable.getSelectionModel().getSelectedItem();
        if (cv == null) { AlertUtil.showWarning("Sélection", "Veuillez sélectionner un CV à exporter."); return; }

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Enregistrer le CV en PDF");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF", "*.pdf"));
        chooser.setInitialFileName(cv.getTitle().replaceAll("[^a-zA-Z0-9]", "_") + ".pdf");
        File file = chooser.showSaveDialog(null);

        if (file != null) {
            try {
                // Ensure skills are loaded
                if (cv.getSkills().isEmpty()) {
                    cvService.getCVById(cv.getId()).ifPresent(loaded -> cv.setSkills(loaded.getSkills()));
                }
                User user = SessionManager.getInstance().getCurrentUser();
                pdfService.exportToPDF(cv, user, file.getAbsolutePath());
                AlertUtil.showInfo("Export PDF", "CV exporté avec succès :\n" + file.getAbsolutePath());
            } catch (Exception e) {
                AlertUtil.showError("Erreur PDF", e.getMessage());
                e.printStackTrace();
            }
        }
    }

    // ── Skills management ─────────────────────────────────────

    @FXML
    public void handleAddSkill() {
        String name  = skillNameField.getText().trim();
        String level = skillLevelCombo.getValue();
        if (name.isEmpty()) { AlertUtil.showWarning("Compétence", "Entrez le nom de la compétence."); return; }

        Skill skill = new Skill(0, 0, name, level);
        skillList.add(skill);
        skillNameField.clear();
    }

    @FXML
    public void handleRemoveSkill() {
        Skill selected = skillListView.getSelectionModel().getSelectedItem();
        if (selected != null) skillList.remove(selected);
    }

    // ── Helpers ───────────────────────────────────────────────

    private void loadCVList() {
        try {
            int userId = SessionManager.getInstance().getCurrentUser().getId();
            cvList.setAll(cvService.getCVsForUser(userId));
        } catch (Exception e) {
            AlertUtil.showError("Erreur", "Impossible de charger les CVs: " + e.getMessage());
        }
    }

    private void loadCVIntoForm(CV cv) {
        selectedCV = cv;
        formTitleLabel.setText("Modifier le CV");
        cvTitleField.setText(cv.getTitle() != null ? cv.getTitle() : "");
        cvSummaryArea.setText(cv.getSummary() != null ? cv.getSummary() : "");
        cvEducationArea.setText(cv.getEducation() != null ? cv.getEducation() : "");
        cvExperienceArea.setText(cv.getExperience() != null ? cv.getExperience() : "");
        cvLanguagesArea.setText(cv.getLanguages() != null ? cv.getLanguages() : "");
        cvHobbiesArea.setText(cv.getHobbies() != null ? cv.getHobbies() : "");
        skillList.setAll(cv.getSkills());
    }

    private void populateCVFromForm(CV cv) {
        cv.setTitle(cvTitleField.getText().trim());
        cv.setSummary(cvSummaryArea.getText().trim());
        cv.setEducation(cvEducationArea.getText().trim());
        cv.setExperience(cvExperienceArea.getText().trim());
        cv.setLanguages(cvLanguagesArea.getText().trim());
        cv.setHobbies(cvHobbiesArea.getText().trim());
    }

    private void clearForm() {
        selectedCV = null;
        formTitleLabel.setText("Nouveau CV");
        cvTitleField.clear();
        cvSummaryArea.clear();
        cvEducationArea.clear();
        cvExperienceArea.clear();
        cvLanguagesArea.clear();
        cvHobbiesArea.clear();
        skillList.clear();
        cvTable.getSelectionModel().clearSelection();
    }
}
