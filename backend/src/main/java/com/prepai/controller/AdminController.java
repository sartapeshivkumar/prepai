package com.prepai.controller;

import com.prepai.dto.admin.AdminStatsDto;
import com.prepai.dto.coding.CreateCodingProblemRequest;
import com.prepai.dto.interview.InterviewQuestionDto;
import com.prepai.entity.CodingProblem;
import com.prepai.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/stats")
    public ResponseEntity<AdminStatsDto> stats() {
        return ResponseEntity.ok(adminService.getPlatformStats());
    }

    @GetMapping("/users")
    public ResponseEntity<List<AdminStatsDto.AdminUserDto>> users() {
        return ResponseEntity.ok(adminService.listUsers());
    }

    @PatchMapping("/users/{userId}")
    public ResponseEntity<AdminStatsDto.AdminUserDto> updateUser(
            @PathVariable Long userId,
            @RequestBody AdminStatsDto.UpdateUserRequest request) {
        return ResponseEntity.ok(adminService.updateUser(userId, request));
    }

    @PostMapping("/questions")
    public ResponseEntity<InterviewQuestionDto> createQuestion(
            @Valid @RequestBody AdminStatsDto.CreateQuestionBankRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.createBankQuestion(request));
    }

    @DeleteMapping("/questions/{questionId}")
    public ResponseEntity<Void> deleteQuestion(@PathVariable Long questionId) {
        adminService.deleteBankQuestion(questionId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/coding-problems")
    public ResponseEntity<CodingProblem> createCodingProblem(
            @Valid @RequestBody CreateCodingProblemRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.createCodingProblem(request));
    }

    @DeleteMapping("/coding-problems/{problemId}")
    public ResponseEntity<Void> deleteCodingProblem(@PathVariable Long problemId) {
        adminService.deleteCodingProblem(problemId);
        return ResponseEntity.noContent().build();
    }
}
