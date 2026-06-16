package com.example.app.score;

import com.example.app.user.User;
import com.example.app.user.UserRepository;
import com.example.app.user.UserVisit;
import com.example.app.user.UserVisitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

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
}