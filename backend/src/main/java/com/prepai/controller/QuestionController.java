package com.prepai.controller;

import com.prepai.dto.interview.GenerateQuestionsRequest;
import com.prepai.dto.interview.InterviewQuestionDto;
import com.prepai.service.QuestionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/questions")
public class QuestionController {

    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    @GetMapping("/technologies")
    public ResponseEntity<List<String>> technologies() {
        return ResponseEntity.ok(questionService.getTechnologies());
    }

    @GetMapping
    public ResponseEntity<List<InterviewQuestionDto>> listQuestions(
            @RequestParam(required = false) String technology,
            @RequestParam(required = false) String difficulty,
            @RequestParam(required = false) String roleName) {
        return ResponseEntity.ok(questionService.listBankQuestions(technology, difficulty, roleName));
    }

    @PostMapping("/generate")
    public ResponseEntity<List<InterviewQuestionDto>> generate(@Valid @RequestBody GenerateQuestionsRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(questionService.generateAndSave(request));
    }
}
