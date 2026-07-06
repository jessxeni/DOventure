package com.example.app.achievement;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

@RestController
@RequestMapping("/api/achievements")
public class AchievementController {
    private final AchievementService achievementService;

    public AchievementController(AchievementService achievementService) {
        this.achievementService = achievementService;
    }

    /**
     * Get all available achievements
     */
    @GetMapping
    public ResponseEntity<List<Achievement>> getAllAchievements() {
        return ResponseEntity.ok(achievementService.getAllAchievements());
    }

    /**
     * Get achievements for a specific user
     * Returns detailed info about which achievements the user has unlocked
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<AchievementUserResponse>> getUserAchievements(@PathVariable Long userId) {
        List<UserAchievement> userAchievements = achievementService.getUserAchievements(userId);
        List<AchievementUserResponse> responses = userAchievements.stream()
                .map(ua -> new AchievementUserResponse(
                        ua.getAchievement().getId(),
                        ua.getAchievement().getCode(),
                        ua.getAchievement().getTitle(),
                        ua.getAchievement().getDescription(),
                        ua.getAchievement().getIcon(),
                        ua.getAchievement().getRequiredScore(),
                        ua.getUnlockedAt()
                ))
                .toList();
        return ResponseEntity.ok(responses);
    }

    /**
     * Award an achievement to a user
     */
    @PostMapping("/{achievementId}/user/{userId}")
    public ResponseEntity<Void> awardAchievement(
            @PathVariable Long userId,
            @PathVariable Long achievementId) {
        if (achievementService.userHasAchievement(userId, achievementId)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        return achievementService.awardAchievement(userId, achievementId)
                .<ResponseEntity<Void>>map(ignored -> ResponseEntity.ok().build())
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * Record to send achievement info with unlock date to frontend
     */
    public record AchievementUserResponse(
            Long id,
            @JsonProperty("key") String code,
            String title,
            String description,
            String icon,
            Integer requiredScore,
            Instant unlockedAt
    ) {}
}

