package com.emploi.ui.controllers;

import com.emploi.services.GeminiAIService;
import com.emploi.utils.SessionManager;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.TextAlignment;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

/**
 * AI Chat assistant controller.
 * Full conversational AI powered by Gemini.
 * Supports any question - career, CV, interviews, or general.
 */
public class AIChatController implements Initializable {

    @FXML private ScrollPane   chatScrollPane;
    @FXML private VBox         chatMessagesBox;
    @FXML private TextField    messageInput;
    @FXML private Button       sendButton;
    @FXML private ProgressIndicator typingIndicator;
    @FXML private Label        statusLabel;

    private final GeminiAIService aiService = new GeminiAIService();
    private final List<String> conversationHistory = new ArrayList<>();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        typingIndicator.setVisible(false);

        // Send on Enter key
        messageInput.setOnKeyPressed(e -> {
            if (e.getCode() == javafx.scene.input.KeyCode.ENTER) {
                handleSend();
            }
        });

        // Welcome message
        String userName = "";
        if (SessionManager.getInstance().getCurrentUser() != null) {
            String full = SessionManager.getInstance().getCurrentUser().getFullName();
            userName = (full != null && !full.isBlank()) ? full : 
                       SessionManager.getInstance().getCurrentUser().getUsername();
        }

        addBotMessage("Bonjour " + userName + " ! Je suis votre assistant IA TalynX. " +
            "Je peux vous aider avec :\n" +
            "• La redaction et l'amelioration de votre CV\n" +
            "• La preparation aux entretiens d'embauche\n" +
            "• Les conseils pour votre recherche d'emploi\n" +
            "• Les competences a developper\n" +
            "• Ou simplement discuter !\n\n" +
            "Comment puis-je vous aider aujourd'hui ?");
    }

    @FXML
    public void handleSend() {
        String message = messageInput.getText().trim();
        if (message.isEmpty()) return;

        // Add user message to UI
        addUserMessage(message);
        messageInput.clear();

        // Show typing indicator
        typingIndicator.setVisible(true);
        statusLabel.setText("L'assistant reflechit...");
        sendButton.setDisable(true);

        // Call AI in background thread
        new Thread(() -> {
            String response = aiService.chat(message, new ArrayList<>(conversationHistory));

            // Update history
            conversationHistory.add("Utilisateur: " + message);
            conversationHistory.add("Assistant: " + response);

            // Keep history manageable (last 10 exchanges)
            while (conversationHistory.size() > 20) {
                conversationHistory.remove(0);
            }

            Platform.runLater(() -> {
                typingIndicator.setVisible(false);
                statusLabel.setText("");
                sendButton.setDisable(false);
                addBotMessage(response);
                scrollToBottom();
            });
        }).start();
    }

    @FXML
    public void handleClearChat() {
        chatMessagesBox.getChildren().clear();
        conversationHistory.clear();
        addBotMessage("Conversation effacee. Comment puis-je vous aider ?");
    }

    // Quick prompt buttons
    @FXML public void promptCV()        { sendQuickPrompt("Comment ameliorer mon CV ?"); }
    @FXML public void promptEntretien() { sendQuickPrompt("Comment me preparer a un entretien d'embauche ?"); }
    @FXML public void promptCompetences(){ sendQuickPrompt("Quelles competences sont les plus demandees en 2024 ?"); }
    @FXML public void promptLettre()    { sendQuickPrompt("Comment rediger une bonne lettre de motivation ?"); }

    private void sendQuickPrompt(String prompt) {
        messageInput.setText(prompt);
        handleSend();
    }

    // ── Message bubble builders ───────────────────────────────

    private void addUserMessage(String text) {
        HBox container = new HBox();
        container.setAlignment(Pos.CENTER_RIGHT);
        container.setPadding(new Insets(4, 12, 4, 60));

        Label bubble = new Label(text);
        bubble.setWrapText(true);
        bubble.setMaxWidth(500);
        bubble.setPadding(new Insets(10, 14, 10, 14));
        bubble.setStyle(
            "-fx-background-color: #06b6d4;" +
            "-fx-text-fill: #080d14;" +
            "-fx-background-radius: 18 18 4 18;" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;"
        );

        container.getChildren().add(bubble);
        chatMessagesBox.getChildren().add(container);
        scrollToBottom();
    }

    private void addBotMessage(String text) {
        HBox container = new HBox(10);
        container.setAlignment(Pos.CENTER_LEFT);
        container.setPadding(new Insets(4, 60, 4, 12));

        // Bot avatar
        Label avatar = new Label("AI");
        avatar.setMinSize(36, 36);
        avatar.setMaxSize(36, 36);
        avatar.setAlignment(Pos.CENTER);
        avatar.setStyle(
            "-fx-background-color: rgba(6,182,212,0.15);" +
            "-fx-text-fill: #06b6d4;" +
            "-fx-background-radius: 50;" +
            "-fx-font-size: 10px;" +
            "-fx-font-weight: bold;" +
            "-fx-border-color: #0e3a4a;" +
            "-fx-border-width: 1;" +
            "-fx-border-radius: 50;"
        );

        Label bubble = new Label(text);
        bubble.setWrapText(true);
        bubble.setMaxWidth(520);
        bubble.setPadding(new Insets(10, 14, 10, 14));
        bubble.setStyle(
            "-fx-background-color: #111927;" +
            "-fx-text-fill: #e2e8f0;" +
            "-fx-background-radius: 18 18 18 4;" +
            "-fx-font-size: 13px;" +
            "-fx-border-color: #1e3050;" +
            "-fx-border-width: 1;" +
            "-fx-border-radius: 18 18 18 4;"
        );

        container.getChildren().addAll(avatar, bubble);
        chatMessagesBox.getChildren().add(container);
    }

    private void scrollToBottom() {
        Platform.runLater(() -> chatScrollPane.setVvalue(1.0));
    }
}
