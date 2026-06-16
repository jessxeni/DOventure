package com.example.app.score;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class ScoreController {

    private final LocationVisitService locationVisitService;
    private final ScoreService scoreService;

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

    public record VisitRequest(Long userId, Long mapObjectId, String mapObjectType, int points) {}
}
