package com.prepai.controller;

import com.prepai.dto.interview.*;
import com.prepai.security.UserPrincipal;
import com.prepai.service.InterviewService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/interviews")
public class InterviewController {

    private final InterviewService interviewService;

    public InterviewController(InterviewService interviewService) {
        this.interviewService = interviewService;
    }

    @PostMapping
    public ResponseEntity<InterviewSessionDto> createSession(@AuthenticationPrincipal UserPrincipal principal,
                                                             @Valid @RequestBody CreateInterviewRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(interviewService.createSession(principal.getId(), request));
    }

    @GetMapping
    public ResponseEntity<List<InterviewSessionDto>> listSessions(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(interviewService.listUserSessions(principal.getId()));
    }

    @GetMapping("/{sessionId}")
    public ResponseEntity<InterviewSessionDto> getSession(@AuthenticationPrincipal UserPrincipal principal,
                                                          @PathVariable Long sessionId) {
        return ResponseEntity.ok(interviewService.getSession(principal.getId(), sessionId));
    }

    @PostMapping("/{sessionId}/questions/{questionId}/answer")
    public ResponseEntity<AnswerEvaluationDto> submitAnswer(@AuthenticationPrincipal UserPrincipal principal,
                                                            @PathVariable Long sessionId,
                                                            @PathVariable Long questionId,
                                                            @Valid @RequestBody SubmitAnswerRequest request) {
        return ResponseEntity.ok(interviewService.submitAnswer(principal.getId(), sessionId, questionId, request));
    }

    @DeleteMapping("/{sessionId}")
    public ResponseEntity<Void> deleteSession(@AuthenticationPrincipal UserPrincipal principal,
                                              @PathVariable Long sessionId) {
        interviewService.deleteSession(principal.getId(), sessionId);
        return ResponseEntity.noContent().build();
    }
}
