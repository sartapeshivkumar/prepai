package com.prepai.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.prepai.config.AppProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.*;

/**
 * Unified AI integration layer.
 * - Uses configured LLM API (OpenAI-compatible or Gemini) when AI_API_KEY is supplied via environment variables.
 * - Automatically falls back to a comprehensive deterministic Mock AI Service when credentials are unavailable.
 */
@Service
public class AiProviderService {

    private static final Logger log = LoggerFactory.getLogger(AiProviderService.class);

    public record GeneratedQuestion(
            String technology,
            String difficulty,
            String interviewType,
            String questionText,
            String sampleAnswer,
            String explanation
    ) {}

    public record EvaluatedAnswer(
            double score,
            List<String> strengths,
            List<String> weaknesses,
            List<String> improvementSuggestions,
            String idealAnswer,
            String grammarFeedback,
            double fluencyScore,
            double structureScore,
            String aiMode
    ) {}

    private final AppProperties appProperties;
    private final ObjectMapper objectMapper;
    private volatile HttpClient httpClient;

    private static final Map<String, List<GeneratedQuestion>> QUESTION_LIBRARY = new LinkedHashMap<>();

    static {
        QUESTION_LIBRARY.put("Core Java", List.of(
                new GeneratedQuestion("Core Java", "Beginner", "Technical",
                        "What is the difference between == and .equals() in Java? How does hashCode() relate to equals()?",
                        "In Java, == compares object references (memory addresses) for objects and actual values for primitives. The .equals() method compares logical equality when overridden (e.g., String, Integer). By contract, if two objects are equal according to equals(), they must return the same hashCode(). Breaking this contract causes incorrect behavior in hash-based collections like HashMap and HashSet.",
                        "Interviewers test this to verify understanding of object identity, equality contracts, and how hash-based collections locate keys."),
                new GeneratedQuestion("Core Java", "Intermediate", "Technical",
                        "Why are Strings immutable in Java, and when should you use StringBuilder instead of String concatenation?",
                        "Strings are immutable for security (safe for class loading, network URLs, credentials), thread safety, caching of hashCode, and memory savings via the String Pool. Inside loops or heavy transformations, repeated String concatenation allocates many temporary objects; StringBuilder mutates an internal char/byte buffer in place for O(n) amortized performance.",
                        "Demonstrates memory model awareness, performance thinking, and Java runtime internals."),
                new GeneratedQuestion("Core Java", "Advanced", "Technical",
                        "Explain the JVM memory areas (Heap, Stack, Metaspace) and how G1GC manages garbage collection pauses.",
                        "Each thread gets its own Stack storing frames, local variables, and references. The Heap stores object instances shared across threads, while Metaspace stores class metadata in native memory. G1GC divides the heap into equal-sized regions (Eden, Survivor, Old, Humongous) and prioritizes collecting regions with the most garbage first to meet a configurable pause-time goal (-XX:MaxGCPauseMillis).",
                        "Tests deep production Java knowledge essential for tuning latency-sensitive services.")
        ));

        QUESTION_LIBRARY.put("OOP Concepts", List.of(
                new GeneratedQuestion("OOP Concepts", "Beginner", "Technical",
                        "Explain the four pillars of OOP with practical examples from a Spring Boot or e-commerce application.",
                        "Encapsulation hides internal state behind validated getters/setters (e.g., Order entity protecting status transitions). Abstraction exposes contracts via interfaces like PaymentGateway without exposing provider details. Inheritance lets specialized classes share common behavior (e.g., BaseEntity with audit timestamps). Polymorphism allows calling paymentGateway.charge() seamlessly for Stripe or PayPal implementations.",
                        "Concrete domain examples separate strong answers from textbook definitions."),
                new GeneratedQuestion("OOP Concepts", "Intermediate", "Technical",
                        "Compare abstract classes and interfaces in Java 17+. When would you choose composition over inheritance?",
                        "Interfaces define contracts, support multiple inheritance of type, and can include default, static, and private helper methods, but cannot hold instance fields. Abstract classes can declare state and constructors for closely related classes. Favor composition over inheritance when modeling 'has-a' capabilities to keep coupling loose, avoid fragile base-class bugs, and enable runtime behavior swapping.",
                        "Evaluates SOLID design instincts and modern Java fluency.")
        ));

        QUESTION_LIBRARY.put("Collections", List.of(
                new GeneratedQuestion("Collections", "Intermediate", "Technical",
                        "How does HashMap work internally in Java 8+, including collision handling and treeification?",
                        "HashMap computes a spread hash of the key and maps it to a bucket index using (n - 1) & hash. Collisions chain entries as a linked list inside the bucket. Starting in Java 8, when a bucket exceeds TREEIFY_THRESHOLD (8) and table capacity is at least 64, the list converts into a red-black tree to guarantee O(log n) worst-case lookup instead of O(n). When load factor (0.75) is exceeded, the array doubles and rehashes.",
                        "Classic backend interview question testing data structure internals."),
                new GeneratedQuestion("Collections", "Beginner", "Technical",
                        "When would you choose ArrayList vs LinkedList, and HashSet vs TreeSet?",
                        "ArrayList provides O(1) random access and better CPU cache locality, making it faster than LinkedList for most workloads. LinkedList helps only with frequent O(1) head/tail insertions or iterator removals. HashSet gives O(1) average lookup with no ordering, whereas TreeSet maintains sorted order in O(log n) using a red-black tree.",
                        "Measures ability to match collections to real access patterns.")
        ));

        QUESTION_LIBRARY.put("Exception Handling", List.of(
                new GeneratedQuestion("Exception Handling", "Beginner", "Technical",
                        "What is the difference between checked and unchecked exceptions, and how does try-with-resources work?",
                        "Checked exceptions (subclasses of Exception excluding RuntimeException) must be declared or caught at compile time, representing recoverable conditions like IOException. Unchecked exceptions (RuntimeException) represent programming errors such as NullPointerException or IllegalArgumentException. try-with-resources automatically closes any resource implementing AutoCloseable in reverse order, preventing resource leaks and preserving suppressed exceptions.",
                        "Checks clean error handling and resource safety habits.")
        ));

        QUESTION_LIBRARY.put("Multithreading", List.of(
                new GeneratedQuestion("Multithreading", "Intermediate", "Technical",
                        "Explain synchronized vs ReentrantLock vs volatile in Java, and how deadlocks can be prevented.",
                        "volatile guarantees visibility and ordering across threads via memory barriers, without atomicity for compound operations. synchronized acquires an intrinsic monitor lock for mutual exclusion and visibility. ReentrantLock adds tryLock(), timed waits, interruptible locking, and fair queuing. Deadlocks are prevented by imposing a global lock acquisition order, using lock timeouts, or minimizing nested locks.",
                        "Core concurrency question for backend Java developers."),
                new GeneratedQuestion("Multithreading", "Advanced", "Technical",
                        "How does CompletableFuture improve asynchronous pipelines compared to raw Thread and Future?",
                        "Traditional Future.get() blocks the calling thread and lacks chaining. CompletableFuture lets you compose non-blocking stages (thenApply, thenCompose, thenCombine), handle errors declaratively (exceptionally, handle), and route I/O tasks to a dedicated ExecutorService so the common ForkJoinPool is not starved.",
                        "Evaluates modern async Java design.")
        ));

        QUESTION_LIBRARY.put("JDBC", List.of(
                new GeneratedQuestion("JDBC", "Beginner", "Technical",
                        "Why should you always use PreparedStatement instead of Statement in JDBC, and how does connection pooling help?",
                        "PreparedStatement precompiles SQL and binds parameters safely, preventing SQL injection and improving query plan reuse. Connection pooling (e.g., HikariCP) reuses open TCP/DB sessions across requests instead of paying the expensive handshake cost per query.",
                        "Focuses on security fundamentals and database throughput.")
        ));

        QUESTION_LIBRARY.put("SQL", List.of(
                new GeneratedQuestion("SQL", "Beginner", "Technical",
                        "Explain INNER JOIN vs LEFT JOIN, WHERE vs HAVING, and how indexes speed up reads.",
                        "INNER JOIN returns only matching rows from both tables; LEFT JOIN returns all left rows plus matched right rows (NULL if unmatched). WHERE filters rows before GROUP BY, while HAVING filters grouped aggregates after GROUP BY. Indexes (typically B-Trees) let PostgreSQL locate rows in O(log n) instead of scanning every page, trading extra write/storage overhead for much faster reads.",
                        "Tests essential relational querying and performance literacy."),
                new GeneratedQuestion("SQL", "Intermediate", "Technical",
                        "What are database transactions and ACID properties? How would you optimize a slow SQL query?",
                        "ACID guarantees Atomicity (all-or-nothing), Consistency (invariants preserved), Isolation (concurrent transaction visibility levels), and Durability (committed writes survive crashes). To optimize a slow query: inspect EXPLAIN ANALYZE, verify selective indexes (including composite column order), remove SELECT *, avoid wrapping indexed columns in functions, and eliminate N+1 queries.",
                        "Strong real-world database troubleshooting question.")
        ));

        QUESTION_LIBRARY.put("Spring Boot", List.of(
                new GeneratedQuestion("Spring Boot", "Intermediate", "Technical",
                        "Explain Dependency Injection, Inversion of Control, and how Spring Boot auto-configuration works.",
                        "IoC transfers object creation and lifecycle wiring to the Spring container. DI supplies collaborators (preferably via constructor injection for immutability and testability). Spring Boot auto-configuration inspects the classpath, beans, and properties using @Conditional annotations to wire sensible defaults like DataSource, DispatcherServlet, and Jackson automatically.",
                        "Foundational Spring Boot architecture question."),
                new GeneratedQuestion("Spring Boot", "Advanced", "Technical",
                        "How do you secure a Spring Boot REST API with JWT and handle exceptions globally?",
                        "Configure a stateless SecurityFilterChain (SessionCreationPolicy.STATELESS), add a custom OncePerRequestFilter that validates the Bearer JWT signature and expiry and populates SecurityContextHolder, hash passwords with BCryptPasswordEncoder, and enforce RBAC using requestMatchers and @PreAuthorize. Combine this with @RestControllerAdvice to map domain and validation exceptions to structured HTTP responses.",
                        "Directly reflects production API design practices.")
        ));

        QUESTION_LIBRARY.put("Hibernate", List.of(
                new GeneratedQuestion("Hibernate", "Intermediate", "Technical",
                        "What is the N+1 query problem in Hibernate/JPA, and how do you solve it?",
                        "The N+1 problem happens when fetching N parent entities executes 1 query, and then lazily accessing a child collection triggers N additional queries. Solve it using JPQL JOIN FETCH, @EntityGraph, batch fetching (@BatchSize), or DTO projections tailored to the endpoint.",
                        "One of the most frequent ORM performance interview questions.")
        ));

        QUESTION_LIBRARY.put("REST APIs", List.of(
                new GeneratedQuestion("REST APIs", "Intermediate", "Technical",
                        "What makes an API truly RESTful, what is idempotency, and which HTTP status codes should you use?",
                        "REST models resources as nouns with stateless requests and uniform HTTP verbs. GET, PUT, and DELETE are idempotent (repeating produces the same server state); POST typically is not unless guarded by an idempotency key. Use 200 OK, 201 Created, 204 No Content, 400 Bad Request, 401 Unauthorized, 403 Forbidden, 404 Not Found, 409 Conflict, and 500 Internal Server Error accurately.",
                        "Assesses clean API contract design.")
        ));

        QUESTION_LIBRARY.put("React.js", List.of(
                new GeneratedQuestion("React.js", "Beginner", "Technical",
                        "Explain the difference between state and props, and how useEffect cleanup works.",
                        "Props are read-only inputs passed from parent to child, while state is mutable data owned by a component that triggers re-renders on update. Returning a cleanup function from useEffect lets React cancel subscriptions, timers, or AbortControllers before re-running the effect or unmounting the component, preventing memory leaks and stale updates.",
                        "Core React mental model check."),
                new GeneratedQuestion("React.js", "Intermediate", "Technical",
                        "How does React reconciliation work, why are stable keys important in lists, and when should you use useMemo/useCallback?",
                        "React diffs the virtual DOM tree using component types and list keys to update only changed DOM nodes. Using array indices as keys breaks state alignment when items reorder or delete. Use useMemo and useCallback selectively to stabilize expensive calculations or props passed to memoized children—not blindly on every expression.",
                        "Separates practical React engineers from beginners.")
        ));

        QUESTION_LIBRARY.put("JavaScript", List.of(
                new GeneratedQuestion("JavaScript", "Intermediate", "Technical",
                        "Explain closures, the JavaScript event loop, microtasks vs macrotasks, and Promises.",
                        "A closure lets an inner function retain access to variables from its lexical outer scope even after the outer function returns. The event loop drains the call stack, then flushes the entire microtask queue (Promise callbacks, queueMicrotask) before executing the next macrotask (setTimeout, I/O callbacks). async/await is syntactic sugar over Promises.",
                        "Evaluates deep understanding of JavaScript runtime execution.")
        ));

        QUESTION_LIBRARY.put("HTML and CSS", List.of(
                new GeneratedQuestion("HTML and CSS", "Beginner", "Technical",
                        "Compare Flexbox and CSS Grid, and explain semantic HTML accessibility benefits.",
                        "Flexbox excels at one-dimensional layouts (rows or columns), while CSS Grid handles two-dimensional page structures with rows and columns simultaneously. Semantic elements like <header>, <nav>, <main>, <article>, and <button> improve SEO, keyboard navigation, and screen-reader landmark announcements.",
                        "Tests responsive layout fluency and accessibility awareness.")
        ));

        QUESTION_LIBRARY.put("Data Structures and Algorithms", List.of(
                new GeneratedQuestion("Data Structures and Algorithms", "Intermediate", "Technical",
                        "How would you detect a cycle in a linked list in O(1) space, and how do you solve Two Sum in O(n) time?",
                        "Use Floyd's Tortoise and Hare algorithm with slow (1 step) and fast (2 steps) pointers: if a cycle exists, they inevitably meet in O(n) time and O(1) space. For Two Sum, iterate through the array storing value->index in a HashMap; before inserting x, check if target - x already exists for O(n) time and O(n) space.",
                        "Demonstrates classic pattern recognition (two pointers & hashing)."),
                new GeneratedQuestion("Data Structures and Algorithms", "Advanced", "Coding",
                        "Explain when to apply dynamic programming vs greedy algorithms with a concrete example.",
                        "Greedy algorithms make the locally optimal choice hoping it yields a global optimum (e.g., interval scheduling). When greedy fails because local choices constrain future subproblems—like 0/1 Knapsack or Coin Change with arbitrary denominations—dynamic programming solves overlapping subproblems with optimal substructure using memoization or tabulation.",
                        "Tests algorithmic trade-off reasoning.")
        ));

        QUESTION_LIBRARY.put("HR", List.of(
                new GeneratedQuestion("HR", "Beginner", "HR",
                        "Tell me about yourself and why you are interested in this role.",
                        "Structure your answer with Present-Past-Future: start with your current focus/degree and strongest technical skill, highlight 1–2 relevant projects with measurable impact, and connect your motivation directly to what this role and company build. Keep it crisp (60–90 seconds).",
                        "First-impression question checking clarity, relevance, and confidence."),
                new GeneratedQuestion("HR", "Intermediate", "HR",
                        "Tell me about a time you disagreed with a teammate or received critical feedback. How did you handle it?",
                        "Use the STAR method (Situation, Task, Action, Result): focus on objective evidence rather than blame, explain how you listened to the other perspective, proposed a testable compromise or applied the feedback, and describe the positive outcome for the project and team.",
                        "Assesses collaboration, maturity, and ownership.")
        ));

        QUESTION_LIBRARY.put("Behavioral", List.of(
                new GeneratedQuestion("Behavioral", "Intermediate", "Behavioral",
                        "Describe the most challenging technical bug or project deadline you faced and how you resolved it.",
                        "Walk through the specific Situation and stakes, your diagnostic approach (logs, reproduction, isolating root cause), the Action you took to fix and prevent regression, and quantify the Result (e.g., reduced latency or met launch deadline cleanly).",
                        "Evaluates structured problem-solving under pressure."),
                new GeneratedQuestion("Behavioral", "Beginner", "Behavioral",
                        "What are your biggest strengths and one area you are actively improving?",
                        "Pair each strength with a brief proof point (e.g., debugging systematically or writing clear API docs). For your growth area, pick a real, non-fatal skill (such as system design scale estimates or public speaking) and describe concrete steps you are taking right now to improve.",
                        "Looks for self-awareness and growth mindset.")
        ));
    }

