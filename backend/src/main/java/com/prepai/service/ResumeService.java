package com.prepai.service;

import com.prepai.dto.resume.CompareJdRequest;
import com.prepai.dto.resume.ResumeAnalysisDto;
import com.prepai.entity.Resume;
import com.prepai.entity.User;
import com.prepai.exception.BadRequestException;
import com.prepai.exception.ResourceNotFoundException;
import com.prepai.repository.ResumeRepository;
import com.prepai.repository.UserRepository;
import com.prepai.util.PdfTextExtractor;
import com.prepai.util.SkillExtractor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

@Service
public class ResumeService {

    private final ResumeRepository resumeRepository;
    private final UserRepository userRepository;
    private final AiProviderService aiProviderService;

    public ResumeService(ResumeRepository resumeRepository,
                         UserRepository userRepository,
                         AiProviderService aiProviderService) {
        this.resumeRepository = resumeRepository;
        this.userRepository = userRepository;
        this.aiProviderService = aiProviderService;
    }

    @Transactional
    public ResumeAnalysisDto uploadAndAnalyze(Long userId, MultipartFile file, String fallbackText, String targetRole) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String fileName = "pasted-resume.txt";
        String contentType = "text/plain";
        long fileSize = 0L;
        String extractedText = "";

        if (file != null && !file.isEmpty()) {
            fileName = file.getOriginalFilename() == null ? "resume.pdf" : file.getOriginalFilename();
            contentType = file.getContentType();
            fileSize = file.getSize();
            try {
                extractedText = PdfTextExtractor.extractText(file.getBytes(), fileName);
            } catch (IOException e) {
                throw new BadRequestException("Could not read uploaded file: " + e.getMessage());
            }
        }

        if ((extractedText == null || extractedText.length() < 25) && fallbackText != null && !fallbackText.isBlank()) {
            extractedText = fallbackText.trim();
            fileSize = extractedText.length();
        }

        if (extractedText == null || extractedText.length() < 15) {
            throw new BadRequestException("Could not extract enough readable text from the resume. Try a text-based PDF or paste your resume text.");
        }

