package com.example.app.map;

import com.example.app.map.objects.*;
import com.example.app.security.JwtUtil;
import com.example.app.user.User;
import com.example.app.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.Collection;
import java.util.List;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class MapObjectService {
  private final OfficialBuildingRepository officialBuildingRepository;
  private final RestaurantRepository restaurantRepository;
  private final ParkRepository parkRepository;
  private final SightsRepository sightsRepository;
  private final UserService userService;
  private final JwtUtil jwtUtil;

  public List<? extends MapObjectInterface> getFilteredMapObjects(String category, Boolean isOpen, Boolean visited, Double minRating,
                                                                  String authHeader) {
    return Stream.of(officialBuildingRepository.findAll(),
                     restaurantRepository.findAll(),
                     parkRepository.findAll(),
                     sightsRepository.findAll())
                 .flatMap(Collection::stream)
                 .filter(obj -> filterCategory(obj, category))
                 .filter(obj -> filterRating(obj, minRating))
                 .filter(obj -> filterIsOpen(obj, isOpen))
                 .filter(obj -> filterVisited(obj, visited, authHeader))
                 .toList();
  }

  public FilterOptionsDTO getFilterOptions() {
    var dto = new FilterOptionsDTO();

    dto.categories = Stream.of(officialBuildingRepository.findAll(),
                               restaurantRepository.findAll(),
                               parkRepository.findAll(),
                               sightsRepository.findAll())
                           .flatMap(Collection::stream)
                           .map(MapObjectInterface::getCategory)
                           .distinct()
                           .toList();
    dto.maxRating = 5.0;
    return dto;
  }

  private boolean filterCategory(MapObjectInterface obj, String category) {
    if (category == null || category.isBlank()) {
      return true;
    }
    var categoryEnum = MapObjectType.valueOf(category);
    return obj.getCategory().equals(categoryEnum);
  }

  private boolean filterRating(MapObjectInterface obj, Double minRating) {
    if (minRating == null) {
      return true;
    }
    if (obj.getRating() == null) {
      return false;
    }
    return obj.getRating() >= minRating;
  }

  private boolean filterIsOpen(MapObjectInterface obj, Boolean isOpenFilter) {
    if (isOpenFilter == null || !isOpenFilter) {
      return true;
    }
    String openingHours = obj.getOpeningHours();
    if (openingHours == null || !openingHours.contains("-")) {
      return true; //always open
    }

    String[] parts = openingHours.split("-");
    String start = parts[0].trim();
    String end = parts[1].trim();

    LocalTime now = LocalTime.now();
    LocalTime open = LocalTime.parse(start);
    LocalTime close = LocalTime.parse(end);

    return now.isAfter(open) && now.isBefore(close);
  }

  private boolean filterVisited(MapObjectInterface obj, Boolean visited, String authHeader) {
    if (visited == null) {
      return true;
    }
    var user = getUserFromAuthHeader(authHeader);
    var isVisited = userService.hasVisited(user, obj.getId(), obj.getCategory());
    return isVisited == visited;
  }

  private User getUserFromAuthHeader(String authHeader) {
    if (authHeader.startsWith("Bearer ")) {
      authHeader = authHeader.substring(7);
    }
    var userId = jwtUtil.extractUserId(authHeader);
    try {
      var user = userService.getUser(userId);
      if (user.isEmpty()) {
        throw new IllegalArgumentException("No user found");
      } else {
        return user.get();
      }
    }
    catch (IllegalArgumentException e) {
      throw new IllegalArgumentException("No user found");
    }
  }
}
