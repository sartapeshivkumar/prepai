package com.prepai.controller;

import com.prepai.dto.roadmap.LearningRoadmapDto;
import com.prepai.security.UserPrincipal;
import com.prepai.service.RoadmapService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/roadmaps")
public class RoadmapController {

    private final RoadmapService roadmapService;

    public RoadmapController(RoadmapService roadmapService) {
        this.roadmapService = roadmapService;
    }

    @GetMapping
    public ResponseEntity<List<LearningRoadmapDto>> list(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(roadmapService.listUserRoadmaps(principal.getId()));
    }

    @PostMapping("/generate")
    public ResponseEntity<LearningRoadmapDto> generate(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody LearningRoadmapDto.GenerateRoadmapRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(roadmapService.generateRoadmap(principal.getId(), request));
    }

    @PatchMapping("/topics/{topicId}")
    public ResponseEntity<LearningRoadmapDto.TopicItemDto> updateTopic(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long topicId,
            @Valid @RequestBody LearningRoadmapDto.UpdateTopicStatusRequest request) {
        return ResponseEntity.ok(roadmapService.updateTopicStatus(principal.getId(), topicId, request));
    }

    @DeleteMapping("/{roadmapId}")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long roadmapId) {
        roadmapService.deleteRoadmap(principal.getId(), roadmapId);
        return ResponseEntity.noContent().build();
    }
}
