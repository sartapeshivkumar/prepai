package com.prepai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestExecutionListeners;
import org.springframework.test.context.support.DependencyInjectionTestExecutionListener;
import org.springframework.test.context.web.ServletTestExecutionListener;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@TestExecutionListeners({
        ServletTestExecutionListener.class,
        DependencyInjectionTestExecutionListener.class
})
class PrepAiApiIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void healthAndJobRolesArePublic() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        mockMvc.perform(get("/api/job-roles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5));
    }

    @Test
    void protectedEndpointRejectsAnonymous() throws Exception {
        mockMvc.perform(get("/api/analytics"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void studentEndToEndWorkflowWorks() throws Exception {
        // 1. Login as seeded student
        MvcResult loginRes = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"student@prepai.dev\",\"password\":\"Student@123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();
        String token = objectMapper.readTree(loginRes.getResponse().getContentAsString()).path("token").asText();

        // 2. Verify analytics & profile load
        mockMvc.perform(get("/api/analytics").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalInterviewsCompleted").value(2));

        // 3. Create AI mock interview & submit answer
        MvcResult ivRes = mockMvc.perform(post("/api/interviews")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"roleName\":\"Java Developer\",\"experienceLevel\":\"Fresher\",\"difficulty\":\"Intermediate\",\"interviewType\":\"Technical\",\"questionCount\":2}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.questions.length()").value(2))
                .andReturn();
        JsonNode ivNode = objectMapper.readTree(ivRes.getResponse().getContentAsString());
        long sessionId = ivNode.path("id").asLong();
        long questionId = ivNode.path("questions").path(0).path("id").asLong();

        mockMvc.perform(post("/api/interviews/" + sessionId + "/questions/" + questionId + "/answer")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"answerText\":\"In Java, == compares references while equals compares logical equality. For example, HashMap relies on hashCode and equals contracts to locate keys accurately.\",\"inputMode\":\"TEXT\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.score").isNumber())
                .andExpect(jsonPath("$.idealAnswer").isNotEmpty());

        // 4. Upload resume & compare JD
        MockMultipartFile file = new MockMultipartFile("file", "sample.txt", "text/plain",
                "Java Developer skilled in Java, Spring Boot, Hibernate, PostgreSQL, REST API, Docker, Git. Built projects improving performance by 40%.".getBytes());
        MvcResult resumeRes = mockMvc.perform(multipart("/api/resumes/analyze")
                        .file(file)
                        .param("targetRole", "Java Developer")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.compatibilityScore").isNumber())
                .andReturn();
        long resumeId = objectMapper.readTree(resumeRes.getResponse().getContentAsString()).path("id").asLong();

        mockMvc.perform(post("/api/resumes/" + resumeId + "/compare-jd")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jobDescription\":\"Looking for a Java Developer experienced with Spring Boot, PostgreSQL, Docker, Kubernetes, and Kafka.\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.jdMatchScore").isNumber());

        // 5. Coding practice submit (mock sandbox)
        mockMvc.perform(post("/api/coding/problems/1/submit")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"language\":\"JAVA\",\"sourceCode\":\"import java.util.*; class Solution { public int[] twoSum(int[] nums, int target) { Map<Integer,Integer> m = new HashMap<>(); for (int i=0;i<nums.length;i++) { if (m.containsKey(target-nums[i])) return new int[]{m.get(target-nums[i]),i}; m.put(nums[i],i); } return new int[]{}; } }\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.executionMode").value("MOCK_SANDBOX"))
                .andExpect(jsonPath("$.status").value("ACCEPTED"));

        // 6. Communication speech evaluation
        mockMvc.perform(post("/api/communication/evaluate")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"questionText\":\"Tell me about a challenging project.\",\"transcript\":\"During my final semester project, our goal was to build a REST API. I implemented caching and indexing with PostgreSQL, and as a result response latency improved by 35 percent.\",\"durationSeconds\":30}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.overallScore").isNumber());

        // 7. Student cannot access admin endpoints
        mockMvc.perform(get("/api/admin/stats").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanAccessPlatformStats() throws Exception {
        MvcResult loginRes = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@prepai.dev\",\"password\":\"Admin@123\"}"))
                .andExpect(status().isOk())
                .andReturn();
        String token = objectMapper.readTree(loginRes.getResponse().getContentAsString()).path("token").asText();

        mockMvc.perform(get("/api/admin/stats").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalUsers").isNumber())
                .andExpect(jsonPath("$.totalCodingProblems").value(7));
    }
}
