
package com.printelligence.pr_intelligence_backend.controller;

import com.printelligence.pr_intelligence_backend.ai.GroqTestService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
public class GroqTestController {

    private final GroqTestService groqTestService;

    public GroqTestController(GroqTestService groqTestService) {
        this.groqTestService = groqTestService;
    }

    @GetMapping("/test")
    public String testGroqConnection() {
        return groqTestService.testConnection();
    }
}