    public AiProviderService(AppProperties appProperties, ObjectMapper objectMapper) {
        this.appProperties = appProperties;
        this.objectMapper = objectMapper;
    }

    private HttpClient getHttpClient() {
        HttpClient client = this.httpClient;
        if (client == null) {
            synchronized (this) {
                client = this.httpClient;
                if (client == null) {
                    client = HttpClient.newBuilder()
                            .connectTimeout(Duration.ofSeconds(10))
                            .build();
                    this.httpClient = client;
                }
            }
        }
        return client;
    }

    public String getActiveMode() {
        return appProperties.getAi().isLiveConfigured() ? "LIVE" : "MOCK";
    }

    public List<GeneratedQuestion> generateQuestions(String roleName, String experienceLevel,
                                                     String difficulty, String interviewType,
                                                     String technologyOverride, int count) {
        if (appProperties.getAi().isLiveConfigured()) {
            try {
                String prompt = String.format(
                        "Generate %d interview questions in JSON array format with keys: technology, difficulty, interviewType, questionText, sampleAnswer, explanation. " +
                        "Role: %s, Experience: %s, Difficulty: %s, Type: %s, Technology: %s. Return ONLY the JSON array.",
                        count, roleName, experienceLevel, difficulty, interviewType,
                        technologyOverride == null ? "role-relevant" : technologyOverride
                );
                String raw = callOpenAiCompatible(prompt);
                if (raw != null) {
                    List<GeneratedQuestion> parsed = parseQuestionsJson(raw, difficulty, interviewType);
                    if (!parsed.isEmpty()) return parsed;
                }
            } catch (Exception e) {
                log.warn("Live AI question generation failed; falling back to Mock AI: {}", e.getMessage());
            }
        }
        return mockGenerateQuestions(roleName, experienceLevel, difficulty, interviewType, technologyOverride, count);
    }

