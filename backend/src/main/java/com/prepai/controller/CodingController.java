package com.prepai.controller;

import com.prepai.dto.coding.CodingProblemDto;
import com.prepai.dto.coding.CodingSubmissionDto;
import com.prepai.dto.coding.RunCodeRequest;
import com.prepai.security.UserPrincipal;
import com.prepai.service.CodingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/coding")
public class CodingController {

    private final CodingService codingService;

    public CodingController(CodingService codingService) {
        this.codingService = codingService;
    }

    @GetMapping("/problems")
    public ResponseEntity<List<CodingProblemDto>> listProblems(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) String difficulty,
            @RequestParam(required = false) String category) {
        return ResponseEntity.ok(codingService.listProblems(principal.getId(), difficulty, category));
    }

    @GetMapping("/problems/{problemId}")
    public ResponseEntity<CodingProblemDto> getProblem(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long problemId) {
        return ResponseEntity.ok(codingService.getProblem(principal.getId(), problemId));
    }

    @PostMapping("/problems/{problemId}/run")
    public ResponseEntity<CodingSubmissionDto> runCode(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long problemId,
            @Valid @RequestBody RunCodeRequest request) {
        return ResponseEntity.ok(codingService.runCustom(principal.getId(), problemId, request));
    }

    @PostMapping("/problems/{problemId}/submit")
    public ResponseEntity<CodingSubmissionDto> submitCode(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long problemId,
            @Valid @RequestBody RunCodeRequest request) {
        return ResponseEntity.ok(codingService.submitSolution(principal.getId(), problemId, request));
    }

    @GetMapping("/submissions")
    public ResponseEntity<List<CodingSubmissionDto>> listSubmissions(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) Long problemId) {
        return ResponseEntity.ok(codingService.listUserSubmissions(principal.getId(), problemId));
    }
}
