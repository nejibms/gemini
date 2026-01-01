package org.ms.geminiagent.controller;

import org.ms.geminiagent.dto.QuestionRequest;
import org.ms.geminiagent.service.GeminiService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/gemini")
public class GeminiController {

    private final GeminiService geminiService;

    public GeminiController(GeminiService geminiService) {
        this.geminiService = geminiService;
    }

    @PostMapping("/ask")
    public String ask(@RequestBody QuestionRequest request) {
        return geminiService.askGemini(request.getQuestion());
    }
}
