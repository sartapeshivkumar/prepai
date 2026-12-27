package com.prepai.service;

import com.prepai.dto.roadmap.LearningRoadmapDto;
import com.prepai.entity.*;
import com.prepai.exception.BadRequestException;
import com.prepai.exception.ResourceNotFoundException;
import com.prepai.repository.*;
import com.prepai.util.SkillExtractor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
public class RoadmapService {

    private record TopicTemplate(String title, String category, String description, String resources, int minutes) {}

    private final LearningRoadmapRepository roadmapRepository;
    private final LearningProgressRepository progressRepository;
    private final ResumeRepository resumeRepository;
    private final UserRepository userRepository;

    private static final Map<String, List<TopicTemplate>> ROLE_TEMPLATES = Map.of(
            "Java Developer", List.of(
                    new TopicTemplate("Core Java Fundamentals", "Java", "Review JVM internals, memory model, String pool, equals/hashCode, and Java 17+ features (records, switch expressions).", "Oracle Java Docs, PrepAI Question Bank", 75),
                    new TopicTemplate("OOP Concepts & SOLID Principles", "Design", "Practice encapsulation, polymorphism, composition vs inheritance, and refactoring tight coupling with SOLID.", "Effective Java Ch. 4, Design Exercises", 60),
                    new TopicTemplate("Collections Framework & Generics", "Java", "Master HashMap internals, ConcurrentHashMap, ArrayList vs LinkedList, Comparable/Comparator, and Streams API.", "Java Collections Deep Dive", 75),
                    new TopicTemplate("Exception Handling & Multithreading", "Concurrency", "Checked vs unchecked, try-with-resources, volatile, synchronized, ReentrantLock, ExecutorService, CompletableFuture.", "Java Concurrency Practice", 90),
                    new TopicTemplate("SQL, PostgreSQL & JDBC", "Database", "JOINs, GROUP BY/HAVING, indexing, EXPLAIN ANALYZE, ACID transactions, and PreparedStatement best practices.", "PostgreSQL Tutorial & Query Lab", 75),
                    new TopicTemplate("Spring Boot, Hibernate & REST APIs", "Backend", "Dependency injection, Spring Security + JWT, global exception handling, DTOs, and solving N+1 queries.", "Spring Boot Reference Guide", 90),
                    new TopicTemplate("Full AI Mock Interview & Review", "Practice", "Complete a 5-question Java Developer mock interview, review AI feedback, and polish weak areas.", "PrepAI Mock Interview Module", 60)
            ),
            "React Developer", List.of(
                    new TopicTemplate("Modern JavaScript (ES6+)", "JavaScript", "Closures, event loop, microtasks, Promises, async/await, destructuring, and array methods.", "MDN Web Docs", 75),
                    new TopicTemplate("HTML5 Semantics & Modern CSS", "Frontend", "Accessibility landmarks, Flexbox, CSS Grid, responsive breakpoints, and CSS variables.", "CSS-Tricks Guides", 60),
                    new TopicTemplate("React Core & Hooks", "React", "Virtual DOM, reconciliation, keys, useState, useEffect cleanup, useRef, and custom hooks.", "react.dev Docs", 90),
                    new TopicTemplate("State Management & Performance", "React", "Context API, memoization (useMemo/useCallback), lazy loading, and avoiding unnecessary re-renders.", "PrepAI Question Bank", 75),
                    new TopicTemplate("API Integration & Auth Flows", "Integration", "Axios interceptors, JWT handling, loading/error states, optimistic updates, and form validation.", "REST API Integration Lab", 60),
                    new TopicTemplate("Frontend Coding & Component Patterns", "Practice", "Build reusable tables, modals, debounced search inputs, and solve JS array/string problems.", "PrepAI Coding Practice", 75),
                    new TopicTemplate("Full AI Mock Interview & Review", "Practice", "Complete a React Developer mock interview and practice explaining trade-offs clearly.", "PrepAI Mock Interview Module", 60)
            ),
            "Python Developer", List.of(
                    new TopicTemplate("Python Core & Data Structures", "Python", "List/dict comprehensions, generators, decorators, GIL basics, and context managers.", "Python Official Docs", 75),
                    new TopicTemplate("OOP & Clean Python Patterns", "Design", "Magic methods, dataclasses, type hints, and modular package design.", "Real Python Tutorials", 60),
                    new TopicTemplate("SQL & PostgreSQL Performance", "Database", "Schema normalization, joins, window functions, indexing, and transactions.", "PostgreSQL Docs", 75),
                    new TopicTemplate("REST APIs with FastAPI / Django", "Backend", "Request validation, auth middleware, async endpoints, and pagination.", "FastAPI Docs", 90),
                    new TopicTemplate("DSA Problem Solving", "Algorithms", "Two pointers, sliding window, hash maps, sorting, recursion, and DP fundamentals.", "PrepAI Coding Practice", 90),
                    new TopicTemplate("Testing & Docker Deployment", "DevOps", "Pytest fixtures, mocking external APIs, Dockerfiles, and environment secrets.", "Docker Quickstart", 60),
                    new TopicTemplate("Full AI Mock Interview & Review", "Practice", "Take a full Python Developer mock interview and revise weak areas.", "PrepAI Mock Interview Module", 60)
            )
    );

