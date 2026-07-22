package com.example.app.score;

import com.example.app.achievement.AchievementProgress;
import com.example.app.achievement.AchievementService;
import com.example.app.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ScoreControllerTest {

    @Mock private ScoreService scoreService;
    @Mock private LocationVisitService locationVisitService;
    @Mock private AchievementService achievementService;
    @Mock private JwtUtil jwtUtil;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ScoreController(locationVisitService, scoreService, achievementService, jwtUtil)).build();
    }

    @Test
    void getMyScoreReturnsScoreRankAndTotalUsers() throws Exception {
        when(jwtUtil.extractUserId("token")).thenReturn(7L);
        when(scoreService.getMyScore(7L)).thenReturn(new ScoreService.MyScoreResponse(2, 50, 10));

        var result = mockMvc.perform(get("/api/score/me").header("Authorization", "Bearer token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rank").value(2))
                .andExpect(jsonPath("$.score").value(50))
                .andExpect(jsonPath("$.totalUsers").value(10))
                .andReturn();

        assertThat(result.getResponse().getStatus()).isEqualTo(200);
    }

    @Test
    void getMyScoreReturnsUnauthorizedWithoutValidUserId() throws Exception {
        when(jwtUtil.extractUserId("token")).thenReturn(null);

        var result = mockMvc.perform(get("/api/score/me").header("Authorization", "Bearer token"))
                .andExpect(status().isUnauthorized());

        assertThat(result.andReturn().getResponse().getStatus()).isEqualTo(401);
    }

    @Test
    void getAchievementsReturnsProgressFromService() throws Exception {
        when(jwtUtil.extractUserId("token")).thenReturn(7L);
        when(achievementService.getAchievementsWithProgress(7L)).thenReturn(List.of(new AchievementProgress("score_100", "Score Rookie", "Erreiche 100 Punkte", "Score", 100, 100, true)));

        var result = mockMvc.perform(get("/api/score/achievements").header("Authorization", "Bearer token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("score_100"))
                .andExpect(jsonPath("$[0].achieved").value(true))
                .andReturn();

        assertThat(result.getResponse().getStatus()).isEqualTo(200);
    }

    @Test
    void getLeaderboardReturnsServiceResult() throws Exception {
        when(scoreService.getWeeklyLeaderboard()).thenReturn(List.of(new LeaderboardEntry(1, "alice", 50)));

        var result = mockMvc.perform(get("/api/score/leaderboard").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username").value("alice"))
                .andExpect(jsonPath("$[0].score").value(50))
                .andReturn();

        assertThat(result.getResponse().getStatus()).isEqualTo(200);
    }

    @Test
    void getTopTenLeaderboardReturnsServiceResult() throws Exception {
        when(scoreService.getTopLeaderboard()).thenReturn(List.of(new LeaderboardEntry(1, "alice", 50)));

        var result = mockMvc.perform(get("/api/score/leaderboard/top10").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username").value("alice"))
                .andExpect(jsonPath("$[0].score").value(50))
                .andReturn();

        assertThat(result.getResponse().getStatus()).isEqualTo(200);
    }
}
