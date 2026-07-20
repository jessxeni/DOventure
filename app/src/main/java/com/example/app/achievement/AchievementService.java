package com.example.app.achievement;

import com.example.app.user.User;
import com.example.app.user.UserRepository;
import com.example.app.user.UserVisit;
import com.example.app.user.UserVisitRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AchievementService {
    private final AchievementRepository achievementRepository;
    private final UserAchievementRepository userAchievementRepository;
    private final UserRepository userRepository;
    private final UserVisitRepository userVisitRepository;

    public AchievementService(
        AchievementRepository achievementRepository,
        UserAchievementRepository userAchievementRepository,
        UserRepository userRepository,
        UserVisitRepository userVisitRepository
    ) {
        this.achievementRepository = achievementRepository;
        this.userAchievementRepository = userAchievementRepository;
        this.userRepository = userRepository;
        this.userVisitRepository = userVisitRepository;
    }

    /**
     * Initialize default achievements on startup
     */
    @PostConstruct
    private void initializeAchievements() {
        if (achievementRepository.count() == 0) {
            Achievement[] defaultAchievements = {
                    new Achievement(null, "first_steps", "Erste Schritte", "Mache deinen ersten Besuch an einem Ort", "🎯", "Erkundung", 0, false),
                    new Achievement(null, "score_100", "Score Rookie", "Erreiche 100 Punkte", "⭐", "Score", 100, true),
                    new Achievement(null, "score_500", "Score Champion", "Erreiche 500 Punkte", "🏆", "Score", 500, true),
                    new Achievement(null, "score_1000", "Score Legend", "Erreiche 1000 Punkte", "👑", "Score", 1000, true),
                    new Achievement(null, "explorer", "Entdecker", "Besuche 10 verschiedene Orte", "🗺️", "Erkundung", 0, false),
                    new Achievement(null, "speedrunner", "Speedrunner", "Erreiche 200 Punkte an einem Tag", "⚡", "Aktivität", 0, false),
                    new Achievement(null, "consistent", "Regelmäßig", "Melde dich 7 Tage hintereinander an", "📅", "Aktivität", 0, false)
            };

            achievementRepository.saveAll(Arrays.asList(defaultAchievements));
        }
    }

    /**
     * Get all available achievements
     */
    public List<Achievement> getAllAchievements() {
        return achievementRepository.findAll();
    }

    /**
     * Get achievements for a specific user
     */
    public List<UserAchievement> getUserAchievements(Long userId) {
        return userAchievementRepository.findByUser_Id(userId);
    }

    /**
     * Check if user has an achievement
     */
    public boolean userHasAchievement(Long userId, Long achievementId) {
        return userAchievementRepository.findByUser_IdAndAchievement_Id(userId, achievementId).isPresent();
    }

    /**
     * Award an achievement to a user
     */
    public Optional<UserAchievement> awardAchievement(Long userId, Long achievementId) {
        if (userHasAchievement(userId, achievementId)) {
            // Already awarded
            return Optional.empty();
        }

        return achievementRepository.findById(achievementId)
            .flatMap(achievement -> userRepository.findById(userId)
                .map(user -> {
                    UserAchievement userAchievement = new UserAchievement();
                    userAchievement.setUser(user);
                    userAchievement.setAchievement(achievement);
                    userAchievement.setUnlockedAt(Instant.now());

                            return userAchievementRepository.save(userAchievement);
                        }));
    }

    public List<AchievementProgress> getAchievementsWithProgress(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        Set<Long> unlockedIds = userAchievementRepository.findByUser_Id(userId).stream()
                .map(ua -> ua.getAchievement().getId())
                .collect(Collectors.toSet());

        var visits = userVisitRepository.findByUser(user);

        return achievementRepository.findAll().stream()
                .map(a -> buildProgress(a, user, visits, unlockedIds.contains(a.getId())))
                .toList();
    }

    private AchievementProgress buildProgress(Achievement a, User user, List<UserVisit> visits, boolean manuallyUnlocked) {
        int requiredCount;
        int progress;
        boolean achieved;

        if (a.isGlobal() && a.getRequiredScore() > 0) {
            int score = user.getTotalScore() != null ? user.getTotalScore() : 0;
            requiredCount = a.getRequiredScore();
            progress = Math.min(score, requiredCount);
            achieved = manuallyUnlocked || score >= requiredCount;
        } else {
            switch (a.getCode()) {
                case "first_steps" -> {
                    requiredCount = 1;
                    progress = Math.min(visits.size(), requiredCount);
                    achieved = manuallyUnlocked || progress >= requiredCount;
                }
                case "explorer" -> {
                    requiredCount = 10;
                    int distinctLocations = (int) visits.stream()
                        .filter(v -> v.getMapObjectId() != null && v.getMapObjectType() != null)
                        .map(v -> v.getMapObjectId() + "|" + v.getMapObjectType())
                        .distinct()
                        .count();
                    progress = Math.min(distinctLocations, requiredCount);
                    achieved = manuallyUnlocked || distinctLocations >= requiredCount;
                }
                case "speedrunner" -> {
                    requiredCount = 200;
                    int maxDailyPoints = maxPointsInASingleDay(visits);
                    progress = Math.min(maxDailyPoints, requiredCount);
                    achieved = manuallyUnlocked || maxDailyPoints >= requiredCount;
                }
                case "consistent" -> {
                    requiredCount = 7;
                    int streak = longestVisitStreak(visits);
                    progress = Math.min(streak, requiredCount);
                    achieved = manuallyUnlocked || streak >= requiredCount;
                }
                default -> {
                    requiredCount = 1;
                    progress = manuallyUnlocked ? 1 : 0;
                    achieved = manuallyUnlocked;
                }
            }
        }

        if (achieved && !manuallyUnlocked) {
            awardAchievement(user.getId(), a.getId());
        }

        return new AchievementProgress(a.getCode(), a.getTitle(), a.getDescription(), a.getCategory(), requiredCount, progress, achieved);
    }

    private int maxPointsInASingleDay(List<UserVisit> visits) {
        return visits.stream()
            .filter(v -> v.getVisitedAt() != null)
            .collect(Collectors.groupingBy(
                v -> v.getVisitedAt().atZone(ZoneId.of("Europe/Berlin")).toLocalDate(),
                Collectors.summingInt(v -> v.getPointsEarned() != null ? v.getPointsEarned() : 0)
            ))
            .values().stream()
            .max(Integer::compareTo)
            .orElse(0);
    }

    private int longestVisitStreak(List<UserVisit> visits) {
        Set<LocalDate> days = new HashSet<>();
        for (var visit : visits) {
            if (visit.getVisitedAt() != null) {
                days.add(visit.getVisitedAt().atZone(ZoneId.of("Europe/Berlin")).toLocalDate());
            }
        }

        int longest = 0;
        for (LocalDate day : days) {
            if (!days.contains(day.minusDays(1))) {
                int current = 1;
                LocalDate next = day.plusDays(1);
                while (days.contains(next)) {
                    current++;
                    next = next.plusDays(1);
                }
                longest = Math.max(longest, current);
            }
        }
        return longest;
    }
}

