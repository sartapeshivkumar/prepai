package com.prepai.controller;

import com.prepai.dto.resume.CompareJdRequest;
import com.prepai.dto.resume.ResumeAnalysisDto;
import com.prepai.security.UserPrincipal;
import com.prepai.service.ResumeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/resumes")
public class ResumeController {

    private final ResumeService resumeService;

    public ResumeController(ResumeService resumeService) {
        this.resumeService = resumeService;
    }

    @PostMapping(value = "/analyze", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ResumeAnalysisDto> analyzeUpload(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestParam(value = "resumeText", required = false) String resumeText,
            @RequestParam(value = "targetRole", required = false) String targetRole) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(resumeService.uploadAndAnalyze(principal.getId(), file, resumeText, targetRole));
    }

    @PostMapping("/{resumeId}/compare-jd")
    public ResponseEntity<ResumeAnalysisDto> compareJd(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long resumeId,
            @Valid @RequestBody CompareJdRequest request) {
        return ResponseEntity.ok(resumeService.compareWithJobDescription(principal.getId(), resumeId, request));
    }

    @GetMapping
    public ResponseEntity<List<ResumeAnalysisDto>> list(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(resumeService.listUserResumes(principal.getId()));
    }

    @GetMapping("/{resumeId}")
    public ResponseEntity<ResumeAnalysisDto> get(@AuthenticationPrincipal UserPrincipal principal,
                                                 @PathVariable Long resumeId) {
        return ResponseEntity.ok(resumeService.getResume(principal.getId(), resumeId));
    }

    @DeleteMapping("/{resumeId}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal UserPrincipal principal,
                                       @PathVariable Long resumeId) {
        resumeService.deleteResume(principal.getId(), resumeId);
        return ResponseEntity.noContent().build();
    }
}
