package com.example.app.map;

import com.example.app.map.objects.*;
import com.example.app.security.JwtUtil;
import com.example.app.user.User;
import com.example.app.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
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
  private final Clock clock;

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
    if (openingHours == null || openingHours.isBlank()) {
      return true;
    }

    LocalDateTime now = LocalDateTime.now(clock);
    return isOpen(openingHours.trim(), now.getDayOfWeek(), now.toLocalTime());
  }

  private boolean isOpen(String openingHours, DayOfWeek day, LocalTime now) {
    if ("24/7".equalsIgnoreCase(openingHours)) {
      return true;
    }

    String[] parts = openingHours.split("\\s+");
    if (parts.length != 2) {
      return false;
    }

    boolean validDay = switch (parts[0]) {
      case "Mo-Fr" -> day != DayOfWeek.SATURDAY && day != DayOfWeek.SUNDAY;
      case "Mo-Su" -> true;
      default -> false;
    };

    String[] hours = parts[1].split("-");
    if (!validDay || hours.length != 2) {
      return false;
    }

    try {
      int openHour = Integer.parseInt(hours[0]);
      int closeHour = Integer.parseInt(hours[1]);

      if (openHour == 0 && closeHour == 24) {
        return true;
      }

      if (openHour < 0 || openHour > 23 || closeHour < 1 || closeHour > 24) {
        return false;
      }

      LocalTime open = LocalTime.of(openHour, 0);
      if (closeHour == 24) {
        return !now.isBefore(open);
      }

      LocalTime close = LocalTime.of(closeHour, 0);
      return !now.isBefore(open) && now.isBefore(close);
    } catch (NumberFormatException exception) {
      return false;
    }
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
    if (authHeader == null || authHeader.isBlank()) {
      throw new IllegalArgumentException("No user found");
    }

    String token = authHeader.startsWith("Bearer ") ? authHeader.substring(7) : authHeader;
    Long userId = jwtUtil.extractUserId(token);
    if (userId == null) {
      throw new IllegalArgumentException("No user found");
    }

    return userService.getUser(userId)
        .orElseThrow(() -> new IllegalArgumentException("No user found"));
  }
}