    public RoadmapService(LearningRoadmapRepository roadmapRepository,
                          LearningProgressRepository progressRepository,
                          ResumeRepository resumeRepository,
                          UserRepository userRepository) {
        this.roadmapRepository = roadmapRepository;
        this.progressRepository = progressRepository;
        this.resumeRepository = resumeRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<LearningRoadmapDto> listUserRoadmaps(Long userId) {
        return roadmapRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public LearningRoadmapDto generateRoadmap(Long userId, LearningRoadmapDto.GenerateRoadmapRequest req) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Mark prior roadmaps inactive so the newly generated one becomes active
        roadmapRepository.findByUserIdOrderByCreatedAtDesc(userId).forEach(r -> {
            if (r.isActive()) {
                r.setActive(false);
                roadmapRepository.save(r);
            }
        });

        List<String> missingFromResume = resumeRepository.findFirstByUserIdOrderByCreatedAtDesc(userId)
                .map(r -> SkillExtractor.splitCsv(r.getMissingSkills()))
                .orElse(List.of());

        String role = req.targetRole().trim();
        int days = req.durationDays();

        LearningRoadmap roadmap = new LearningRoadmap();
        roadmap.setUser(user);
        roadmap.setTitle(days + "-Day " + role + " Prep Plan");
        roadmap.setTargetRole(role);
        roadmap.setDurationDays(days);
        roadmap.setFocusAreas(missingFromResume.isEmpty()
                ? SkillExtractor.joinCsv(SkillExtractor.ROLE_SKILLS.getOrDefault(role, List.of("Core CS", "SQL", "REST APIs", "DSA")))
                : SkillExtractor.joinCsv(missingFromResume.subList(0, Math.min(6, missingFromResume.size()))));
        roadmap.setActive(true);
        roadmap = roadmapRepository.save(roadmap);

        List<TopicTemplate> baseTemplates = ROLE_TEMPLATES.getOrDefault(role, ROLE_TEMPLATES.get("Java Developer"));
        List<LearningProgress> items = new ArrayList<>();

        for (int day = 1; day <= days; day++) {
            TopicTemplate tpl = baseTemplates.get((day - 1) % baseTemplates.size());
            String title = tpl.title();
            String desc = tpl.description();
            if (day > baseTemplates.size()) {
                int cycle = ((day - 1) / baseTemplates.size()) + 1;
                title = tpl.title() + " (Round " + cycle + ")";
            }
            if (day == days && !title.toLowerCase(Locale.ROOT).contains("mock")) {
                title = "Final Full-Length Mock Interview & Retrospective";
                desc = "Simulate a complete interview loop, analyze weak topics, and finalize your interview notes.";
            }
            if (day == 2 && !missingFromResume.isEmpty()) {
                desc += " Extra focus from your resume gap analysis: " + missingFromResume.get(0) + ".";
            }

            LearningProgress item = new LearningProgress();
            item.setRoadmap(roadmap);
            item.setDayNumber(day);
            item.setTopicTitle(title);
            item.setCategory(tpl.category());
            item.setDescription(desc);
            item.setResources(tpl.resources());
            item.setEstimatedMinutes(tpl.minutes());
            item.setStatus("PENDING");
            items.add(progressRepository.save(item));
        }

        roadmap.setItems(items);
        return toDto(roadmap);
    }

    @Transactional
    public LearningRoadmapDto.TopicItemDto updateTopicStatus(Long userId, Long topicId, LearningRoadmapDto.UpdateTopicStatusRequest req) {
        String status = req.status().trim().toUpperCase(Locale.ROOT);
        if (!Set.of("PENDING", "IN_PROGRESS", "COMPLETED").contains(status)) {
            throw new BadRequestException("Status must be PENDING, IN_PROGRESS, or COMPLETED.");
        }
        LearningProgress item = progressRepository.findByIdAndRoadmapUserId(topicId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Roadmap topic not found"));
        item.setStatus(status);
        if (req.notes() != null) item.setNotes(req.notes().trim());
        item.setCompletedAt("COMPLETED".equals(status) ? Instant.now() : null);
        item = progressRepository.save(item);
        return toItemDto(item);
    }

    @Transactional
    public void deleteRoadmap(Long userId, Long roadmapId) {
        LearningRoadmap roadmap = roadmapRepository.findById(roadmapId)
                .filter(r -> r.getUser().getId().equals(userId))
                .orElseThrow(() -> new ResourceNotFoundException("Roadmap not found"));
        roadmapRepository.delete(roadmap);
    }

    private LearningRoadmapDto toDto(LearningRoadmap r) {
        List<LearningProgress> items = progressRepository.findByRoadmapIdOrderByDayNumberAsc(r.getId());
        int completed = (int) items.stream().filter(i -> "COMPLETED".equals(i.getStatus())).count();
        int total = items.size();
        int percent = total == 0 ? 0 : (int) Math.round((completed * 100.0) / total);
        return new LearningRoadmapDto(
                r.getId(), r.getTitle(), r.getTargetRole(), r.getDurationDays(),
                SkillExtractor.splitCsv(r.getFocusAreas()), r.isActive(),
                completed, total, percent, r.getCreatedAt(),
                items.stream().map(this::toItemDto).toList()
        );
    }

    private LearningRoadmapDto.TopicItemDto toItemDto(LearningProgress i) {
        return new LearningRoadmapDto.TopicItemDto(
                i.getId(), i.getDayNumber(), i.getTopicTitle(), i.getCategory(),
                i.getDescription(), i.getResources(), i.getEstimatedMinutes(),
                i.getStatus(), i.getNotes(), i.getCompletedAt()
        );
    }
}
