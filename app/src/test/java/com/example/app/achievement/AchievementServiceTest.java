package com.example.app.achievement;

import com.example.app.user.User;
import com.example.app.user.UserRepository;
import com.example.app.user.UserVisit;
import com.example.app.user.UserVisitRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AchievementServiceTest {

    @Mock
    private AchievementRepository achievementRepository;

    @Mock
    private UserAchievementRepository userAchievementRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserVisitRepository userVisitRepository;

    @InjectMocks
    private AchievementService achievementService;

    @Test
    void getAchievementsWithProgressUnknownUserThrows() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        var exception = assertThrows(IllegalArgumentException.class, () -> achievementService.getAchievementsWithProgress(99L));
        assertThat(exception).hasMessageContaining("User not found: 99");
    }

    @Test
    void awardAchievementExistingAwardReturnsEmpty() {
        when(userAchievementRepository.findByUser_IdAndAchievement_Id(1L, 2L)).thenReturn(Optional.of(existingAward()));

        assertThat(achievementService.awardAchievement(1L, 2L)).isEmpty();
        verify(achievementRepository, never()).findById(any());
    }


    @Test
    void awardAchievementPersistsWhenUserAndAchievementExist() {
        User user = user("alice", 0);
        Achievement achievement = achievement("score_100", 100, true);

        when(userAchievementRepository.findByUser_IdAndAchievement_Id(1L, 2L)).thenReturn(Optional.empty());
        when(achievementRepository.findById(2L)).thenReturn(Optional.of(achievement));
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userAchievementRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        var awarded = achievementService.awardAchievement(1L, 2L);

        assertThat(awarded).isPresent();
        ArgumentCaptor<UserAchievement> captor = ArgumentCaptor.forClass(UserAchievement.class);
        verify(userAchievementRepository).save(captor.capture());
        assertThat(captor.getValue().getUser()).isEqualTo(user);
        assertThat(captor.getValue().getAchievement()).isEqualTo(achievement);
        assertThat(captor.getValue().getUnlockedAt()).isNotNull();
    }

    @Test
    void awardAchievementReturnsEmptyWhenUserMissing() {
        Achievement achievement = achievement("score_100", 100, true);

        when(userAchievementRepository.findByUser_IdAndAchievement_Id(1L, 2L)).thenReturn(Optional.empty());
        when(achievementRepository.findById(2L)).thenReturn(Optional.of(achievement));
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThat(achievementService.awardAchievement(1L, 2L)).isEmpty();
        verify(userAchievementRepository, never()).save(any());
    }

    @Test
    void awardAchievementReturnsEmptyWhenAchievementMissing() {
        when(userAchievementRepository.findByUser_IdAndAchievement_Id(1L, 2L)).thenReturn(Optional.empty());
        when(achievementRepository.findById(2L)).thenReturn(Optional.empty());

        assertThat(achievementService.awardAchievement(1L, 2L)).isEmpty();
        verify(userAchievementRepository, never()).save(any());
    }

    @Test
    void getAchievementsWithProgressScoreThresholdBelowDoesNotAward() {
        User user = user("alice", 99);
        Achievement achievement = achievement("score_100", 100, true);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userAchievementRepository.findByUser_Id(1L)).thenReturn(List.of());
        when(userVisitRepository.findByUser(user)).thenReturn(List.of());
        when(achievementRepository.findAll()).thenReturn(List.of(achievement));

        AchievementProgress progress = achievementService.getAchievementsWithProgress(1L).getFirst();

        assertThat(progress.progress()).isEqualTo(99);
        assertThat(progress.achieved()).isFalse();
        verify(userAchievementRepository, never()).save(any());
    }

    @Test
    void getAchievementsWithProgressScoreThresholdAtBoundaryAwardsAchievement() {
        User user = user("alice", 100);
        Achievement achievement = achievement("score_100", 100, true);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userAchievementRepository.findByUser_Id(1L)).thenReturn(List.of());
        when(userVisitRepository.findByUser(user)).thenReturn(List.of());
        when(achievementRepository.findAll()).thenReturn(List.of(achievement));
        when(userAchievementRepository.findByUser_IdAndAchievement_Id(1L, 1L)).thenReturn(Optional.empty());
        when(achievementRepository.findById(1L)).thenReturn(Optional.of(achievement));
        when(userAchievementRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        AchievementProgress progress = achievementService.getAchievementsWithProgress(1L).getFirst();

        assertThat(progress.progress()).isEqualTo(100);
        assertThat(progress.achieved()).isTrue();
        verify(userAchievementRepository).save(any());
    }

    @Test
    void getAchievementsWithProgressFirstStepsUsesFirstVisit() {
        User user = user("alice", 0);
        Achievement achievement = achievement("first_steps", 0, false);
        List<UserVisit> visits = List.of(
                visit(user, 1L, "PARK", 10, "2026-07-13T10:00:00Z"),
                visit(user, 2L, "PARK", 10, "2026-07-14T10:00:00Z")
        );

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userAchievementRepository.findByUser_Id(1L)).thenReturn(List.of());
        when(userVisitRepository.findByUser(user)).thenReturn(visits);
        when(achievementRepository.findAll()).thenReturn(List.of(achievement));
        when(userAchievementRepository.findByUser_IdAndAchievement_Id(1L, 1L)).thenReturn(Optional.empty());
        when(achievementRepository.findById(1L)).thenReturn(Optional.of(achievement));
        when(userAchievementRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        AchievementProgress progress = achievementService.getAchievementsWithProgress(1L).getFirst();

        assertThat(progress.progress()).isEqualTo(1);
        assertThat(progress.achieved()).isTrue();
        verify(userAchievementRepository).save(any());
    }

    @Test
    void getAchievementsWithProgressExplorerCountsDistinctTypeAndId() {
        User user = user("alice", 0);
        Achievement achievement = achievement("explorer", 0, false);
        List<UserVisit> visits = List.of(
                visit(user, 1L, "PARK", 1, "2026-07-13T10:00:00Z"),
                visit(user, 1L, "PARK", 1, "2026-07-13T11:00:00Z"),
                visit(user, 1L, "RESTAURANT", 1, "2026-07-13T12:00:00Z"),
                visit(user, 2L, "PARK", 1, "2026-07-13T13:00:00Z"),
                visit(user, 3L, "PARK", 1, "2026-07-13T14:00:00Z"),
                visit(user, 4L, "PARK", 1, "2026-07-13T15:00:00Z"),
                visit(user, 5L, "PARK", 1, "2026-07-13T16:00:00Z"),
                visit(user, 6L, "PARK", 1, "2026-07-13T17:00:00Z"),
                visit(user, 7L, "PARK", 1, "2026-07-13T18:00:00Z"),
                visit(user, 8L, "PARK", 1, "2026-07-13T19:00:00Z"),
                visit(user, 9L, "PARK", 1, "2026-07-13T20:00:00Z"),
                visit(user, 10L, "PARK", 1, "2026-07-13T21:00:00Z")
        );

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userAchievementRepository.findByUser_Id(1L)).thenReturn(List.of());
        when(userAchievementRepository.findByUser_IdAndAchievement_Id(1L, 1L)).thenReturn(Optional.empty());
        when(achievementRepository.findById(1L)).thenReturn(Optional.of(achievement));
        when(userVisitRepository.findByUser(user)).thenReturn(visits);
        when(achievementRepository.findAll()).thenReturn(List.of(achievement));
        when(userAchievementRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        AchievementProgress progress = achievementService.getAchievementsWithProgress(1L).getFirst();

        assertThat(progress.progress()).isEqualTo(10);
        assertThat(progress.achieved()).isTrue();
        verify(userAchievementRepository).save(any());
    }

    @Test
    void getAchievementsWithProgressConsistentUsesLongestConsecutiveDays() {
        User user = user("alice", 0);
        Achievement achievement = achievement("consistent", 0, false);
        List<UserVisit> visits = List.of(
                visit(user, 1L, "PARK", 1, "2026-07-01T10:00:00Z"),
                visit(user, 2L, "PARK", 1, "2026-07-02T10:00:00Z"),
                visit(user, 3L, "PARK", 1, "2026-07-03T10:00:00Z"),
                visit(user, 4L, "PARK", 1, "2026-07-05T10:00:00Z"),
                visit(user, 5L, "PARK", 1, "2026-07-06T10:00:00Z"),
                visit(user, 6L, "PARK", 1, "2026-07-07T10:00:00Z"),
                visit(user, 7L, "PARK", 1, "2026-07-08T10:00:00Z")
        );

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userAchievementRepository.findByUser_Id(1L)).thenReturn(List.of());
        when(userVisitRepository.findByUser(user)).thenReturn(visits);
        when(achievementRepository.findAll()).thenReturn(List.of(achievement));
        //when(userAchievementRepository.findByUser_IdAndAchievement_Id(1L, 1L)).thenReturn(Optional.empty());
        //when(achievementRepository.findById(1L)).thenReturn(Optional.of(achievement));
        //when(userAchievementRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        AchievementProgress progress = achievementService.getAchievementsWithProgress(1L).getFirst();

        assertThat(progress.progress()).isEqualTo(4);
        assertThat(progress.achieved()).isFalse();
        verify(userAchievementRepository, never()).save(any());
    }

    @Test
    void getAchievementsWithProgressSpeedrunnerUsesHighestSingleDayTotal() {
        User user = user("bob", 0);
        Achievement achievement = achievement("speedrunner", 0, false);
        List<UserVisit> visits = List.of(
                visit(user, 1L, "PARK", 120, "2026-07-13T10:00:00Z"),
                visit(user, 2L, "PARK", 60, "2026-07-13T12:00:00Z"),
                visit(user, 3L, "PARK", 70, "2026-07-14T10:00:00Z"),
                visit(user, 4L, "PARK", 40, "2026-07-14T12:00:00Z")
        );

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userAchievementRepository.findByUser_Id(1L)).thenReturn(List.of());
        when(userVisitRepository.findByUser(user)).thenReturn(visits);
        when(achievementRepository.findAll()).thenReturn(List.of(achievement));
        //when(userAchievementRepository.findByUser_IdAndAchievement_Id(1L, 1L)).thenReturn(Optional.empty());
        //when(achievementRepository.findById(1L)).thenReturn(Optional.of(achievement));
        //when(userAchievementRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        AchievementProgress progress = achievementService.getAchievementsWithProgress(1L).getFirst();

        assertThat(progress.progress()).isEqualTo(180);
        assertThat(progress.achieved()).isFalse();
        verify(userAchievementRepository, never()).save(any());
    }

    @SuppressWarnings("SameParameterValue")
    private static User user(String username, int score) {
        return new User(1L, username, username + "@example.com", "Alice", "Tester", Instant.parse("2026-07-20T00:00:00Z"), score, "hash");
    }

    private static Achievement achievement(String code, int requiredScore, boolean global) {
        return new Achievement(1L, code, code, code, "icon", "category", requiredScore, global);
    }

    private static UserVisit visit(User user, Long id, String type, int points, String visitedAt) {
        return new UserVisit(id, user, id, type, points, Instant.parse(visitedAt));
    }

    private static UserAchievement existingAward() {
        return new UserAchievement(1L, user("alice", 0), achievement("score_100", 100, true), Instant.parse("2026-07-20T10:00:00Z"));
    }
}
