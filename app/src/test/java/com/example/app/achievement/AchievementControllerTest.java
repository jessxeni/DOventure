package com.example.app.achievement;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class AchievementControllerTest {

    @Mock
    private AchievementService achievementService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new AchievementController(achievementService)).build();
    }

    @Test
    void getAllAchievementsReturnsOk() throws Exception {
        Achievement achievement = new Achievement(1L, "explorer", "Entdecker", "Besuche 10 verschiedene Orte", "🗺️", "Erkundung", 0, false);
        when(achievementService.getAllAchievements()).thenReturn(List.of(achievement));

        mockMvc.perform(get("/api/achievements").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].code").value("explorer"))
                .andExpect(jsonPath("$[0].title").value("Entdecker"))
                .andExpect(jsonPath("$[0].requiredScore").value(0))
                .andExpect(jsonPath("$[0].category").value("Erkundung"));

        verify(achievementService).getAllAchievements();
    }

    @Test
    void getUserAchievementsMapsCodeToKeyAndKeepsUnlockData() throws Exception {
        Achievement achievement = new Achievement(2L, "score_100", "Score Rookie", "Erreiche 100 Punkte", "⭐", "Score", 100, true);
        UserAchievement userAchievement = new UserAchievement(7L, null, achievement, Instant.parse("2026-07-20T10:00:00Z"));
        when(achievementService.getUserAchievements(42L)).thenReturn(List.of(userAchievement));

        mockMvc.perform(get("/api/achievements/user/42").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(2L))
                .andExpect(jsonPath("$[0].key").value("score_100"))
                .andExpect(jsonPath("$[0].requiredScore").value(100))
                .andExpect(jsonPath("$[0].unlockedAt").value("2026-07-20T10:00:00Z"));

        verify(achievementService).getUserAchievements(42L);
    }

    @Test
    void awardAchievementReturnsConflictIfAlreadyOwned() throws Exception {
        when(achievementService.userHasAchievement(7L, 2L)).thenReturn(true);

        mockMvc.perform(post("/api/achievements/2/user/7"))
                .andExpect(status().isConflict());

        verify(achievementService).userHasAchievement(7L, 2L);
    }

    @Test
    void awardAchievementReturnsNotFoundWhenServiceReturnsEmpty() throws Exception {
        when(achievementService.userHasAchievement(7L, 2L)).thenReturn(false);
        when(achievementService.awardAchievement(7L, 2L)).thenReturn(Optional.empty());

        mockMvc.perform(post("/api/achievements/2/user/7"))
                .andExpect(status().isNotFound());

        verify(achievementService).awardAchievement(7L, 2L);
    }

    @Test
    void awardAchievementReturnsOkOnSuccess() throws Exception {
        when(achievementService.userHasAchievement(7L, 2L)).thenReturn(false);
        when(achievementService.awardAchievement(7L, 2L)).thenReturn(Optional.of(new UserAchievement()));

        mockMvc.perform(post("/api/achievements/2/user/7"))
                .andExpect(status().isOk());

        verify(achievementService).awardAchievement(7L, 2L);
    }
}
