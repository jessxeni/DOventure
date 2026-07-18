package com.example.app.score;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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

    @Test
    void meEndpointReturnsScoreRankAndTotalUsers() throws Exception {
        String token = loginAndGetToken("test1", "test1");

        mockMvc.perform(get("/api/score/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.score").value(250))
                .andExpect(jsonPath("$.totalUsers").exists())
                .andExpect(jsonPath("$.rank").exists());
    }

    @Test
    void meEndpointRejectsMissingToken() throws Exception {
        mockMvc.perform(get("/api/score/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void achievementsEndpointReflectsUserScoreThresholds() throws Exception {
        String token = loginAndGetToken("test1", "test1");

        mockMvc.perform(get("/api/score/achievements").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == 'score_100')].achieved").value(true))
                .andExpect(jsonPath("$[?(@.id == 'score_500')].achieved").value(false))
                .andExpect(jsonPath("$[?(@.id == 'score_100')].category").value("Score"));
    }

    @Test
    void leaderboardEndpointIsPublicAndReturnsList() throws Exception {
        mockMvc.perform(get("/api/score/leaderboard"))
                .andExpect(status().isOk());
    }

    @Test
    void top10EndpointIsPublicAndOrderedByScoreDescending() throws Exception {
        mockMvc.perform(get("/api/score/leaderboard/top10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username").value("test2"))
                .andExpect(jsonPath("$[0].score").value(300))
                .andExpect(jsonPath("$[0].rank").value(1))
                .andExpect(jsonPath("$[1].username").value("test1"))
                .andExpect(jsonPath("$[1].score").value(250));
    }
}
