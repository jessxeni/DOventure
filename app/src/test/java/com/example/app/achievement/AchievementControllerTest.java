package com.example.app.achievement;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AchievementControllerTest {

    @Mock
    private AchievementService achievementService;

    @InjectMocks
    private AchievementController achievementController;

    @Test
    void getAllAchievementsReturnsOk() {
        Achievement a = new Achievement(1L, "first_visit", "Erster Besuch", "Besuche einen Ort", "🏅", "General", 0, false);
        when(achievementService.getAllAchievements()).thenReturn(List.of(a));

        var response = achievementController.getAllAchievements();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.valueOf(200));
        assertThat(response.getBody()).hasSize(1);
        assertThat(response.getBody().get(0).getCode()).isEqualTo("first_visit");
    }

    @Test
    void awardAchievementReturnsConflictIfAlreadyOwned() {
        when(achievementService.userHasAchievement(1L, 2L)).thenReturn(true);

        var response = achievementController.awardAchievement(1L, 2L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void awardAchievementReturnsNotFoundWhenServiceReturnsEmpty() {
        when(achievementService.userHasAchievement(1L, 99L)).thenReturn(false);
        when(achievementService.awardAchievement(1L, 99L)).thenReturn(Optional.empty());

        var response = achievementController.awardAchievement(1L, 99L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void awardAchievementReturnsOkOnSuccess() {
        Achievement a = new Achievement(2L, "explorer", "Entdecker", "Besuche 10 Orte", "🗺️", "General", 0, false);
        com.example.app.user.User user = new com.example.app.user.User(1L, "alice", "alice@example.com", "Alice", "T", Instant.now(), 50, "hash");
        UserAchievement ua = new UserAchievement(1L, user, a, Instant.now());
        when(achievementService.userHasAchievement(1L, 2L)).thenReturn(false);
        when(achievementService.awardAchievement(1L, 2L)).thenReturn(Optional.of(ua));

        var response = achievementController.awardAchievement(1L, 2L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }
}
