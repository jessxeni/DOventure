package com.example.app.score;

import com.example.app.map.MapObjectType;
import com.example.app.user.UserRepository;
import com.example.app.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LocationVisitService {

    private final UserRepository userRepository;
    private final List<LocationVisitObserver> observers;

    public void visitLocation(Long userId, Long mapObjectId, MapObjectType mapObjectType, int points) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
        LocationVisitEvent event = new LocationVisitEvent(user, mapObjectId, mapObjectType, points);
        observers.forEach(o -> o.onLocationVisited(event));
    }
}