    public EvaluatedAnswer evaluateAnswer(String questionText, String sampleAnswer,
                                          String candidateAnswer, String interviewType) {
        if (appProperties.getAi().isLiveConfigured()) {
            try {
                String prompt = String.format(
                        "Evaluate this interview answer and respond ONLY with a JSON object having keys: " +
                        "score (number 0-10), strengths (string array), weaknesses (string array), improvementSuggestions (string array), " +
                        "idealAnswer (string), grammarFeedback (string), fluencyScore (0-10), structureScore (0-10). " +
                        "Question (%s): %s\nReference Answer: %s\nCandidate Answer: %s",
                        interviewType, questionText, sampleAnswer == null ? "" : sampleAnswer, candidateAnswer
                );
                String raw = callOpenAiCompatible(prompt);
                if (raw != null) {
                    EvaluatedAnswer parsed = parseEvaluationJson(raw);
                    if (parsed != null) return parsed;
                }
            } catch (Exception e) {
                log.warn("Live AI evaluation failed; falling back to Mock AI: {}", e.getMessage());
            }
        }
        return mockEvaluateAnswer(questionText, sampleAnswer, candidateAnswer, interviewType);
    }

    private List<GeneratedQuestion> mockGenerateQuestions(String roleName, String experienceLevel,
                                                          String difficulty, String interviewType,
                                                          String technologyOverride, int count) {
        List<GeneratedQuestion> pool = new ArrayList<>();

        if (technologyOverride != null && !technologyOverride.isBlank() && QUESTION_LIBRARY.containsKey(technologyOverride)) {
            pool.addAll(QUESTION_LIBRARY.get(technologyOverride));
        } else if ("HR".equalsIgnoreCase(interviewType)) {
            pool.addAll(QUESTION_LIBRARY.get("HR"));
            pool.addAll(QUESTION_LIBRARY.get("Behavioral"));
        } else if ("Behavioral".equalsIgnoreCase(interviewType)) {
            pool.addAll(QUESTION_LIBRARY.get("Behavioral"));
            pool.addAll(QUESTION_LIBRARY.get("HR"));
        } else if ("Coding".equalsIgnoreCase(interviewType)) {
            pool.addAll(QUESTION_LIBRARY.get("Data Structures and Algorithms"));
            pool.addAll(QUESTION_LIBRARY.get("Collections"));
            pool.addAll(QUESTION_LIBRARY.get("JavaScript"));
        } else {
            String roleLower = (roleName == null ? "" : roleName).toLowerCase(Locale.ROOT);
            if (roleLower.contains("react")) {
                pool.addAll(QUESTION_LIBRARY.get("React.js"));
                pool.addAll(QUESTION_LIBRARY.get("JavaScript"));
                pool.addAll(QUESTION_LIBRARY.get("HTML and CSS"));
                pool.addAll(QUESTION_LIBRARY.get("REST APIs"));
            } else if (roleLower.contains("python")) {
                pool.addAll(QUESTION_LIBRARY.get("Data Structures and Algorithms"));
                pool.addAll(QUESTION_LIBRARY.get("SQL"));
                pool.addAll(QUESTION_LIBRARY.get("REST APIs"));
                pool.addAll(QUESTION_LIBRARY.get("OOP Concepts"));
            } else if (roleLower.contains("full stack")) {
                pool.addAll(QUESTION_LIBRARY.get("Spring Boot"));
                pool.addAll(QUESTION_LIBRARY.get("React.js"));
                pool.addAll(QUESTION_LIBRARY.get("SQL"));
                pool.addAll(QUESTION_LIBRARY.get("REST APIs"));
                pool.addAll(QUESTION_LIBRARY.get("Core Java"));
                pool.addAll(QUESTION_LIBRARY.get("JavaScript"));
            } else if (roleLower.contains("software engineer")) {
                pool.addAll(QUESTION_LIBRARY.get("Data Structures and Algorithms"));
                pool.addAll(QUESTION_LIBRARY.get("OOP Concepts"));
                pool.addAll(QUESTION_LIBRARY.get("SQL"));
                pool.addAll(QUESTION_LIBRARY.get("Multithreading"));
                pool.addAll(QUESTION_LIBRARY.get("REST APIs"));
            } else {
                pool.addAll(QUESTION_LIBRARY.get("Core Java"));
                pool.addAll(QUESTION_LIBRARY.get("OOP Concepts"));
                pool.addAll(QUESTION_LIBRARY.get("Collections"));
                pool.addAll(QUESTION_LIBRARY.get("Spring Boot"));
                pool.addAll(QUESTION_LIBRARY.get("Hibernate"));
                pool.addAll(QUESTION_LIBRARY.get("SQL"));
                pool.addAll(QUESTION_LIBRARY.get("Multithreading"));
                pool.addAll(QUESTION_LIBRARY.get("Exception Handling"));
            }
        }

        // Prioritize requested difficulty slightly without losing variety
        pool.sort(Comparator.comparingInt(q -> q.difficulty().equalsIgnoreCase(difficulty) ? 0 : 1));

        List<GeneratedQuestion> result = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            if (i < pool.size()) {
                GeneratedQuestion base = pool.get(i);
                result.add(new GeneratedQuestion(
                        base.technology(),
                        difficulty != null && !difficulty.isBlank() ? difficulty : base.difficulty(),
                        interviewType != null && !interviewType.isBlank() ? interviewType : base.interviewType(),
                        base.questionText(),
                        base.sampleAnswer(),
                        base.explanation()
                ));
            } else {
                String tech = technologyOverride != null && !technologyOverride.isBlank() ? technologyOverride : roleName;
                result.add(new GeneratedQuestion(
                        tech,
                        difficulty == null ? "Intermediate" : difficulty,
                        interviewType == null ? "Technical" : interviewType,
                        "Walk through a real-world " + tech + " design or debugging scenario you handled for a " +
                                experienceLevel + " role (" + difficulty + " level). What trade-offs did you make?",
                        "Outline the requirements and constraints clearly, compare at least two implementation options, explain why you selected your approach, and quantify how you tested, monitored, or improved the solution.",
                        "Scenario-based prompts reveal practical engineering judgment beyond memorized definitions."
                ));
            }
        }
        return result;
    }

    private EvaluatedAnswer mockEvaluateAnswer(String questionText, String sampleAnswer,
                                               String candidateAnswer, String interviewType) {
        String answer = candidateAnswer == null ? "" : candidateAnswer.trim();
        String[] words = answer.isEmpty() ? new String[0] : answer.split("\\s+");
        int wordCount = words.length;

        // Extract meaningful keywords from sampleAnswer to evaluate conceptual overlap
        Set<String> referenceTerms = extractKeyTerms(sampleAnswer + " " + questionText);
        String lowerAnswer = answer.toLowerCase(Locale.ROOT);
        int matched = 0;
        for (String term : referenceTerms) {
            if (lowerAnswer.contains(term)) matched++;
        }
        double coverage = referenceTerms.isEmpty() ? 0.5 : (double) matched / Math.min(referenceTerms.size(), 10);
        coverage = Math.min(1.0, coverage);

        double lengthScore = wordCount >= 70 ? 1.0 : (wordCount >= 35 ? 0.8 : (wordCount >= 18 ? 0.58 : 0.35));
        boolean hasStructure = lowerAnswer.contains("first") || lowerAnswer.contains("because")
                || lowerAnswer.contains("example") || lowerAnswer.contains("for instance")
                || lowerAnswer.contains("situation") || lowerAnswer.contains("result")
                || lowerAnswer.contains("however") || lowerAnswer.contains("therefore");

        double rawScore = 3.0 + (coverage * 4.2) + (lengthScore * 2.0) + (hasStructure ? 0.6 : 0.0);
        double score = Math.round(Math.max(2.0, Math.min(9.8, rawScore)) * 10.0) / 10.0;

        List<String> strengths = new ArrayList<>();
        List<String> weaknesses = new ArrayList<>();
        List<String> suggestions = new ArrayList<>();

        if (coverage >= 0.45) {
            strengths.add("Covered key technical/domain concepts relevant to the question.");
        } else {
            weaknesses.add("Several core concepts expected in a strong answer were missing.");
            suggestions.add("Revisit the ideal answer and explicitly address the main trade-offs and terminology.");
        }
        if (wordCount >= 35) {
            strengths.add("Provided a sufficiently detailed explanation (" + wordCount + " words).");
        } else {
            weaknesses.add("Answer is brief (" + wordCount + " words) and lacks supporting depth.");
            suggestions.add("Aim for 45–120 words with a clear definition, reasoning, and one concrete example.");
        }
        if (hasStructure) {
            strengths.add("Good logical flow with clear connectors or example framing.");
        } else {
            weaknesses.add("Could be structured more clearly using bulleted steps or an example.");
            suggestions.add("Use a 'Concept → Why it matters → Real example' (or STAR for HR/Behavioral) structure.");
        }
        if (strengths.isEmpty()) strengths.add("Attempted the question directly and kept focus on the prompt.");
        if (weaknesses.isEmpty()) weaknesses.add("Adding measurable impact or edge cases would elevate this from good to standout.");
        if (suggestions.isEmpty()) suggestions.add("Mention one production edge case or performance consideration to stand out.");

        String grammarFeedback = (Character.isUpperCase(answer.charAt(0)) && (answer.endsWith(".") || answer.endsWith("!") || answer.endsWith("?")))
                ? "Sentence casing and punctuation look clean. Keep sentences concise for maximum clarity."
                : "Start with a capital letter and end statements with clear punctuation to improve readability.";

        double fluencyScore = Math.round(Math.min(10.0, Math.max(4.0, 5.5 + lengthScore * 2.5 + (hasStructure ? 1.2 : 0.0))) * 10.0) / 10.0;
        double structureScore = Math.round(Math.min(10.0, Math.max(4.0, (hasStructure ? 8.3 : 6.0) + coverage * 1.3)) * 10.0) / 10.0;

        String ideal = (sampleAnswer != null && !sampleAnswer.isBlank())
                ? sampleAnswer
                : "Define the core concept clearly, explain how it behaves under real-world constraints, and conclude with a concrete example or measurable result.";

        return new EvaluatedAnswer(score, strengths, weaknesses, suggestions, ideal, grammarFeedback, fluencyScore, structureScore, "MOCK");
    }

    private Set<String> extractKeyTerms(String text) {
        if (text == null) return Set.of();
        Set<String> stop = Set.of("the", "and", "for", "that", "with", "this", "from", "are", "was", "were",
                "have", "has", "been", "when", "what", "why", "how", "your", "into", "more", "than", "also",
                "like", "can", "will", "should", "would", "about", "using", "used", "only", "most", "such");
        Set<String> terms = new LinkedHashSet<>();
        for (String w : text.toLowerCase(Locale.ROOT).split("[^a-z0-9]+")) {
            if (w.length() >= 4 && !stop.contains(w)) {
                terms.add(w);
            }
        }
        return terms;
    }

    public List<String> getAvailableTechnologies() {
        return List.of(
                "Core Java", "OOP Concepts", "Collections", "Exception Handling",
                "Multithreading", "JDBC", "SQL", "Spring Boot", "Hibernate",
                "REST APIs", "React.js", "JavaScript", "HTML and CSS",
                "Data Structures and Algorithms"
        );
    }

    private String callOpenAiCompatible(String userPrompt) throws Exception {
        AppProperties.Ai ai = appProperties.getAi();
        Map<String, Object> payload = Map.of(
                "model", ai.getModel(),
                "messages", List.of(
                        Map.of("role", "system", "content", "You are PrepAI, a senior software engineering interviewer and career coach."),
                        Map.of("role", "user", "content", userPrompt)
                ),
                "temperature", 0.4
        );
        String body = objectMapper.writeValueAsString(payload);
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(ai.getApiUrl()))
                .header("Authorization", "Bearer " + ai.getApiKey())
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(25))
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        HttpResponse<String> resp = getHttpClient().send(req, HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() < 200 || resp.statusCode() >= 300) {
            log.warn("AI API returned HTTP {}", resp.statusCode());
            return null;
        }
        JsonNode root = objectMapper.readTree(resp.body());
        return root.path("choices").path(0).path("message").path("content").asText(null);
    }

    private List<GeneratedQuestion> parseQuestionsJson(String raw, String difficulty, String interviewType) throws Exception {
        String cleaned = stripCodeFence(raw);
        JsonNode arr = objectMapper.readTree(cleaned);
        if (!arr.isArray()) return List.of();
        List<GeneratedQuestion> list = new ArrayList<>();
        for (JsonNode n : arr) {
            list.add(new GeneratedQuestion(
                    n.path("technology").asText("General"),
                    n.path("difficulty").asText(difficulty),
                    n.path("interviewType").asText(interviewType),
                    n.path("questionText").asText(""),
                    n.path("sampleAnswer").asText(""),
                    n.path("explanation").asText("")
            ));
        }
        return list;
    }

    private EvaluatedAnswer parseEvaluationJson(String raw) throws Exception {
        JsonNode n = objectMapper.readTree(stripCodeFence(raw));
        return new EvaluatedAnswer(
                n.path("score").asDouble(6.5),
                readStringList(n.path("strengths")),
                readStringList(n.path("weaknesses")),
                readStringList(n.path("improvementSuggestions")),
                n.path("idealAnswer").asText(""),
                n.path("grammarFeedback").asText(""),
                n.path("fluencyScore").asDouble(7.0),
                n.path("structureScore").asDouble(7.0),
                "LIVE"
        );
    }

    private List<String> readStringList(JsonNode node) {
        List<String> out = new ArrayList<>();
        if (node != null && node.isArray()) {
            node.forEach(item -> out.add(item.asText()));
        }
        return out;
    }

    private String stripCodeFence(String raw) {
        String trimmed = raw.trim();
        if (trimmed.startsWith("```")) {
            int firstNewline = trimmed.indexOf('\n');
            if (firstNewline > 0) trimmed = trimmed.substring(firstNewline + 1);
            if (trimmed.endsWith("```")) trimmed = trimmed.substring(0, trimmed.length() - 3);
        }
        return trimmed.trim();
    }
}
