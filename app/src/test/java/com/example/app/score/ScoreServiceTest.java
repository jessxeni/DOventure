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

import java.time.Instant;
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
        verify(userVisitRepository).save(any(UserVisit.class));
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
    }

    @Test
    void addScoreToUserHandlesNullTotalScore() {
        User user = new User(1L, "alice", "alice@example.com", "Alice", "T", Instant.now(), 0, "hash");
        user.setTotalScore(null);
        when(userVisitRepository.findByUserAndMapObjectIdAndMapObjectType(user, 1L, "SIGHTS"))
                .thenReturn(Optional.empty());
        when(userRepository.save(user)).thenReturn(user);

        User result = scoreService.addScoreToUser(user, 1L, "SIGHTS", 15);

        assertThat(result.getTotalScore()).isEqualTo(15);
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

        verify(userRepository).save(user);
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
}
