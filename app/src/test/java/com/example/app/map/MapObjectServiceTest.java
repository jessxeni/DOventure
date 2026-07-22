package com.example.app.map;

import com.example.app.map.objects.OfficialBuilding;
import com.example.app.map.objects.OfficialBuildingRepository;
import com.example.app.map.objects.Park;
import com.example.app.map.objects.ParkRepository;
import com.example.app.map.objects.Restaurant;
import com.example.app.map.objects.RestaurantRepository;
import com.example.app.map.objects.Sights;
import com.example.app.map.objects.SightsRepository;
import com.example.app.security.JwtUtil;
import com.example.app.user.User;
import com.example.app.user.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MapObjectServiceTest {

    private static final ZoneId ZONE = ZoneId.of("Europe/Berlin");

    @Mock private OfficialBuildingRepository officialBuildingRepository;
    @Mock private RestaurantRepository restaurantRepository;
    @Mock private ParkRepository parkRepository;
    @Mock private SightsRepository sightsRepository;
    @Mock private UserService userService;
    @Mock private JwtUtil jwtUtil;

    @Test
    void getFilteredMapObjectsCombinesRepositoryResults() {
        stubRepositories(List.of(building(1L, "Town Hall", null, "24/7")), List.of(restaurant(2L, "Cafe", 4.5)), List.of(park(3L, "Central Park", 4.0)), List.of(sight(4L, "Tower", 3.5)));

        List<? extends MapObjectInterface> result = serviceAt("2026-07-20T10:00:00").getFilteredMapObjects(null, null, null, null, null);

        assertThat(result).extracting(MapObjectInterface::getName).containsExactlyInAnyOrder("Town Hall", "Cafe", "Central Park", "Tower");
    }

    @Test
    void categoryFilterReturnsOnlyRequestedType() {
        stubRepositories(List.of(building(1L, "Town Hall", null, "24/7")), List.of(restaurant(2L, "Cafe", 4.5)), List.of());

        List<? extends MapObjectInterface> result = serviceAt("2026-07-20T10:00:00").getFilteredMapObjects("RESTAURANT", null, null, null, null);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getCategory()).isEqualTo(MapObjectType.RESTAURANT);
    }

    @Test
    void minimumRatingExcludesLowerRatings() {
        stubRepositories(List.of(), List.of(restaurant(1L, "Low", 2.0), restaurant(2L, "Equal", 3.0), restaurant(3L, "High", 4.0)), List.of());

        List<? extends MapObjectInterface> result = serviceAt("2026-07-20T10:00:00").getFilteredMapObjects(null, null, null, 3.0, null);

        assertThat(result).extracting(MapObjectInterface::getName).containsExactlyInAnyOrder("Equal", "High");
    }

    @Test
    void minimumRatingExcludesObjectsWithoutRating() {
        Restaurant unrated = restaurant(1L, "Unrated", null);
        stubRepositories(List.of(), List.of(unrated, restaurant(2L, "Rated", 4.0)), List.of());

        List<? extends MapObjectInterface> result = serviceAt("2026-07-20T10:00:00").getFilteredMapObjects(null, null, null, 3.0, null);

        assertThat(result).extracting(MapObjectInterface::getName).containsExactly("Rated");
    }

    @Test
    void withoutOpenFilterReturnsOpenAndClosedObjects() {
        stubRepositories(List.of(building(1L, "Closed", null, "Mo-Fr 8-18"), building(2L, "Open", null, "24/7")), List.of(), List.of());

        List<? extends MapObjectInterface> result = serviceAt("2026-07-20T22:00:00").getFilteredMapObjects(null, null, null, null, null);

        assertThat(result).extracting(MapObjectInterface::getName).containsExactlyInAnyOrder("Closed", "Open");
    }

    @Test
    void openFilterTreatsTwentyFourSevenAsOpen() {
        stubRepositories(List.of(building(1L, "Open", null, "24/7")), List.of(), List.of());

        List<? extends MapObjectInterface> result = serviceAt("2026-07-18T03:00:00").getFilteredMapObjects(null, true, null, null, null);

        assertThat(result).hasSize(1);
    }

    @Test
    void openFilterTreatsWeekdayScheduleAsOpenDuringHours() {
        stubRepositories(List.of(building(1L, "Office", null, "Mo-Fr 8-18")), List.of(), List.of());

        List<? extends MapObjectInterface> result = serviceAt("2026-07-20T10:00:00").getFilteredMapObjects(null, true, null, null, null);

        assertThat(result).hasSize(1);
    }

    @Test
    void openFilterTreatsWeekdayScheduleAsClosedOutsideHours() {
        stubRepositories(List.of(building(1L, "Office", null, "Mo-Fr 8-18")), List.of(), List.of());

        List<? extends MapObjectInterface> result = serviceAt("2026-07-21T20:00:00").getFilteredMapObjects(null, true, null, null, null);

        assertThat(result).isEmpty();
    }

    @Test
    void openFilterTreatsWeekdayScheduleAsClosedOnWeekend() {
        stubRepositories(List.of(building(1L, "Office", null, "Mo-Fr 8-18")), List.of(), List.of());

        List<? extends MapObjectInterface> result = serviceAt("2026-07-18T10:00:00").getFilteredMapObjects(null, true, null, null, null);

        assertThat(result).isEmpty();
    }

    @Test
    void openFilterTreatsClosingHourTwentyFourAsEndOfDay() {
        stubRepositories(List.of(building(1L, "Evening Place", null, "Mo-Su 8-24")), List.of(), List.of());

        List<? extends MapObjectInterface> result = serviceAt("2026-07-20T10:00:00").getFilteredMapObjects(null, true, null, null, null);

        assertThat(result).hasSize(1);
    }

    @Test
    void openFilterTreatsMalformedHoursAsClosed() {
        stubRepositories(List.of(building(1L, "Broken", null, "not-hours")), List.of(), List.of());

        List<? extends MapObjectInterface> result = serviceAt("2026-07-20T10:00:00").getFilteredMapObjects(null, true, null, null, null);

        assertThat(result).isEmpty();
    }

    @Test
    void visitedTrueReturnsVisitedObjects() {
        User user = user();
        OfficialBuilding visited = building(1L, "Visited", null, "24/7");
        OfficialBuilding unvisited = building(2L, "Unvisited", null, "24/7");
        stubRepositories(List.of(visited, unvisited), List.of(), List.of());
        when(jwtUtil.extractUserId("token")).thenReturn(1L);
        when(userService.getUser(1L)).thenReturn(java.util.Optional.of(user));
        when(userService.hasVisited(user, 1L, MapObjectType.OFFICIAL_BUILDING)).thenReturn(true);
        when(userService.hasVisited(user, 2L, MapObjectType.OFFICIAL_BUILDING)).thenReturn(false);

        List<? extends MapObjectInterface> result = serviceAt("2026-07-20T10:00:00").getFilteredMapObjects(null, null, true, null, "Bearer token");

        assertThat(result).extracting(MapObjectInterface::getName).containsExactly("Visited");
    }

    @Test
    void visitedFalseReturnsUnvisitedObjects() {
        User user = user();
        Park visited = park(1L, "Visited Park", 4.0);
        Park unvisited = park(2L, "Unvisited Park", 4.0);
        stubRepositories(List.of(), List.of(), List.of(visited, unvisited));
        when(jwtUtil.extractUserId("token")).thenReturn(1L);
        when(userService.getUser(1L)).thenReturn(java.util.Optional.of(user));
        when(userService.hasVisited(user, 1L, MapObjectType.PARK)).thenReturn(true);
        when(userService.hasVisited(user, 2L, MapObjectType.PARK)).thenReturn(false);

        List<? extends MapObjectInterface> result = serviceAt("2026-07-20T10:00:00").getFilteredMapObjects(null, null, false, null, "Bearer token");

        assertThat(result).extracting(MapObjectInterface::getName).containsExactly("Unvisited Park");
    }

    @Test
    void visitedFilterRejectsMissingOrInvalidUserId() {
        stubRepositories(List.of(building(1L, "Town Hall", null, "24/7")), List.of(), List.of());
        when(jwtUtil.extractUserId("token")).thenReturn(null);

        assertThatThrownBy(() -> serviceAt("2026-07-20T10:00:00").getFilteredMapObjects(null, null, true, null, "Bearer token"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("No user found");
    }

    @Test
    void filterOptionsContainDistinctCategories() {
        stubRepositories(List.of(building(1L, "Town Hall", null, "24/7")), List.of(restaurant(2L, "Cafe", 4.5)), List.of(park(3L, "Park", 4.0), park(4L, "Park 2", 4.1)), List.of(sight(5L, "Tower", 3.5)));

        FilterOptionsDTO options = serviceAt("2026-07-20T10:00:00").getFilterOptions();

        assertThat(options.categories).containsExactlyInAnyOrder(MapObjectType.OFFICIAL_BUILDING, MapObjectType.RESTAURANT, MapObjectType.PARK, MapObjectType.SIGHT);
    }

    private void stubRepositories(List<OfficialBuilding> buildings, List<Restaurant> restaurants, List<Park> parks, List<Sights> sights) {
        when(officialBuildingRepository.findAll()).thenReturn(buildings);
        when(restaurantRepository.findAll()).thenReturn(restaurants);
        when(parkRepository.findAll()).thenReturn(parks);
        when(sightsRepository.findAll()).thenReturn(sights);
    }

    private void stubRepositories(List<OfficialBuilding> buildings, List<Restaurant> restaurants, List<Park> parks) {
        stubRepositories(buildings, restaurants, parks, List.of());
    }


    private MapObjectService serviceAt(String localDateTime) {
        Instant instant = LocalDateTime.parse(localDateTime).atZone(ZONE).toInstant();
        return new MapObjectService(officialBuildingRepository, restaurantRepository, parkRepository, sightsRepository, userService, jwtUtil, Clock.fixed(instant, ZONE));
    }

    private OfficialBuilding building(long id, String name, Double rating, String openingHours) {
        OfficialBuilding object = new OfficialBuilding();
        object.setId(id);
        object.setName(name);
        object.setRating(rating);
        object.setOpeningHours(openingHours);
        return object;
    }

    private Restaurant restaurant(long id, String name, Double rating) {
        Restaurant object = new Restaurant();
        object.setId(id);
        object.setName(name);
        object.setRating(rating);
        object.setOpeningHours("24/7");
        return object;
    }

    private Park park(long id, String name, Double rating) {
        Park object = new Park();
        object.setId(id);
        object.setName(name);
        object.setRating(rating);
        object.setOpeningHours("24/7");
        return object;
    }

    private Sights sight(long id, String name, Double rating) {
        Sights object = new Sights();
        object.setId(id);
        object.setName(name);
        object.setRating(rating);
        object.setOpeningHours("24/7");
        return object;
    }

    private User user() {
        return new User(1L, "alice", "alice@example.com", "Alice", "Tester", Instant.parse("2026-07-20T00:00:00Z"), 0, "hash");
    }
}
