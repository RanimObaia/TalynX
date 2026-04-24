package com.emploi.services;

import com.google.gson.*;

import java.io.IOException;
import java.net.URI;
import java.net.http.*;
import java.util.List;


public class GeminiAIService {

    private static final String GEMINI_API_KEY = "AIzaSyCHGoXwwB8re834LV-ZLXGQ5mlDpjPwC94";

    private static final String API_URL =
        "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=";

    private final HttpClient httpClient = HttpClient.newBuilder()
        .connectTimeout(java.time.Duration.ofSeconds(30))
        .build();

    private final Gson gson = new Gson();

    // ── CV Summary Improvement ────────────────────────────────

    public String improveCVSummary(String currentSummary, List<String> skills) {
        String prompt =
            "Tu es un expert RH francophone. Reecris ce resume de CV de facon professionnelle, " +
            "percutante et optimisee pour les recruteurs. " +
            "Competences du candidat: " + String.join(", ", skills) + ". " +
            "Resume actuel: \"" + currentSummary + "\". " +
            "Reponds UNIQUEMENT avec le nouveau resume ameliore, sans introduction ni explication.";
        return callGemini(prompt);
    }

    // ── Missing Skills Suggestion ─────────────────────────────

    public String suggestMissingSkills(List<String> currentSkills, String jobTitle) {
        String prompt =
            "Tu es un expert en recrutement tech francophone. " +
            "Pour le poste de \"" + jobTitle + "\", quelles competences importantes manquent a ce candidat? " +
            "Competences actuelles: " + String.join(", ", currentSkills) + ". " +
            "Liste 5 competences manquantes avec une courte explication pour chacune. Reponds en francais.";
        return callGemini(prompt);
    }

    // ── Interview Questions ───────────────────────────────────

    public String generateInterviewQuestions(String jobTitle, List<String> skills) {
        String prompt =
            "Tu es un recruteur senior francophone. Genere 8 questions d'entretien pertinentes " +
            "pour le poste de \"" + jobTitle + "\". " +
            "Le candidat maitrise: " + String.join(", ", skills) + ". " +
            "Melange questions techniques, comportementales et de mise en situation. " +
            "Numérote chaque question. Reponds en francais.";
        return callGemini(prompt);
    }

    // ── General Chat (for AI Assistant) ──────────────────────

    /**
     * General-purpose chat method for the AI assistant chatbot.
     * Supports full conversation with system context about the platform.
     *
     * @param userMessage  the user's message
     * @param history      previous messages as alternating user/assistant lines
     * @return AI response text
     */
    public String chat(String userMessage, List<String> history) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Tu es un assistant IA integre dans TalynX, une plateforme de preparation a l'emploi. ")
              .append("Tu aides les utilisateurs avec: la preparation de CV, la recherche d'emploi, ")
              .append("la preparation aux entretiens, les competences professionnelles, et toute question generale. ")
              .append("Tu es sympathique, professionnel et tu reponds toujours en francais. ")
              .append("Voici l'historique de la conversation:\n\n");

        // Add conversation history
        for (String line : history) {
            prompt.append(line).append("\n");
        }

        prompt.append("Utilisateur: ").append(userMessage).append("\nAssistant:");

        return callGemini(prompt.toString());
    }

    // ── Core API call ─────────────────────────────────────────

    public String callGemini(String prompt) {
        if (GEMINI_API_KEY.equals("API_KEYYOUR_GEMINI_API_KEY_HERE")) {
            return "[CLE API MANQUANTE]\n\n" +
                    "Votre question etait: " + prompt.substring(0, Math.min(100, prompt.length())) + "...";
        }
        try {
            // Build request body
            JsonObject part = new JsonObject();
            part.addProperty("text", prompt);
            JsonArray parts = new JsonArray();
            parts.add(part);
            JsonObject content = new JsonObject();
            content.add("parts", parts);
            JsonArray contents = new JsonArray();
            contents.add(content);
            JsonObject body = new JsonObject();
            body.add("contents", contents);

            // Add generation config for better responses
            JsonObject genConfig = new JsonObject();
            genConfig.addProperty("temperature", 0.7);
            genConfig.addProperty("maxOutputTokens", 1024);
            body.add("generationConfig", genConfig);

            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL + GEMINI_API_KEY))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(body)))
                .timeout(java.time.Duration.ofSeconds(30))
                .build();

            HttpResponse<String> response =
                httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return parseGeminiResponse(response.body());
            } else {
                // Parse error message from API
                try {
                    JsonObject errorBody = JsonParser.parseString(response.body()).getAsJsonObject();
                    String errorMsg = errorBody.getAsJsonObject("error")
                        .get("message").getAsString();
                    return "Erreur API Gemini: " + errorMsg;
                } catch (Exception e) {
                    return "Erreur API (code " + response.statusCode() + "): " + response.body();
                }
            }

        } catch (IOException e) {
            return "Erreur reseau: Impossible de contacter l'API Gemini. " +
                   "Verifiez votre connexion internet.\nDetail: " + e.getMessage();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "Requete interrompue.";
        }
    }

    private String parseGeminiResponse(String json) {
        try {
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            return root
                .getAsJsonArray("candidates").get(0).getAsJsonObject()
                .getAsJsonObject("content")
                .getAsJsonArray("parts").get(0).getAsJsonObject()
                .get("text").getAsString().trim();
        } catch (Exception e) {
            return "Erreur lors de l'analyse de la reponse IA: " + e.getMessage();
        }
    }
}
