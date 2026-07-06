package com.example.app.achievement;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.Optional;

@Service
public class AchievementService {
    private final AchievementRepository achievementRepository;
    private final UserAchievementRepository userAchievementRepository;
    private final com.example.app.user.UserRepository userRepository;

    public AchievementService(AchievementRepository achievementRepository,
                              UserAchievementRepository userAchievementRepository,
                              com.example.app.user.UserRepository userRepository) {
        this.achievementRepository = achievementRepository;
        this.userAchievementRepository = userAchievementRepository;
        this.userRepository = userRepository;
    }

    /**
     * Initialize default achievements on startup
     */
    @PostConstruct
    private void initializeAchievements() {
        if (achievementRepository.count() == 0) {
            Achievement[] defaultAchievements = {
                    new Achievement(null, "first_steps", "Erste Schritte", "Mache deinen ersten Besuch an einem Ort", "🎯", 0, false),
                    new Achievement(null, "score_100", "Score Rookie", "Erreiche 100 Punkte", "⭐", 100, true),
                    new Achievement(null, "score_500", "Score Champion", "Erreiche 500 Punkte", "🏆", 500, true),
                    new Achievement(null, "score_1000", "Score Legend", "Erreiche 1000 Punkte", "👑", 1000, true),
                    new Achievement(null, "explorer", "Entdecker", "Besuche 10 verschiedene Orte", "🗺️", 0, false),
                    new Achievement(null, "speedrunner", "Speedrunner", "Erreiche 200 Punkte an einem Tag", "⚡", 0, false),
                    new Achievement(null, "consistent", "Regelmäßig", "Melde dich 7 Tage hintereinander an", "📅", 0, false)
            };

              achievementRepository.saveAll(java.util.Arrays.asList(defaultAchievements));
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
                            userAchievement.setUnlockedAt(java.time.Instant.now());

                            return userAchievementRepository.save(userAchievement);
                        }));
    }
}