        return analyzeAndSave(user, fileName, contentType, fileSize, extractedText, targetRole);
    }

    @Transactional
    public ResumeAnalysisDto compareWithJobDescription(Long userId, Long resumeId, CompareJdRequest req) {
        Resume resume = resumeRepository.findByIdAndUserId(resumeId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found"));

        List<String> resumeSkills = SkillExtractor.splitCsv(resume.getDetectedSkills());
        Set<String> resumeLower = new HashSet<>();
        resumeSkills.forEach(s -> resumeLower.add(s.toLowerCase(Locale.ROOT)));
        String fullLower = (resume.getExtractedText() == null ? "" : resume.getExtractedText()).toLowerCase(Locale.ROOT);

        List<String> jdKeywords = SkillExtractor.extractImportantKeywords(req.jobDescription());
        if (jdKeywords.isEmpty()) {
            throw new BadRequestException("Could not identify recognizable technical or domain keywords in the job description.");
        }

        List<String> matched = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        for (String kw : jdKeywords) {
            String kLower = kw.toLowerCase(Locale.ROOT);
            if (resumeLower.contains(kLower) || fullLower.contains(kLower)) {
                matched.add(kw);
            } else {
                missing.add(kw);
            }
        }

        int score = (int) Math.round(((double) matched.size() / jdKeywords.size()) * 100.0);
        resume.setJdText(req.jobDescription().trim());
        resume.setJdMatchScore(Math.min(100, Math.max(0, score)));
        resume.setJdMissingKeywords(SkillExtractor.joinCsv(missing));
        resume = resumeRepository.save(resume);

        return toDto(resume);
    }

    public List<ResumeAnalysisDto> listUserResumes(Long userId) {
        return resumeRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(this::toDto)
                .toList();
    }

    public ResumeAnalysisDto getResume(Long userId, Long resumeId) {
        Resume resume = resumeRepository.findByIdAndUserId(resumeId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found"));
        return toDto(resume);
    }

    @Transactional
    public void deleteResume(Long userId, Long resumeId) {
        Resume resume = resumeRepository.findByIdAndUserId(resumeId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found"));
        resumeRepository.delete(resume);
    }

    private ResumeAnalysisDto analyzeAndSave(User user, String fileName, String contentType,
                                             long fileSize, String text, String targetRole) {
        String role = (targetRole == null || targetRole.isBlank()) ? "Java Developer" : targetRole.trim();
        List<String> detected = SkillExtractor.extractSkills(text);
        List<String> expected = SkillExtractor.ROLE_SKILLS.getOrDefault(role,
                SkillExtractor.ROLE_SKILLS.get("Software Engineer"));

        Set<String> detectedLower = new HashSet<>();
        detected.forEach(s -> detectedLower.add(s.toLowerCase(Locale.ROOT)));

        List<String> missing = expected.stream()
                .filter(s -> !detectedLower.contains(s.toLowerCase(Locale.ROOT)))
                .toList();

        String lowerText = text.toLowerCase(Locale.ROOT);
        boolean hasProjects = lowerText.contains("project") || lowerText.contains("built") || lowerText.contains("developed");
        boolean hasExperience = lowerText.contains("experience") || lowerText.contains("intern") || lowerText.contains("engineer") || lowerText.contains("developer");
        boolean hasMetrics = text.matches("(?s).*\\b\\d+%\\b.*") || lowerText.contains("improved") || lowerText.contains("reduced") || lowerText.contains("increased");
        boolean hasLinks = lowerText.contains("github") || lowerText.contains("linkedin") || lowerText.contains("portfolio");

        int skillRatio = expected.isEmpty() ? 50 : (int) Math.round(((double) (expected.size() - missing.size()) / expected.size()) * 55);
        int score = 20 + skillRatio
                + (hasProjects ? 8 : 0)
                + (hasExperience ? 8 : 0)
                + (hasMetrics ? 6 : 0)
                + (hasLinks ? 3 : 0);
        score = Math.min(98, Math.max(25, score));

        List<String> suggestions = new ArrayList<>();
        if (!missing.isEmpty()) {
            suggestions.add("Add hands-on experience or projects demonstrating: " + String.join(", ", missing.subList(0, Math.min(5, missing.size()))) + ".");
        }
        if (!hasMetrics) {
            suggestions.add("Quantify project achievements with concrete numbers (e.g., 'Reduced API response time by 35%' or 'Handled 1,000+ records').");
        }
        if (!hasProjects) {
            suggestions.add("Include a dedicated Projects section with architecture highlights, tech stack, and live/GitHub links.");
        }
        if (!hasLinks) {
            suggestions.add("Add clickable GitHub, LinkedIn, and portfolio links to the header of your resume.");
        }
        if (text.length() < 300) {
            suggestions.add("Expand descriptions of your key engineering responsibilities and system outcomes for stronger recruiter context.");
        }
        if (suggestions.isEmpty()) {
            suggestions.add("Tailor your top summary and bullet keywords directly to each target job description before applying.");
        }

        List<String> recommendedRoles = computeRecommendedRoles(detectedLower);

        String projectsSummary = hasProjects
                ? "Detected project work inside the resume. Highlight system architecture, APIs, database choices, and measurable outcomes for each project."
                : "No explicit 'Projects' section detected. Adding 2–3 portfolio projects dramatically improves shortlist rates.";

        String experienceSummary = hasExperience
                ? "Detected relevant engineering/internship experience wording. Keep bullet points action-verb led (Built, Designed, Optimized, Deployed)."
                : "Limited formal experience cues found — ideal for showcasing internships, capstones, open-source contributions, or hackathons.";

        Resume resume = new Resume();
        resume.setUser(user);
        resume.setFileName(fileName);
        resume.setContentType(contentType);
        resume.setFileSizeBytes(fileSize);
        resume.setExtractedText(text.length() > 15000 ? text.substring(0, 15000) : text);
        resume.setDetectedSkills(SkillExtractor.joinCsv(detected));
        resume.setMissingSkills(SkillExtractor.joinCsv(missing));
        resume.setProjectsSummary(projectsSummary);
        resume.setExperienceSummary(experienceSummary);
        resume.setImprovementSuggestions(String.join("||", suggestions));
        resume.setRecommendedRoles(SkillExtractor.joinCsv(recommendedRoles));
        resume.setCompatibilityScore(score);
        resume.setAiMode(aiProviderService.getActiveMode());

        return toDto(resumeRepository.save(resume));
    }

    private List<String> computeRecommendedRoles(Set<String> detectedLower) {
        List<Map.Entry<String, Integer>> scored = new ArrayList<>();
        for (Map.Entry<String, List<String>> entry : SkillExtractor.ROLE_SKILLS.entrySet()) {
            int hits = 0;
            for (String s : entry.getValue()) {
                if (detectedLower.contains(s.toLowerCase(Locale.ROOT))) hits++;
            }
            scored.add(Map.entry(entry.getKey(), hits));
        }
        scored.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));
        return scored.stream().limit(3).map(Map.Entry::getKey).toList();
    }

    private ResumeAnalysisDto toDto(Resume r) {
        String preview = r.getExtractedText() == null ? "" :
                (r.getExtractedText().length() > 600 ? r.getExtractedText().substring(0, 600) + "..." : r.getExtractedText());
        List<String> suggestions = r.getImprovementSuggestions() == null || r.getImprovementSuggestions().isBlank()
                ? List.of()
                : Arrays.stream(r.getImprovementSuggestions().split("\\|\\|")).map(String::trim).filter(s -> !s.isEmpty()).toList();
        return new ResumeAnalysisDto(
                r.getId(),
                r.getFileName(),
                r.getFileSizeBytes(),
                preview,
                SkillExtractor.splitCsv(r.getDetectedSkills()),
                SkillExtractor.splitCsv(r.getMissingSkills()),
                r.getProjectsSummary(),
                r.getExperienceSummary(),
                suggestions,
                SkillExtractor.splitCsv(r.getRecommendedRoles()),
                r.getCompatibilityScore(),
                r.getJdMatchScore(),
                r.getJdText(),
                SkillExtractor.splitCsv(r.getJdMissingKeywords()),
                r.getAiMode(),
                r.getCreatedAt()
        );
    }
}
