package com.example.app.score;

import com.example.app.user.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ScoreService implements LocationVisitObserver {
  private final UserRepository userRepository;
  private final UserVisitRepository userVisitRepository;

  public void addScoreToUser(User user, Long mapObjectId, String mapObjectType, int points) {
    Optional<UserVisit> existingVisit = userVisitRepository.findByUserAndMapObjectIdAndMapObjectType(user, mapObjectId, mapObjectType);

    if (existingVisit.isEmpty()) {
      var currentScore = user.getTotalScore();
      user.setTotalScore(currentScore + points);
      userRepository.save(user);

      var visit = new UserVisit();
      visit.setUser(user);
      visit.setMapObjectId(mapObjectId);
      visit.setMapObjectType(mapObjectType);
      visit.setPointsEarned(points);
      userVisitRepository.save(visit);
    }
  }

  public int getUserScore(Long userId) {
    return userRepository.findById(userId).map(User::getTotalScore).orElse(0);
  }

  @Override
  public void onLocationVisited(LocationVisitEvent event) {
    addScoreToUser(event.user(), event.mapObjectId(), event.mapObjectType(), event.points());
  }
}