package com.emploi.ui.controllers;

import com.emploi.models.CV;
import com.emploi.models.Skill;
import com.emploi.services.CVService;
import com.emploi.services.GeminiAIService;
import com.emploi.utils.AlertUtil;
import com.emploi.utils.SessionManager;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

/**
 * Controller for AIView.fxml — AI-powered CV improvement, skill suggestions,
 * and interview question generation.
 */
public class AIController implements Initializable {

    // ── CV selection ──────────────────────────────────────────
    @FXML private ComboBox<CV>  cvSelector;
    @FXML private TextField     jobTitleField;

    // ── Output areas ──────────────────────────────────────────
    @FXML private TextArea      improvedSummaryArea;
    @FXML private TextArea      missingSkillsArea;
    @FXML private TextArea      interviewQuestionsArea;

    // ── Loading indicators ────────────────────────────────────
    @FXML private ProgressIndicator summaryProgress;
    @FXML private ProgressIndicator skillsProgress;
    @FXML private ProgressIndicator questionsProgress;

    @FXML private VBox aiRoot;

    private final CVService       cvService  = new CVService();
    private final GeminiAIService aiService  = new GeminiAIService();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        loadUserCVs();
        summaryProgress.setVisible(false);
        skillsProgress.setVisible(false);
        questionsProgress.setVisible(false);
    }

    private void loadUserCVs() {
        try {
            int userId = SessionManager.getInstance().getCurrentUser().getId();
            List<CV> cvs = cvService.getCVsForUser(userId);
            cvSelector.setItems(FXCollections.observableArrayList(cvs));
            if (!cvs.isEmpty()) cvSelector.setValue(cvs.get(0));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ── AI Actions ────────────────────────────────────────────

    /** Improves the selected CV's summary using Gemini. */
    @FXML
    public void handleImproveSummary() {
        CV cv = cvSelector.getValue();
        if (cv == null) { AlertUtil.showWarning("CV requis", "Sélectionnez un CV."); return; }

        summaryProgress.setVisible(true);
        improvedSummaryArea.setText("Analyse en cours...");

        List<String> skillNames = cv.getSkills().stream()
            .map(Skill::getSkillName).collect(Collectors.toList());

        // Run AI call off the UI thread
        new Thread(() -> {
            String result = aiService.improveCVSummary(
                cv.getSummary() != null ? cv.getSummary() : "", skillNames);
            Platform.runLater(() -> {
                improvedSummaryArea.setText(result);
                summaryProgress.setVisible(false);
            });
        }).start();
    }

    /** Suggests missing skills based on the job title and current skills. */
    @FXML
    public void handleSuggestSkills() {
        CV cv = cvSelector.getValue();
        if (cv == null) { AlertUtil.showWarning("CV requis", "Sélectionnez un CV."); return; }

        String jobTitle = jobTitleField.getText().trim();
        if (jobTitle.isEmpty()) jobTitle = "Développeur Logiciel";

        skillsProgress.setVisible(true);
        missingSkillsArea.setText("Analyse en cours...");

        final String finalJobTitle = jobTitle;
        List<String> skillNames = cv.getSkills().stream()
            .map(Skill::getSkillName).collect(Collectors.toList());

        new Thread(() -> {
            String result = aiService.suggestMissingSkills(skillNames, finalJobTitle);
            Platform.runLater(() -> {
                missingSkillsArea.setText(result);
                skillsProgress.setVisible(false);
            });
        }).start();
    }

    /** Generates interview questions for the given job title and CV. */
    @FXML
    public void handleGenerateQuestions() {
        CV cv = cvSelector.getValue();
        if (cv == null) { AlertUtil.showWarning("CV requis", "Sélectionnez un CV."); return; }

        String jobTitle = jobTitleField.getText().trim();
        if (jobTitle.isEmpty()) jobTitle = "Développeur Logiciel";

        questionsProgress.setVisible(true);
        interviewQuestionsArea.setText("Génération en cours...");

        final String finalJobTitle = jobTitle;
        List<String> skillNames = cv.getSkills().stream()
            .map(Skill::getSkillName).collect(Collectors.toList());

        new Thread(() -> {
            String result = aiService.generateInterviewQuestions(finalJobTitle, skillNames);
            Platform.runLater(() -> {
                interviewQuestionsArea.setText(result);
                questionsProgress.setVisible(false);
            });
        }).start();
    }

    /** Applies the improved summary back to the CV in the database. */
    @FXML
    public void handleApplyImprovedSummary() {
        CV cv = cvSelector.getValue();
        if (cv == null) { AlertUtil.showWarning("CV requis", "Sélectionnez un CV."); return; }
        String improved = improvedSummaryArea.getText();
        if (improved.isBlank()) { AlertUtil.showWarning("Vide", "Générez d'abord un résumé amélioré."); return; }

        if (!AlertUtil.showConfirm("Appliquer", "Remplacer le résumé actuel par la version améliorée ?")) return;

        try {
            cv.setSummary(improved);
            cvService.updateCV(cv, cv.getSkills());
            AlertUtil.showInfo("Succès", "Résumé mis à jour dans votre CV !");
        } catch (Exception e) {
            AlertUtil.showError("Erreur", e.getMessage());
        }
    }
}
