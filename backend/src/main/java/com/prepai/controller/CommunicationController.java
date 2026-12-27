package com.prepai.controller;

import com.prepai.dto.communication.EvaluateSpeechRequest;
import com.prepai.security.UserPrincipal;
import com.prepai.service.CommunicationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/communication")
public class CommunicationController {

    private final CommunicationService communicationService;

    public CommunicationController(CommunicationService communicationService) {
        this.communicationService = communicationService;
    }

    @GetMapping("/prompts")
    public ResponseEntity<List<String>> prompts() {
        return ResponseEntity.ok(communicationService.getPrompts());
    }

    @PostMapping("/evaluate")
    public ResponseEntity<EvaluateSpeechRequest.CommunicationEvaluationDto> evaluate(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody EvaluateSpeechRequest request) {
        return ResponseEntity.ok(communicationService.evaluate(principal.getId(), request));
    }
}
