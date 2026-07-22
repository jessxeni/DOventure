package com.example.app.score;

import com.example.app.achievement.AchievementProgress;
import com.example.app.achievement.AchievementService;
import com.example.app.map.MapObjectType;
import com.example.app.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class ScoreController {

    private final LocationVisitService locationVisitService;
    private final ScoreService scoreService;
    private final AchievementService achievementService;
    private final JwtUtil jwtUtil;

    @PostMapping("/visit")
    public ResponseEntity<Void> visitLocation(@RequestBody VisitRequest request) {
        locationVisitService.visitLocation(
                request.userId(), request.mapObjectId(), request.mapObjectType(), request.points()
        );
        return ResponseEntity.ok().build();
    }

    @GetMapping("/score/{userId}")
    public ResponseEntity<Integer> getScore(@PathVariable Long userId) {
        return ResponseEntity.ok(scoreService.getUserScore(userId));
    }

    @GetMapping("/score/me")
    public ResponseEntity<ScoreService.MyScoreResponse> getMyScore(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        Long userId = extractUserId(authHeader);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(scoreService.getMyScore(userId));
    }

    @GetMapping("/score/achievements")
    public ResponseEntity<List<AchievementProgress>> getMyAchievements(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        Long userId = extractUserId(authHeader);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(achievementService.getAchievementsWithProgress(userId));
    }

    @GetMapping("/score/leaderboard")
    public ResponseEntity<List<LeaderboardEntry>> getWeeklyLeaderboard() {
        return ResponseEntity.ok(scoreService.getWeeklyLeaderboard());
    }

    @GetMapping("/score/leaderboard/top10")
    public ResponseEntity<List<LeaderboardEntry>> getTopLeaderboard() {
        return ResponseEntity.ok(scoreService.getTopLeaderboard());
    }

    private Long extractUserId(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return null;
        }
        return jwtUtil.extractUserId(authHeader.substring(7));
    }

    public record VisitRequest(Long userId, Long mapObjectId, MapObjectType mapObjectType, int points) {}
}
