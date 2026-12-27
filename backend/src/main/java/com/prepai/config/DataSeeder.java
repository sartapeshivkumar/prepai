package com.prepai.config;

import com.prepai.entity.*;
import com.prepai.repository.*;
import com.prepai.service.AiProviderService;
import com.prepai.service.RoadmapService;
import com.prepai.dto.roadmap.LearningRoadmapDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final AppProperties appProperties;
    private final JobRoleRepository jobRoleRepository;
    private final UserRepository userRepository;
    private final UserProfileRepository profileRepository;
    private final InterviewQuestionRepository questionRepository;
    private final InterviewSessionRepository sessionRepository;
    private final CandidateAnswerRepository answerRepository;
    private final AiFeedbackRepository feedbackRepository;
    private final CodingProblemRepository codingProblemRepository;
    private final CodingSubmissionRepository codingSubmissionRepository;
    private final ResumeRepository resumeRepository;
    private final RoadmapService roadmapService;
    private final PasswordEncoder passwordEncoder;
    private final AiProviderService aiProviderService;

    public DataSeeder(AppProperties appProperties,
                      JobRoleRepository jobRoleRepository,
                      UserRepository userRepository,
                      UserProfileRepository profileRepository,
                      InterviewQuestionRepository questionRepository,
                      InterviewSessionRepository sessionRepository,
                      CandidateAnswerRepository answerRepository,
                      AiFeedbackRepository feedbackRepository,
                      CodingProblemRepository codingProblemRepository,
                      CodingSubmissionRepository codingSubmissionRepository,
                      ResumeRepository resumeRepository,
                      RoadmapService roadmapService,
                      PasswordEncoder passwordEncoder,
                      AiProviderService aiProviderService) {
        this.appProperties = appProperties;
        this.jobRoleRepository = jobRoleRepository;
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.questionRepository = questionRepository;
        this.sessionRepository = sessionRepository;
        this.answerRepository = answerRepository;
        this.feedbackRepository = feedbackRepository;
        this.codingProblemRepository = codingProblemRepository;
        this.codingSubmissionRepository = codingSubmissionRepository;
        this.resumeRepository = resumeRepository;
        this.roadmapService = roadmapService;
        this.passwordEncoder = passwordEncoder;
        this.aiProviderService = aiProviderService;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!appProperties.getSeed().isEnabled()) return;

        seedJobRoles();
        seedQuestionBank();
        seedCodingProblems();
        seedUsersAndSampleActivity();
        log.info("PrepAI seed check complete. AI mode: {}", aiProviderService.getActiveMode());
    }

    private void seedJobRoles() {
        if (jobRoleRepository.count() > 0) return;
        jobRoleRepository.saveAll(List.of(
                new JobRole("Java Developer", "java-developer",
                        "Backend engineer building scalable microservices and REST APIs with Java, Spring Boot, and PostgreSQL.",
                        "Java, Spring Boot, Hibernate, Spring Security, SQL, PostgreSQL, REST API, Maven, Git, JUnit",
                        "$65k – $120k"),
                new JobRole("React Developer", "react-developer",
                        "Frontend specialist crafting responsive SaaS interfaces with React, modern JS, and accessible CSS.",
                        "React, JavaScript, TypeScript, HTML, CSS, Tailwind CSS, Redux, REST API, Git, Jest",
                        "$60k – $115k"),
                new JobRole("Python Developer", "python-developer",
                        "Backend and automation developer building APIs, data pipelines, and AI-enabled applications.",
                        "Python, Django, FastAPI, Flask, SQL, PostgreSQL, REST API, Docker, Git, Redis",
                        "$65k – $125k"),
                new JobRole("Full Stack Developer", "full-stack-developer",
                        "End-to-end engineer owning React frontends, Spring Boot APIs, relational schemas, and deployment.",
                        "Java, Spring Boot, React, JavaScript, HTML, CSS, SQL, PostgreSQL, REST API, Docker, Git, JWT",
                        "$70k – $135k"),
                new JobRole("Software Engineer", "software-engineer",
                        "Generalist problem solver strong in DSA, OOP, distributed systems, databases, and clean architecture.",
                        "Data Structures, Algorithms, OOP, System Design, Java, Python, SQL, Git, REST API, Docker",
                        "$75k – $145k")
        ));
    }

    private void seedQuestionBank() {
        if (questionRepository.countByBankQuestionTrue() > 0) return;
        for (String tech : aiProviderService.getAvailableTechnologies()) {
            List<AiProviderService.GeneratedQuestion> list = aiProviderService.generateQuestions(
                    "Full Stack Developer", "Fresher", "Intermediate", "Technical", tech, 2
            );
            int order = 1;
            for (AiProviderService.GeneratedQuestion g : list) {
                InterviewQuestion q = new InterviewQuestion();
                q.setTechnology(g.technology());
                q.setRoleName("Full Stack Developer");
                q.setExperienceLevel("Fresher");
                q.setDifficulty(g.difficulty());
                q.setInterviewType(g.interviewType());
                q.setQuestionText(g.questionText());
                q.setSampleAnswer(g.sampleAnswer());
                q.setExplanation(g.explanation());
                q.setQuestionOrder(order++);
                q.setBankQuestion(true);
                questionRepository.save(q);
            }
        }
    }

    private void seedCodingProblems() {
        if (codingProblemRepository.count() > 0) return;
        codingProblemRepository.saveAll(List.of(
                problem("Two Sum", "two-sum", "Easy", "Arrays",
                        "Given an array of integers `nums` and an integer `target`, return the indices of the two numbers such that they add up to `target`. You may assume each input has exactly one solution.",
                        "2 <= nums.length <= 10^4\n-10^9 <= nums[i], target <= 10^9",
                        "[{\"input\":\"nums = [2,7,11,15], target = 9\",\"output\":\"[0, 1]\",\"explanation\":\"nums[0] + nums[1] == 9\"},{\"input\":\"nums = [3,2,4], target = 6\",\"output\":\"[1, 2]\",\"explanation\":\"nums[1] + nums[2] == 6\"}]",
                        "import java.util.*;\n\nclass Solution {\n    public int[] twoSum(int[] nums, int target) {\n        // TODO: Use a HashMap to achieve O(n) time complexity\n        return new int[]{};\n    }\n}",
                        "Store each number's index in a HashMap while checking if (target - nums[i]) already exists.",
                        "[{\"input\":\"[2,7,11,15], 9\",\"expected\":\"[0, 1]\"},{\"input\":\"[3,2,4], 6\",\"expected\":\"[1, 2]\"},{\"input\":\"[3,3], 6\",\"expected\":\"[0, 1]\"},{\"input\":\"[1,5,3,7], 8\",\"expected\":\"[1, 2]\"}]",
                        "HashMap,containsKey,target"),

                problem("Valid Palindrome", "valid-palindrome", "Easy", "Strings",
                        "Given a string `s`, return `true` if it is a palindrome after converting all uppercase letters into lowercase and removing all non-alphanumeric characters.",
                        "1 <= s.length <= 2 * 10^5",
                        "[{\"input\":\"s = \\\"A man, a plan, a canal: Panama\\\"\",\"output\":\"true\",\"explanation\":\"amanaplanacanalpanama reads the same forward and backward.\"},{\"input\":\"s = \\\"race a car\\\"\",\"output\":\"false\",\"explanation\":\"raceacar is not a palindrome.\"}]",
                        "class Solution {\n    public boolean isPalindrome(String s) {\n        // TODO: Use two pointers (left and right)\n        return false;\n    }\n}",
                        "Use two pointers moving inward while skipping non-alphanumeric characters with Character.isLetterOrDigit().",
                        "[{\"input\":\"\\\"A man, a plan, a canal: Panama\\\"\",\"expected\":\"true\"},{\"input\":\"\\\"race a car\\\"\",\"expected\":\"false\"},{\"input\":\"\\\" \\\"\",\"expected\":\"true\"}]",
                        "while,left,right,toLowerCase"),

                problem("Reverse Linked List", "reverse-linked-list", "Easy", "Linked Lists",
                        "Given the `head` of a singly linked list, reverse the list iteratively or recursively and return the new head.",
                        "0 <= number of nodes <= 5000\n-5000 <= Node.val <= 5000",
                        "[{\"input\":\"head = [1,2,3,4,5]\",\"output\":\"[5,4,3,2,1]\",\"explanation\":\"Reverse pointers in place.\"}]",
                        "class Solution {\n    public ListNode reverseList(ListNode head) {\n        // TODO: Maintain prev, curr, and next pointers\n        return head;\n    }\n}",
                        "Track prev = null, curr = head. On each step save curr.next, point curr.next to prev, and advance both pointers.",
                        "[{\"input\":\"[1,2,3,4,5]\",\"expected\":\"[5,4,3,2,1]\"},{\"input\":\"[1,2]\",\"expected\":\"[2,1]\"},{\"input\":\"[]\",\"expected\":\"[]\"}]",
                        "prev,curr,next,while"),

                problem("Binary Search", "binary-search", "Easy", "Searching",
                        "Given a sorted integer array `nums` in ascending order and a `target`, return the index of `target` if it exists, otherwise return `-1`. Must run in O(log n) time.",
                        "1 <= nums.length <= 10^4\nAll values are unique.",
                        "[{\"input\":\"nums = [-1,0,3,5,9,12], target = 9\",\"output\":\"4\",\"explanation\":\"9 exists at index 4.\"}]",
                        "class Solution {\n    public int search(int[] nums, int target) {\n        // TODO: Implement O(log n) binary search\n        return -1;\n    }\n}",
                        "Compute mid = left + (right - left) / 2 to avoid integer overflow.",
                        "[{\"input\":\"[-1,0,3,5,9,12], 9\",\"expected\":\"4\"},{\"input\":\"[-1,0,3,5,9,12], 2\",\"expected\":\"-1\"},{\"input\":\"[5], 5\",\"expected\":\"0\"}]",
                        "left,right,mid,while"),

                problem("Merge Intervals", "merge-intervals", "Medium", "Sorting",
                        "Given an array of intervals `[start, end]`, merge all overlapping intervals and return an array of non-overlapping intervals that cover all input intervals.",
                        "1 <= intervals.length <= 10^4\nintervals[i].length == 2",
                        "[{\"input\":\"intervals = [[1,3],[2,6],[8,10],[15,18]]\",\"output\":\"[[1,6],[8,10],[15,18]]\",\"explanation\":\"[1,3] and [2,6] overlap.\"}]",
                        "import java.util.*;\n\nclass Solution {\n    public int[][] merge(int[][] intervals) {\n        // TODO: Sort intervals by start time and merge overlaps\n        return intervals;\n    }\n}",
                        "Sort by a[0] - b[0], then compare each interval start with the end of the last merged interval.",
                        "[{\"input\":\"[[1,3],[2,6],[8,10],[15,18]]\",\"expected\":\"[[1,6],[8,10],[15,18]]\"},{\"input\":\"[[1,4],[4,5]]\",\"expected\":\"[[1,5]]\"}]",
                        "Arrays.sort,Math.max,List"),

                problem("Subsets (Power Set)", "subsets-power-set", "Medium", "Recursion",
                        "Given an integer array `nums` of unique elements, return all possible subsets (the power set) without duplicates.",
                        "1 <= nums.length <= 10",
                        "[{\"input\":\"nums = [1,2,3]\",\"output\":\"[[],[1],[2],[1,2],[3],[1,3],[2,3],[1,2,3]]\",\"explanation\":\"Total 2^3 = 8 subsets.\"}]",
                        "import java.util.*;\n\nclass Solution {\n    public List<List<Integer>> subsets(int[] nums) {\n        // TODO: Use backtracking recursion\n        return new ArrayList<>();\n    }\n}",
                        "At each index, choose to include or skip the element, adding a copy of the current path to the result list.",
                        "[{\"input\":\"[1,2,3]\",\"expected\":\"8 subsets\"},{\"input\":\"[0]\",\"expected\":\"[[],[0]]\"}]",
                        "backtrack,add,remove,for"),

                problem("Coin Change", "coin-change", "Hard", "Dynamic Programming",
                        "You are given an integer array `coins` representing coin denominations and an integer `amount`. Return the fewest number of coins needed to make up that amount, or `-1` if impossible.",
                        "1 <= coins.length <= 12\n0 <= amount <= 10^4",
                        "[{\"input\":\"coins = [1,2,5], amount = 11\",\"output\":\"3\",\"explanation\":\"11 = 5 + 5 + 1\"},{\"input\":\"coins = [2], amount = 3\",\"output\":\"-1\",\"explanation\":\"Impossible.\"}]",
                        "import java.util.*;\n\nclass Solution {\n    public int coinChange(int[] coins, int amount) {\n        // TODO: Bottom-up dynamic programming table dp[0..amount]\n        return -1;\n    }\n}",
                        "Initialize dp[] with amount + 1, set dp[0] = 0, and transition dp[a] = Math.min(dp[a], 1 + dp[a - coin]).",
                        "[{\"input\":\"[1,2,5], 11\",\"expected\":\"3\"},{\"input\":\"[2], 3\",\"expected\":\"-1\"},{\"input\":\"[1], 0\",\"expected\":\"0\"}]",
                        "dp,Arrays.fill,Math.min,for")
        ));
    }

    private CodingProblem problem(String title, String slug, String difficulty, String category,
                                  String desc, String constraints, String examplesJson,
                                  String starter, String hints, String testCasesJson, String keywords) {
        CodingProblem p = new CodingProblem();
        p.setTitle(title);
        p.setSlug(slug);
        p.setDifficulty(difficulty);
        p.setCategory(category);
        p.setDescription(desc);
        p.setConstraintsText(constraints);
        p.setExamplesJson(examplesJson);
        p.setStarterCode(starter);
        p.setSolutionHints(hints);
        p.setTestCasesJson(testCasesJson);
        p.setExpectedKeywords(keywords);
        return p;
    }

    private void seedUsersAndSampleActivity() {
        JobRole javaRole = jobRoleRepository.findBySlug("java-developer").orElse(null);

        if (!userRepository.existsByEmailIgnoreCase("admin@prepai.dev")) {
            User admin = new User("PrepAI Admin", "admin@prepai.dev", passwordEncoder.encode("Admin@123"), Role.ADMIN);
            admin = userRepository.save(admin);
            UserProfile ap = new UserProfile(admin);
            ap.setTargetJobRole(javaRole);
            ap.setExperienceLevel("3–5 years");
            ap.setBio("Platform administrator managing question banks, coding challenges, and analytics.");
            ap.setSkills("Java, Spring Boot, PostgreSQL, System Design, AWS");
            profileRepository.save(ap);
        }

        if (!userRepository.existsByEmailIgnoreCase("student@prepai.dev")) {
            User student = new User("Aarav Sharma", "student@prepai.dev", passwordEncoder.encode("Student@123"), Role.STUDENT);
            student = userRepository.save(student);
            UserProfile sp = new UserProfile(student);
            sp.setTargetJobRole(javaRole);
            sp.setExperienceLevel("Fresher");
            sp.setEducation("B.Tech Computer Science");
            sp.setBio("Final-year CS student preparing for Java Full Stack Developer roles.");
            sp.setSkills("Java, Spring Boot, React, SQL, Git, OOP");
            sp.setGithubUrl("https://github.com/aarav-prepai");
            sp.setDailyGoalMinutes(90);
            profileRepository.save(sp);

            // Seed 2 completed sample mock interviews for dashboard & charts
            seedSampleInterview(student, javaRole, "Java Developer", "Fresher", "Intermediate", "Technical", 8.2, 4,
                    "Core Java", "What is the difference between == and .equals() in Java?",
                    "In Java, == compares object references while .equals() checks logical equality when overridden. Objects that are equal must share the same hashCode() so HashMap lookups work reliably.");
            seedSampleInterview(student, javaRole, "Full Stack Developer", "Fresher", "Beginner", "HR", 7.6, 2,
                    "HR", "Tell me about yourself and a project you built.",
                    "I am a Computer Science graduate focused on Java and React. Recently I built a task tracker using Spring Boot, PostgreSQL, and JWT authentication, reducing manual reporting time by 40%.");

            // Seed 1 sample resume analysis
            Resume resume = new Resume();
            resume.setUser(student);
            resume.setFileName("Aarav_Sharma_Java_Resume.pdf");
            resume.setContentType("application/pdf");
            resume.setFileSizeBytes(148200L);
            resume.setExtractedText("Aarav Sharma - Java Full Stack Developer. Skills: Java, Spring Boot, Hibernate, React, JavaScript, SQL, PostgreSQL, REST API, Git, Maven. Projects: Built an E-Commerce REST API with JWT security and PostgreSQL. Improved query latency by 30%. GitHub: github.com/aarav-prepai");
            resume.setDetectedSkills("Java, Spring Boot, Hibernate, React, JavaScript, SQL, PostgreSQL, REST API, Git, Maven, JWT");
            resume.setMissingSkills("Spring Security, JUnit, Multithreading, OOP");
            resume.setProjectsSummary("Detected project work inside the resume. Strong REST API and PostgreSQL ownership.");
            resume.setExperienceSummary("Strong academic project focus. Add internship or open-source metrics where applicable.");
            resume.setImprovementSuggestions("Add automated unit testing (JUnit/Mockito) highlights.||Explicitly mention Spring Security and Multithreading coursework.");
            resume.setRecommendedRoles("Java Developer, Full Stack Developer, Software Engineer");
            resume.setCompatibilityScore(82);
            resume.setAiMode("MOCK");
            resumeRepository.save(resume);

            // Seed 1 accepted coding submission
            final User seededStudent = student;
            codingProblemRepository.findBySlug("two-sum").ifPresent(p -> {
                CodingSubmission sub = new CodingSubmission();
                sub.setProblem(p);
                sub.setUser(seededStudent);
                sub.setLanguage("JAVA");
                sub.setSourceCode("import java.util.*;\nclass Solution {\n    public int[] twoSum(int[] nums, int target) {\n        Map<Integer, Integer> map = new HashMap<>();\n        for (int i = 0; i < nums.length; i++) {\n            int need = target - nums[i];\n            if (map.containsKey(need)) return new int[]{map.get(need), i};\n            map.put(nums[i], i);\n        }\n        return new int[]{};\n    }\n}");
                sub.setStatus("ACCEPTED");
                sub.setPassedTestCases(4);
                sub.setTotalTestCases(4);
                sub.setExecutionOutput("[MOCK_SANDBOX] All 4 test cases passed!");
                sub.setExecutionMode("MOCK_SANDBOX");
                sub.setRuntimeMs(14);
                sub.setMemoryKb(41200);
                codingSubmissionRepository.save(sub);
            });

            // Seed 1 active 7-day learning roadmap
            LearningRoadmapDto roadmap = roadmapService.generateRoadmap(
                    student.getId(), new LearningRoadmapDto.GenerateRoadmapRequest("Java Developer", 7)
            );
            if (roadmap.items().size() >= 2) {
                roadmapService.updateTopicStatus(student.getId(), roadmap.items().get(0).id(),
                        new LearningRoadmapDto.UpdateTopicStatusRequest("COMPLETED", "Reviewed JVM memory areas & Java 17 records."));
                roadmapService.updateTopicStatus(student.getId(), roadmap.items().get(1).id(),
                        new LearningRoadmapDto.UpdateTopicStatusRequest("IN_PROGRESS", "Practicing SOLID refactoring examples."));
            }
        }
    }

    private void seedSampleInterview(User user, JobRole jobRole, String roleName, String exp,
                                     String diff, String type, double score, int daysAgo,
                                     String tech, String questionText, String answerText) {
        InterviewSession s = new InterviewSession();
        s.setUser(user);
        s.setJobRole(jobRole);
        s.setRoleName(roleName);
        s.setExperienceLevel(exp);
        s.setDifficulty(diff);
        s.setInterviewType(type);
        s.setTotalQuestions(1);
        s.setAnsweredQuestions(1);
        s.setAverageScore(score);
        s.setStatus("COMPLETED");
        s.setSummaryFeedback("Strong clarity and solid conceptual framing. Keep adding measurable impact and edge cases.");
        s.setAiMode("MOCK");
        s.setCreatedAt(Instant.now().minus(daysAgo, ChronoUnit.DAYS));
        s.setCompletedAt(Instant.now().minus(daysAgo, ChronoUnit.DAYS));
        s = sessionRepository.save(s);

        InterviewQuestion q = new InterviewQuestion();
        q.setSession(s);
        q.setQuestionOrder(1);
        q.setTechnology(tech);
        q.setRoleName(roleName);
        q.setExperienceLevel(exp);
        q.setDifficulty(diff);
        q.setInterviewType(type);
        q.setQuestionText(questionText);
        q.setSampleAnswer(answerText);
        q.setExplanation("Core concept assessment.");
        q = questionRepository.save(q);

        CandidateAnswer a = new CandidateAnswer();
        a.setQuestion(q);
        a.setUser(user);
        a.setAnswerText(answerText);
        a.setInputMode("HR".equals(type) ? "SPEECH" : "TEXT");
        a = answerRepository.save(a);

        AiFeedback f = new AiFeedback();
        f.setCandidateAnswer(a);
        f.setScore(score);
        f.setStrengths("Clear structure and accurate terminology.||Relevant real-world example.");
        f.setWeaknesses("Could mention one edge case or trade-off.");
        f.setImprovementSuggestions("Add performance impact or testing details to stand out.");
        f.setIdealAnswer(answerText);
        f.setGrammarFeedback("Crisp phrasing and clean punctuation.");
        f.setFluencyScore(8.4);
        f.setStructureScore(8.5);
        f.setAiMode("MOCK");
        feedbackRepository.save(f);
    }
}
