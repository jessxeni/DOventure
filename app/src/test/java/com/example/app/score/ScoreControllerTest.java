package com.example.app.score;

import com.example.app.achievement.AchievementProgress;
import com.example.app.achievement.AchievementService;
import com.example.app.map.MapObjectType;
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

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
        when(scoreService.getMyScore(7L)).thenReturn(new ScoreService.MyScoreResponse(50, 2, 10));

        mockMvc.perform(get("/api/score/me").header("Authorization", "Bearer token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rank").value(2))
                .andExpect(jsonPath("$.score").value(50))
                .andExpect(jsonPath("$.totalUsers").value(10));
    }

    @Test
    void getMyScoreReturnsUnauthorizedWithoutValidUserId() throws Exception {
        when(jwtUtil.extractUserId("token")).thenReturn(null);

        mockMvc.perform(get("/api/score/me").header("Authorization", "Bearer token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getAchievementsReturnsProgressFromService() throws Exception {
        when(jwtUtil.extractUserId("token")).thenReturn(7L);
        when(achievementService.getAchievementsWithProgress(7L)).thenReturn(List.of(new AchievementProgress("score_100", "Score Rookie", "Erreiche 100 Punkte", "Score", 100, 100, true)));

        mockMvc.perform(get("/api/score/achievements").header("Authorization", "Bearer token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("score_100"))
                .andExpect(jsonPath("$[0].achieved").value(true));
    }

    @Test
    void getLeaderboardReturnsServiceResult() throws Exception {
        when(scoreService.getWeeklyLeaderboard()).thenReturn(List.of(new LeaderboardEntry(1, "alice", 50)));

        mockMvc.perform(get("/api/score/leaderboard").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username").value("alice"))
                .andExpect(jsonPath("$[0].score").value(50));
    }

    @Test
    void getTopTenLeaderboardReturnsServiceResult() throws Exception {
        when(scoreService.getTopLeaderboard()).thenReturn(List.of(new LeaderboardEntry(1, "alice", 50)));

        mockMvc.perform(get("/api/score/leaderboard/top10").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username").value("alice"))
                .andExpect(jsonPath("$[0].score").value(50));
    }

    @Test
    void visitLocationForwardsRequestAndReturnsOk() throws Exception {
        mockMvc.perform(post("/api/visit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":7,\"mapObjectId\":42,\"mapObjectType\":\"PARK\",\"points\":10}"))
                .andExpect(status().isOk());

        verify(locationVisitService).visitLocation(7L, 42L, MapObjectType.PARK, 10);
    }
}
