package com.example.app.achievement;

import com.example.app.map.MapObjectType;
import com.example.app.user.User;
import com.example.app.user.UserRepository;
import com.example.app.user.UserVisit;
import com.example.app.user.UserVisitRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AchievementServiceTest {

    @Mock private AchievementRepository achievementRepository;
    @Mock private UserAchievementRepository userAchievementRepository;
    @Mock private UserRepository userRepository;
    @Mock private UserVisitRepository userVisitRepository;

    @InjectMocks private AchievementService achievementService;

    @Test
    void awardAchievementDoesNotSaveAlreadyUnlockedAchievement() {
        when(userAchievementRepository.findByUser_IdAndAchievement_Id(1L, 2L)).thenReturn(Optional.of(new UserAchievement()));

        assertThat(achievementService.awardAchievement(1L, 2L)).isEmpty();
        verify(userAchievementRepository, never()).save(any());
    }

    @Test
    void awardAchievementSavesAchievementForExistingUser() {
        User user = user();
        Achievement achievement = achievement("score_100", 100, true);

        when(userAchievementRepository.findByUser_IdAndAchievement_Id(1L, 2L)).thenReturn(Optional.empty());
        when(achievementRepository.findById(2L)).thenReturn(Optional.of(achievement));
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userAchievementRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        assertThat(achievementService.awardAchievement(1L, 2L)).isPresent();

        ArgumentCaptor<UserAchievement> captor = ArgumentCaptor.forClass(UserAchievement.class);
        verify(userAchievementRepository).save(captor.capture());
        assertThat(captor.getValue().getUser()).isEqualTo(user);
    }

    @Test
    void awardAchievementReturnsEmptyForMissingUser() {
        Achievement achievement = achievement("score_100", 100, true);
        when(userAchievementRepository.findByUser_IdAndAchievement_Id(1L, 2L)).thenReturn(Optional.empty());
        when(achievementRepository.findById(2L)).thenReturn(Optional.of(achievement));
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThat(achievementService.awardAchievement(1L, 2L)).isEmpty();
        verify(userAchievementRepository, never()).save(any());
    }

    @Test
    void awardAchievementReturnsEmptyForMissingAchievement() {
        when(userAchievementRepository.findByUser_IdAndAchievement_Id(1L, 2L)).thenReturn(Optional.empty());
        when(achievementRepository.findById(2L)).thenReturn(Optional.empty());

        assertThat(achievementService.awardAchievement(1L, 2L)).isEmpty();
        verify(userAchievementRepository, never()).save(any());
    }

    @Test
    void scoreAchievementIsLockedBelowRequiredScore() {
        User user = user();
        user.setTotalScore(99);
        Achievement achievement = achievement("score_100", 100, true);
        stubProgressUser(user, achievement, List.of());

        AchievementProgress progress = achievementService.getAchievementsWithProgress(1L).getFirst();

        assertThat(progress.achieved()).isFalse();
        assertThat(progress.progress()).isEqualTo(99);
    }

    @Test
    void scoreAchievementIsUnlockedAtRequiredScore() {
        User user = user();
        user.setTotalScore(100);
        Achievement achievement = achievement("score_100", 100, true);
        stubProgressUser(user, achievement, List.of());

        AchievementProgress progress = achievementService.getAchievementsWithProgress(1L).getFirst();

        assertThat(progress.achieved()).isTrue();
        assertThat(progress.progress()).isEqualTo(100);
    }

    @Test
    void firstStepsIsUnlockedAfterOneVisit() {
        User user = user();
        Achievement achievement = achievement("first_steps", 0, false);
        stubProgressUser(user, achievement, List.of(visit(user, 1L, MapObjectType.PARK, 1, "2026-07-01T10:00:00Z")));

        AchievementProgress progress = achievementService.getAchievementsWithProgress(1L).getFirst();

        assertThat(progress.achieved()).isTrue();
        assertThat(progress.progress()).isEqualTo(1);
    }

    @Test
    void explorerCountsTheSameLocationOnlyOnce() {
        User user = user();
        Achievement achievement = achievement("explorer", 0, false);
        stubProgressUser(user, achievement, List.of(
                visit(user, 1L, MapObjectType.PARK, 1, "2026-07-01T10:00:00Z"),
                visit(user, 1L, MapObjectType.PARK, 1, "2026-07-02T10:00:00Z")
        ));

        AchievementProgress progress = achievementService.getAchievementsWithProgress(1L).getFirst();

        assertThat(progress.progress()).isEqualTo(1);
        assertThat(progress.achieved()).isFalse();
    }

    @Test
    void explorerIsUnlockedAfterTenDistinctLocations() {
        User user = user();
        Achievement achievement = achievement("explorer", 0, false);
        List<UserVisit> visits = List.of(
                visit(user, 1L, MapObjectType.PARK, 1, "2026-07-01T10:00:00Z"),
                visit(user, 2L, MapObjectType.PARK, 1, "2026-07-02T10:00:00Z"),
                visit(user, 3L, MapObjectType.PARK, 1, "2026-07-03T10:00:00Z"),
                visit(user, 4L, MapObjectType.PARK, 1, "2026-07-04T10:00:00Z"),
                visit(user, 5L, MapObjectType.PARK, 1, "2026-07-05T10:00:00Z"),
                visit(user, 6L, MapObjectType.PARK, 1, "2026-07-06T10:00:00Z"),
                visit(user, 7L, MapObjectType.PARK, 1, "2026-07-07T10:00:00Z"),
                visit(user, 8L, MapObjectType.PARK, 1, "2026-07-08T10:00:00Z"),
                visit(user, 9L, MapObjectType.PARK, 1, "2026-07-09T10:00:00Z"),
                visit(user, 10L, MapObjectType.PARK, 1, "2026-07-10T10:00:00Z")
        );
        stubProgressUser(user, achievement, visits);

        AchievementProgress progress = achievementService.getAchievementsWithProgress(1L).getFirst();

        assertThat(progress.progress()).isEqualTo(10);
        assertThat(progress.achieved()).isTrue();
    }

    @Test
    void consistentIsUnlockedAfterSevenConsecutiveVisitDays() {
        User user = user();
        Achievement achievement = achievement("consistent", 0, false);
        stubProgressUser(user, achievement, List.of(
                visit(user, 1L, MapObjectType.PARK, 1, "2026-07-01T10:00:00Z"),
                visit(user, 2L, MapObjectType.PARK, 1, "2026-07-02T10:00:00Z"),
                visit(user, 3L, MapObjectType.PARK, 1, "2026-07-03T10:00:00Z"),
                visit(user, 4L, MapObjectType.PARK, 1, "2026-07-04T10:00:00Z"),
                visit(user, 5L, MapObjectType.PARK, 1, "2026-07-05T10:00:00Z"),
                visit(user, 6L, MapObjectType.PARK, 1, "2026-07-06T10:00:00Z"),
                visit(user, 7L, MapObjectType.PARK, 1, "2026-07-07T10:00:00Z")
        ));

        AchievementProgress progress = achievementService.getAchievementsWithProgress(1L).getFirst();

        assertThat(progress.achieved()).isTrue();
        assertThat(progress.progress()).isEqualTo(7);
    }

    @Test
    void consistentStreakIsInterruptedByMissingDay() {
        User user = user();
        Achievement achievement = achievement("consistent", 0, false);
        stubProgressUser(user, achievement, List.of(
                visit(user, 1L, MapObjectType.PARK, 1, "2026-07-01T10:00:00Z"),
                visit(user, 2L, MapObjectType.PARK, 1, "2026-07-02T10:00:00Z"),
                visit(user, 3L, MapObjectType.PARK, 1, "2026-07-04T10:00:00Z")
        ));

        AchievementProgress progress = achievementService.getAchievementsWithProgress(1L).getFirst();

        assertThat(progress.achieved()).isFalse();
        assertThat(progress.progress()).isEqualTo(2);
    }

    @Test
    void consistentIgnoresVisitWithoutVisitedAt() {
        User user = user();
        Achievement achievement = achievement("consistent", 0, false);
        UserVisit visitWithoutTimestamp = new UserVisit();
        visitWithoutTimestamp.setUser(user);
        visitWithoutTimestamp.setMapObjectId(1L);
        visitWithoutTimestamp.setMapObjectType(MapObjectType.PARK);
        visitWithoutTimestamp.setPointsEarned(1);
        stubProgressUser(user, achievement, List.of(visitWithoutTimestamp));

        AchievementProgress progress = achievementService.getAchievementsWithProgress(1L).getFirst();

        assertThat(progress.progress()).isEqualTo(0);
        assertThat(progress.achieved()).isFalse();
    }

    @Test
    void speedrunnerUsesPointsCollectedOnOneDay() {
        User user = user();
        Achievement achievement = achievement("speedrunner", 0, false);
        stubProgressUser(user, achievement, List.of(
                visit(user, 1L, MapObjectType.PARK, 120, "2026-07-01T10:00:00Z"),
                visit(user, 2L, MapObjectType.PARK, 90, "2026-07-01T12:00:00Z")
        ));

        AchievementProgress progress = achievementService.getAchievementsWithProgress(1L).getFirst();

        assertThat(progress.progress()).isEqualTo(200);
        assertThat(progress.achieved()).isTrue();
    }

    @Test
    void speedrunnerDoesNotCombinePointsFromDifferentDays() {
        User user = user();
        Achievement achievement = achievement("speedrunner", 0, false);
        stubProgressUser(user, achievement, List.of(
                visit(user, 1L, MapObjectType.PARK, 120, "2026-07-01T10:00:00Z"),
                visit(user, 2L, MapObjectType.PARK, 90, "2026-07-02T12:00:00Z")
        ));

        AchievementProgress progress = achievementService.getAchievementsWithProgress(1L).getFirst();

        assertThat(progress.progress()).isEqualTo(120);
        assertThat(progress.achieved()).isFalse();
    }

    private void stubProgressUser(User user, Achievement achievement, List<UserVisit> visits) {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userAchievementRepository.findByUser_Id(1L)).thenReturn(List.of());
        when(userVisitRepository.findByUser(user)).thenReturn(visits);
        when(achievementRepository.findAll()).thenReturn(List.of(achievement));
    }

    private static User user() {
        return new User(1L, "alice", "alice@example.com", "Alice", "Tester", Instant.parse("2026-07-20T00:00:00Z"), 0, "hash");
    }

    private static Achievement achievement(String code, int requiredScore, boolean global) {
        return new Achievement(1L, code, code, code, "icon", "category", requiredScore, global);
    }

    private static UserVisit visit(User user, Long mapObjectId, MapObjectType type, int points, String visitedAt) {
        return new UserVisit(null, user, mapObjectId, type, points, Instant.parse(visitedAt));
    }
}
