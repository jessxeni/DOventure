package com.example.app.score;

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

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ScoreServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserVisitRepository userVisitRepository;

    @InjectMocks
    private ScoreService scoreService;

    @Test
    void addScoreToUserAddsPointsOnFirstVisit() {
        User user = new User(1L, "alice", "alice@example.com", "Alice", "T", Instant.now(), 10, "hash");
        when(userVisitRepository.findByUserAndMapObjectIdAndMapObjectType(user, 5L, "PARK"))
                .thenReturn(Optional.empty());
        when(userRepository.save(user)).thenReturn(user);

        User result = scoreService.addScoreToUser(user, 5L, "PARK", 20);

        assertThat(result.getTotalScore()).isEqualTo(30);
        verify(userRepository).save(user);

        ArgumentCaptor<UserVisit> visitCaptor = ArgumentCaptor.forClass(UserVisit.class);
        verify(userVisitRepository).save(visitCaptor.capture());
        UserVisit savedVisit = visitCaptor.getValue();
        assertThat(savedVisit.getUser()).isSameAs(user);
        assertThat(savedVisit.getMapObjectId()).isEqualTo(5L);
        assertThat(savedVisit.getMapObjectType()).isEqualTo("PARK");
        assertThat(savedVisit.getPointsEarned()).isEqualTo(20);
    }

    @Test
    void addScoreToUserIgnoresDuplicateVisit() {
        User user = new User(1L, "alice", "alice@example.com", "Alice", "T", Instant.now(), 10, "hash");
        UserVisit existing = new UserVisit();
        when(userVisitRepository.findByUserAndMapObjectIdAndMapObjectType(user, 5L, "PARK"))
                .thenReturn(Optional.of(existing));

        User result = scoreService.addScoreToUser(user, 5L, "PARK", 20);

        assertThat(result.getTotalScore()).isEqualTo(10);
        verify(userRepository, never()).save(any());
        verify(userVisitRepository, never()).save(any());
    }

    @Test
    void addScoreToUserHandlesNullTotalScore() {
        User user = new User(1L, "alice", "alice@example.com", "Alice", "T", Instant.now(), 0, "hash");
        user.setTotalScore(null);
        when(userVisitRepository.findByUserAndMapObjectIdAndMapObjectType(user, 1L, "SIGHTS"))
                .thenReturn(Optional.empty());
        when(userRepository.save(user)).thenReturn(user);

        User result = scoreService.addScoreToUser(user, 1L, "SIGHTS", 15);

        // a null starting score is treated as 0 before the points are added
        assertThat(result.getTotalScore()).isEqualTo(15);
        verify(userRepository).save(user);

        ArgumentCaptor<UserVisit> visitCaptor = ArgumentCaptor.forClass(UserVisit.class);
        verify(userVisitRepository).save(visitCaptor.capture());
        assertThat(visitCaptor.getValue().getPointsEarned()).isEqualTo(15);
        assertThat(visitCaptor.getValue().getMapObjectType()).isEqualTo("SIGHTS");
    }

    @Test
    void getUserScoreReturnsScoreForExistingUser() {
        User user = new User(2L, "bob", "bob@example.com", "Bob", "T", Instant.now(), 50, "hash");
        when(userRepository.findById(2L)).thenReturn(Optional.of(user));

        assertThat(scoreService.getUserScore(2L)).isEqualTo(50);
    }

    @Test
    void getUserScoreReturnsZeroForMissingUser() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThat(scoreService.getUserScore(99L)).isEqualTo(0);
    }

    @Test
    void getUserScoreReturnsZeroWhenTotalScoreIsNull() {
        User user = new User(3L, "carol", "carol@example.com", "Carol", "T", Instant.now(), 0, "hash");
        user.setTotalScore(null);
        when(userRepository.findById(3L)).thenReturn(Optional.of(user));

        assertThat(scoreService.getUserScore(3L)).isEqualTo(0);
    }

    @Test
    void getMyScoreReturnsCorrectRankAndTotal() {
        User first = new User(1L, "top", "top@example.com", "Top", "T", Instant.now(), 100, "hash");
        User second = new User(2L, "me", "me@example.com", "Me", "T", Instant.now(), 50, "hash");
        when(userRepository.findAllByOrderByTotalScoreDesc()).thenReturn(List.of(first, second));
        when(userRepository.findById(2L)).thenReturn(Optional.of(second));

        ScoreService.MyScoreResponse response = scoreService.getMyScore(2L);

        assertThat(response.rank()).isEqualTo(2);
        assertThat(response.score()).isEqualTo(50);
        assertThat(response.totalUsers()).isEqualTo(2);
    }

    @Test
    void getMyScoreRanksUserBehindEveryoneWhenNotInList() {
        User first = new User(1L, "top", "top@example.com", "Top", "T", Instant.now(), 100, "hash");
        User second = new User(2L, "mid", "mid@example.com", "Mid", "T", Instant.now(), 50, "hash");
        User ghost = new User(3L, "ghost", "ghost@example.com", "Ghost", "T", Instant.now(), 0, "hash");
        when(userRepository.findAllByOrderByTotalScoreDesc()).thenReturn(List.of(first, second));
        when(userRepository.findById(3L)).thenReturn(Optional.of(ghost));

        ScoreService.MyScoreResponse response = scoreService.getMyScore(3L);

        // a user missing from the ranking list is placed after all ranked users
        assertThat(response.rank()).isEqualTo(3);
        assertThat(response.score()).isEqualTo(0);
        assertThat(response.totalUsers()).isEqualTo(2);
    }

    @Test
    void getTopLeaderboardReturnsSortedEntries() {
        User first = new User(1L, "alpha", "a@example.com", "Alpha", "T", Instant.now(), 200, "hash");
        User second = new User(2L, "beta", "b@example.com", "Beta", "T", Instant.now(), 100, "hash");
        when(userRepository.findAllByOrderByTotalScoreDesc()).thenReturn(List.of(first, second));

        List<LeaderboardEntry> leaderboard = scoreService.getTopLeaderboard();

        assertThat(leaderboard).hasSize(2);
        assertThat(leaderboard.get(0).rank()).isEqualTo(1);
        assertThat(leaderboard.get(0).username()).isEqualTo("alpha");
        assertThat(leaderboard.get(0).score()).isEqualTo(200);
        assertThat(leaderboard.get(1).rank()).isEqualTo(2);
    }

    @Test
    void getTopLeaderboardLimitsToTenEntries() {
        List<User> users = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            long id = i + 1;
            users.add(new User(id, "user" + id, "user" + id + "@example.com", "User", "T", Instant.now(), 120 - i, "hash"));
        }
        when(userRepository.findAllByOrderByTotalScoreDesc()).thenReturn(users);

        List<LeaderboardEntry> leaderboard = scoreService.getTopLeaderboard();

        // only the top 10 users are returned even though more exist
        assertThat(leaderboard).hasSize(10);
        assertThat(leaderboard.get(0).rank()).isEqualTo(1);
        assertThat(leaderboard.get(0).username()).isEqualTo("user1");
        assertThat(leaderboard.get(9).rank()).isEqualTo(10);
        assertThat(leaderboard.get(9).username()).isEqualTo("user10");
    }

    @Test
    void getTopLeaderboardHandlesNullTotalScore() {
        User user = new User(1L, "noScore", "ns@example.com", "NoScore", "T", Instant.now(), 0, "hash");
        user.setTotalScore(null);
        when(userRepository.findAllByOrderByTotalScoreDesc()).thenReturn(List.of(user));

        List<LeaderboardEntry> leaderboard = scoreService.getTopLeaderboard();

        assertThat(leaderboard.get(0).score()).isEqualTo(0);
    }

    @Test
    void onLocationVisitedDelegatesToAddScore() {
        User user = new User(1L, "alice", "alice@example.com", "Alice", "T", Instant.now(), 0, "hash");
        when(userVisitRepository.findByUserAndMapObjectIdAndMapObjectType(user, 3L, "RESTAURANT"))
                .thenReturn(Optional.empty());
        when(userRepository.save(user)).thenReturn(user);

        scoreService.onLocationVisited(new LocationVisitEvent(user, 3L, "RESTAURANT", 10));

        assertThat(user.getTotalScore()).isEqualTo(10);
        verify(userRepository).save(user);

        ArgumentCaptor<UserVisit> visitCaptor = ArgumentCaptor.forClass(UserVisit.class);
        verify(userVisitRepository).save(visitCaptor.capture());
        UserVisit savedVisit = visitCaptor.getValue();
        assertThat(savedVisit.getMapObjectId()).isEqualTo(3L);
        assertThat(savedVisit.getMapObjectType()).isEqualTo("RESTAURANT");
        assertThat(savedVisit.getPointsEarned()).isEqualTo(10);
    }

    @Test
    void getWeeklyLeaderboardAggregatesVisitsByUser() {
        User alice = new User(1L, "alice", "alice@example.com", "Alice", "T", Instant.now(), 50, "hash");

        UserVisit v1 = new UserVisit(null, alice, 1L, "PARK", 10, Instant.now());
        UserVisit v2 = new UserVisit(null, alice, 2L, "RESTAURANT", 20, Instant.now());

        when(userVisitRepository.findByVisitedAtAfter(any(Instant.class))).thenReturn(List.of(v1, v2));

        List<LeaderboardEntry> leaderboard = scoreService.getWeeklyLeaderboard();

        assertThat(leaderboard).hasSize(1);
        assertThat(leaderboard.get(0).username()).isEqualTo("alice");
        assertThat(leaderboard.get(0).score()).isEqualTo(30);
        assertThat(leaderboard.get(0).rank()).isEqualTo(1);
    }

    @Test
    void getWeeklyLeaderboardRanksUsersByAggregatedScoreDescending() {
        User alice = new User(1L, "alice", "alice@example.com", "Alice", "T", Instant.now(), 0, "hash");
        User bob = new User(2L, "bob", "bob@example.com", "Bob", "T", Instant.now(), 0, "hash");

        UserVisit a1 = new UserVisit(null, alice, 1L, "PARK", 10, Instant.now());
        UserVisit b1 = new UserVisit(null, bob, 2L, "RESTAURANT", 30, Instant.now());
        UserVisit b2 = new UserVisit(null, bob, 3L, "SIGHTS", 20, Instant.now());

        when(userVisitRepository.findByVisitedAtAfter(any(Instant.class))).thenReturn(List.of(a1, b1, b2));

        List<LeaderboardEntry> leaderboard = scoreService.getWeeklyLeaderboard();

        assertThat(leaderboard).hasSize(2);
        assertThat(leaderboard.get(0).username()).isEqualTo("bob");
        assertThat(leaderboard.get(0).score()).isEqualTo(50);
        assertThat(leaderboard.get(0).rank()).isEqualTo(1);
        assertThat(leaderboard.get(1).username()).isEqualTo("alice");
        assertThat(leaderboard.get(1).score()).isEqualTo(10);
        assertThat(leaderboard.get(1).rank()).isEqualTo(2);
    }

    @Test
    void getWeeklyLeaderboardQueriesVisitsSinceStartOfCurrentWeek() {
        when(userVisitRepository.findByVisitedAtAfter(any(Instant.class))).thenReturn(List.of());

        scoreService.getWeeklyLeaderboard();

        Instant expectedStartOfWeek = LocalDate.now(ZoneOffset.UTC)
                .with(DayOfWeek.MONDAY)
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant();
        ArgumentCaptor<Instant> sinceCaptor = ArgumentCaptor.forClass(Instant.class);
        verify(userVisitRepository).findByVisitedAtAfter(sinceCaptor.capture());
        assertThat(sinceCaptor.getValue()).isEqualTo(expectedStartOfWeek);
    }
}
