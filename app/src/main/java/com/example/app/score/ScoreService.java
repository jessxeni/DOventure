package com.example.app.score;

import com.example.app.user.User;
import com.example.app.user.UserRepository;
import com.example.app.user.UserVisit;
import com.example.app.user.UserVisitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ScoreService implements LocationVisitObserver {
    private final UserRepository userRepository;
    private final UserVisitRepository userVisitRepository;

    @Transactional
    public User addScoreToUser(User user, Long mapObjectId, String mapObjectType, int points) {
        // Prüfen ob User bereits diese Location besucht hat
        Optional<UserVisit> existingVisit = userVisitRepository.findByUserAndMapObjectIdAndMapObjectType(
                user, mapObjectId, mapObjectType);

        if (existingVisit.isEmpty()) {
            // Null-Safe: totalScore kann NULL sein wenn Spalte via ddl-auto=update hinzugefügt wurde
            Integer currentScore = user.getTotalScore() != null ? user.getTotalScore() : 0;
            user.setTotalScore(currentScore + points);
            userRepository.save(user);

            // Visit speichern - atomare Operation mit User-Update (bei Fehlschlag rollback)
            UserVisit visit = new UserVisit();
            visit.setUser(user);
            visit.setMapObjectId(mapObjectId);
            visit.setMapObjectType(mapObjectType);
            visit.setPointsEarned(points);
            userVisitRepository.save(visit);
        }

        return user;
    }

    public Integer getUserScore(Long userId) {
        return userRepository.findById(userId)
                .map(user -> user.getTotalScore() != null ? user.getTotalScore() : 0)
                .orElse(0);
    }

    @Override
    public void onLocationVisited(LocationVisitEvent event) {
        addScoreToUser(event.user(), event.mapObjectId(), event.mapObjectType(), event.points());
    }

    public record MyScoreResponse(int score, int rank, int totalUsers) {}

    public MyScoreResponse getMyScore(Long userId) {
        List<User> byScoreDesc = userRepository.findAllByOrderByTotalScoreDesc();
        int rank = 1;
        for (User u : byScoreDesc) {
            if (u.getId().equals(userId)) {
                break;
            }
            rank++;
        }
        int score = getUserScore(userId);
        return new MyScoreResponse(score, rank, byScoreDesc.size());
    }

    public List<LeaderboardEntry> getWeeklyLeaderboard() {
        Instant startOfWeek = LocalDate.now(ZoneOffset.UTC)
                .with(DayOfWeek.MONDAY)
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant();

        List<UserVisit> weeklyVisits = userVisitRepository.findByVisitedAtAfter(startOfWeek);

        Map<Long, Integer> scoreByUserId = weeklyVisits.stream()
                .collect(Collectors.groupingBy(v -> v.getUser().getId(),
                        Collectors.summingInt(v -> v.getPointsEarned() != null ? v.getPointsEarned() : 0)));
        Map<Long, String> usernameByUserId = weeklyVisits.stream()
                .collect(Collectors.toMap(v -> v.getUser().getId(), v -> v.getUser().getUsername(), (a, b) -> a));

        List<LeaderboardEntry> leaderboard = new ArrayList<>();
        int rank = 1;
        for (var entry : scoreByUserId.entrySet().stream()
                .sorted(Map.Entry.<Long, Integer>comparingByValue().reversed())
                .toList()) {
            leaderboard.add(new LeaderboardEntry(rank++, usernameByUserId.get(entry.getKey()), entry.getValue()));
        }
        return leaderboard;
    }

    public List<LeaderboardEntry> getTopLeaderboard() {
        List<User> byScoreDesc = userRepository.findAllByOrderByTotalScoreDesc();

        List<LeaderboardEntry> leaderboard = new ArrayList<>();
        int rank = 1;
        for (User u : byScoreDesc.stream().limit(10).toList()) {
            int score = u.getTotalScore() != null ? u.getTotalScore() : 0;
            leaderboard.add(new LeaderboardEntry(rank++, u.getUsername(), score));
        }
        return leaderboard;
    }
}