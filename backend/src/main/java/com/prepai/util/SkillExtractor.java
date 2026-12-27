package com.prepai.util;

import java.util.*;
import java.util.regex.Pattern;

public final class SkillExtractor {

    public static final List<String> KNOWN_SKILLS = List.of(
            "Java", "Spring Boot", "Spring Security", "Spring Data JPA", "Hibernate", "JDBC",
            "Python", "Django", "Flask", "FastAPI",
            "JavaScript", "TypeScript", "React", "Redux", "Next.js", "Node.js", "Express",
            "HTML", "CSS", "Tailwind CSS", "Bootstrap",
            "SQL", "PostgreSQL", "MySQL", "MongoDB", "Redis",
            "REST API", "GraphQL", "Microservices", "Kafka", "RabbitMQ",
            "Docker", "Kubernetes", "AWS", "Azure", "GCP", "CI/CD", "Jenkins", "Git", "GitHub",
            "JUnit", "Mockito", "Jest", "Maven", "Gradle", "Linux",
            "Data Structures", "Algorithms", "OOP", "System Design", "Multithreading", "JWT"
    );

    public static final Map<String, List<String>> ROLE_SKILLS = Map.of(
            "Java Developer", List.of("Java", "Spring Boot", "Hibernate", "Spring Security", "SQL", "PostgreSQL", "REST API", "Maven", "Git", "JUnit", "Multithreading", "OOP"),
            "React Developer", List.of("React", "JavaScript", "TypeScript", "HTML", "CSS", "Tailwind CSS", "Redux", "REST API", "Git", "Jest", "Next.js"),
            "Python Developer", List.of("Python", "Django", "FastAPI", "Flask", "SQL", "PostgreSQL", "REST API", "Docker", "Git", "Redis", "Data Structures"),
            "Full Stack Developer", List.of("Java", "Spring Boot", "React", "JavaScript", "HTML", "CSS", "SQL", "PostgreSQL", "REST API", "Docker", "Git", "JWT"),
            "Software Engineer", List.of("Data Structures", "Algorithms", "OOP", "System Design", "Java", "Python", "SQL", "Git", "REST API", "Docker", "CI/CD")
    );

    private SkillExtractor() {}

    public static List<String> extractSkills(String text) {
        if (text == null || text.isBlank()) return List.of();
        List<String> found = new ArrayList<>();
        String normalized = text.toLowerCase(Locale.ROOT);
        for (String skill : KNOWN_SKILLS) {
            if (matchesSkill(normalized, skill)) {
                found.add(skill);
            }
        }
        return found;
    }

    public static boolean matchesSkill(String normalizedText, String skill) {
        String s = skill.toLowerCase(Locale.ROOT);
        if (s.equals("java")) {
            return Pattern.compile("(?<![a-z])java(?![a-z])").matcher(normalizedText).find();
        }
        if (s.equals("rest api")) {
            return normalizedText.contains("rest api") || normalizedText.contains("restful") || normalizedText.contains("rest apis");
        }
        if (s.equals("react")) {
            return normalizedText.contains("react");
        }
        if (s.equals("oop")) {
            return Pattern.compile("(?<![a-z])oops?(?![a-z])").matcher(normalizedText).find()
                    || normalizedText.contains("object-oriented") || normalizedText.contains("object oriented");
        }
        if (s.equals("data structures")) {
            return normalizedText.contains("data structure") || normalizedText.contains("dsa");
        }
        if (s.equals("algorithms")) {
            return normalizedText.contains("algorithm") || normalizedText.contains("dsa");
        }
        if (s.equals("spring data jpa")) {
            return normalizedText.contains("spring data") || normalizedText.contains("jpa");
        }
        String regex = "(?<![a-z0-9])" + Pattern.quote(s) + "(?![a-z0-9])";
        return Pattern.compile(regex).matcher(normalizedText).find();
    }

    public static List<String> splitCsv(String csv) {
        if (csv == null || csv.isBlank()) return List.of();
        return Arrays.stream(csv.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .distinct()
                .toList();
    }

    public static String joinCsv(Collection<String> items) {
        if (items == null || items.isEmpty()) return "";
        return String.join(", ", items);
    }

    public static List<String> extractImportantKeywords(String text) {
        if (text == null || text.isBlank()) return List.of();
        Set<String> keywords = new LinkedHashSet<>(extractSkills(text));
        Set<String> domainTerms = Set.of(
                "agile", "scrum", "testing", "security", "performance", "scalability",
                "cloud", "deployment", "monitoring", "troubleshooting", "architecture",
                "authentication", "authorization", "database", "indexing", "caching"
        );
        String lower = text.toLowerCase(Locale.ROOT);
        for (String term : domainTerms) {
            if (lower.contains(term)) {
                keywords.add(Character.toUpperCase(term.charAt(0)) + term.substring(1));
            }
        }
        return new ArrayList<>(keywords);
    }
}
