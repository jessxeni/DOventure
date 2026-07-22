package com.example.app.score;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class ScoreControllerTest {
    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    private String loginAndGetToken(String username, String password) throws Exception {
        String body = mockMvc.perform(post("/api/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body).get("token").asText();
    }

    private JsonNode getMyScore(String token) throws Exception {
        String body = mockMvc.perform(get("/api/score/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body);
    }

    @Test
    void meEndpointReturnsConsistentScoreRankAndTotalUsers() throws Exception {
        JsonNode me = getMyScore(loginAndGetToken("test1", "test1"));

        int score = me.get("score").asInt();
        int rank = me.get("rank").asInt();
        int totalUsers = me.get("totalUsers").asInt();

        assertThat(score).isGreaterThanOrEqualTo(0);
        assertThat(totalUsers).isGreaterThanOrEqualTo(2);
        assertThat(rank).isBetween(1, totalUsers);

        // test2 carries a higher seeded score than test1, so it must rank ahead of test1
        JsonNode other = getMyScore(loginAndGetToken("test2", "test2"));
        assertThat(other.get("score").asInt()).isGreaterThan(score);
        assertThat(other.get("rank").asInt()).isLessThan(rank);
        assertThat(other.get("totalUsers").asInt()).isEqualTo(totalUsers);
    }

    @Test
    void meEndpointRejectsMissingToken() throws Exception {
        mockMvc.perform(get("/api/score/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void achievementsEndpointReflectsUserScoreThresholds() throws Exception {
        String token = loginAndGetToken("test1", "test1");
        int score = getMyScore(token).get("score").asInt();

        String body = mockMvc.perform(get("/api/score/achievements").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        Map<String, JsonNode> byId = new HashMap<>();
        for (JsonNode node : objectMapper.readTree(body)) {
            byId.put(node.get("id").asText(), node);
        }

        assertThat(byId).containsKeys("score_100", "score_500", "score_1000");
        // A score achievement must be "achieved" exactly when the user reached its threshold
        assertThat(byId.get("score_100").get("achieved").asBoolean()).isEqualTo(score >= 100);
        assertThat(byId.get("score_500").get("achieved").asBoolean()).isEqualTo(score >= 500);
        assertThat(byId.get("score_1000").get("achieved").asBoolean()).isEqualTo(score >= 1000);
        assertThat(byId.get("score_100").get("category").asText()).isEqualTo("Score");
        assertThat(byId.get("score_100").get("requiredCount").asInt()).isEqualTo(100);
    }

    @Test
    void leaderboardEndpointIsPublicAndReturnsJsonArray() throws Exception {
        String body = mockMvc.perform(get("/api/score/leaderboard"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andReturn().getResponse().getContentAsString();

        // Every entry (if present) must expose the leaderboard contract fields
        for (JsonNode entry : objectMapper.readTree(body)) {
            assertThat(entry.has("rank")).isTrue();
            assertThat(entry.has("username")).isTrue();
            assertThat(entry.has("score")).isTrue();
        }
    }

    @Test
    void top10EndpointIsPublicAndOrderedByScoreDescending() throws Exception {
        String body = mockMvc.perform(get("/api/score/leaderboard/top10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andReturn().getResponse().getContentAsString();

        JsonNode entries = objectMapper.readTree(body);
        assertThat(entries.size()).isGreaterThanOrEqualTo(2).isLessThanOrEqualTo(10);

        Integer previousScore = null;
        Integer test1Index = null;
        Integer test2Index = null;
        for (int i = 0; i < entries.size(); i++) {
            JsonNode entry = entries.get(i);
            assertThat(entry.get("rank").asInt()).isEqualTo(i + 1);
            int score = entry.get("score").asInt();
            if (previousScore != null) {
                assertThat(score).isLessThanOrEqualTo(previousScore);
            }
            previousScore = score;
            switch (entry.get("username").asText()) {
                case "test1" -> test1Index = i;
                case "test2" -> test2Index = i;
                default -> { /* other seed users are irrelevant here */ }
            }
        }

        // test2 (higher seeded score) must be ranked ahead of test1
        assertThat(test1Index).isNotNull();
        assertThat(test2Index).isNotNull();
        assertThat(test2Index).isLessThan(test1Index);
    }
}
