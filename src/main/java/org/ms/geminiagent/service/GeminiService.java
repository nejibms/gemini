package org.ms.geminiagent.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;
import java.util.List;
import java.util.Map;

@Service
public class GeminiService {

    // Utilise un modèle valide listé dans ta console Google Cloud
    private static final String GEMINI_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-3-flash-preview:generateContent?key=";
    @Value("${gemini.api.key}")
    private String apiKey;

    public String askGemini(String question) {

        if (apiKey == null || apiKey.isEmpty()) {
            return "Erreur : GEMINI_API_KEY non défini";
        }

        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // JSON compatible generateContent
        Map<String, Object> body = Map.of(
                "contents", List.of(
                        Map.of("parts", List.of(
                                Map.of("text", question)
                        ))
                )
        );

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        ResponseEntity<Map> response;
        try {
            response = restTemplate.postForEntity(GEMINI_URL + apiKey, request, Map.class);
        } catch (Exception e) {
            return "Erreur lors de l'appel à Gemini : " + e.getMessage();
        }

        Map responseBody = response.getBody();

        if (responseBody == null || !responseBody.containsKey("candidates")) {
            return "Erreur : réponse vide ou inattendue de Gemini";
        }

        try {
            List<Map> candidates = (List<Map>) responseBody.get("candidates");
            if (candidates.isEmpty()) return "Erreur : réponse vide de Gemini";

            Map content = (Map) candidates.get(0).get("content");
            List<Map> parts = (List<Map>) content.get("parts");
            return parts.get(0).get("text").toString();

        } catch (Exception e) {
            return "Erreur lors du traitement de la réponse Gemini : " + e.getMessage();
        }
    }
}
