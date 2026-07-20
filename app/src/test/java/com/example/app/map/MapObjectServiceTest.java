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
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MapObjectServiceTest {

    @Mock
    private OfficialBuildingRepository officialBuildingRepository;

    @Mock
    private RestaurantRepository restaurantRepository;

    @Mock
    private ParkRepository parkRepository;

    @Mock
    private SightsRepository sightsRepository;

    @Mock
    private UserService userService;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private MapObjectService mapObjectService;

    @Test
    void getAllMapObjectsCombinesAllRepositoriesInOrder() {
        OfficialBuilding building = new OfficialBuilding();
        building.setName("Rathaus");
        Restaurant restaurant = new Restaurant();
        restaurant.setName("Cafe");
        Park park = new Park();
        park.setName("Park");
        Sights sight = new Sights();
        sight.setName("Kirche");

        when(officialBuildingRepository.findAll()).thenReturn(List.of(building));
        when(restaurantRepository.findAll()).thenReturn(List.of(restaurant));
        when(parkRepository.findAll()).thenReturn(List.of(park));
        when(sightsRepository.findAll()).thenReturn(List.of(sight));

        List<? extends MapObjectInterface> mapObjects = mapObjectService.getFilteredMapObjects(null, null, null, null, null);

        assertThat(mapObjects).extracting("name").containsExactly("Rathaus", "Cafe", "Park", "Kirche");
    }

    @Test
    void filterCategoryReturnsOnlyMatchingType() {
        OfficialBuilding building = new OfficialBuilding();
        building.setName("Rathaus");
        Restaurant restaurant = new Restaurant();
        restaurant.setName("Cafe");

        when(officialBuildingRepository.findAll()).thenReturn(List.of(building));
        when(restaurantRepository.findAll()).thenReturn(List.of(restaurant));
        when(parkRepository.findAll()).thenReturn(List.of());
        when(sightsRepository.findAll()).thenReturn(List.of());

        List<? extends MapObjectInterface> result = mapObjectService.getFilteredMapObjects("Restaurant", null, null, null, null);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getCategory()).isEqualTo("RESTAURANT");
    }

    @Test
    void filterRatingExcludesBelowMinRating() {
        OfficialBuilding high = new OfficialBuilding();
        high.setName("High");
        high.setRating(4.5);
        OfficialBuilding low = new OfficialBuilding();
        low.setName("Low");
        low.setRating(2.0);

        when(officialBuildingRepository.findAll()).thenReturn(List.of(high, low));
        when(restaurantRepository.findAll()).thenReturn(List.of());
        when(parkRepository.findAll()).thenReturn(List.of());
        when(sightsRepository.findAll()).thenReturn(List.of());

        List<? extends MapObjectInterface> result = mapObjectService.getFilteredMapObjects(null, null, null, 4.0, null);

        assertThat(result).extracting("name").containsExactly("High");
    }

    @Test
    void filterRatingExcludesNullRatingObjects() {
        OfficialBuilding withRating = new OfficialBuilding();
        withRating.setName("WithRating");
        withRating.setRating(3.0);
        OfficialBuilding noRating = new OfficialBuilding();
        noRating.setName("NoRating");
        noRating.setRating(null);

        when(officialBuildingRepository.findAll()).thenReturn(List.of(withRating, noRating));
        when(restaurantRepository.findAll()).thenReturn(List.of());
        when(parkRepository.findAll()).thenReturn(List.of());
        when(sightsRepository.findAll()).thenReturn(List.of());

        List<? extends MapObjectInterface> result = mapObjectService.getFilteredMapObjects(null, null, null, 2.0, null);

        assertThat(result).extracting("name").containsExactly("WithRating");
    }

    @Test
    void filterIsOpenFalseReturnsAllObjects() {
        OfficialBuilding building = new OfficialBuilding();
        building.setName("Rathaus");
        building.setOpeningHours("08:00-17:00");

        when(officialBuildingRepository.findAll()).thenReturn(List.of(building));
        when(restaurantRepository.findAll()).thenReturn(List.of());
        when(parkRepository.findAll()).thenReturn(List.of());
        when(sightsRepository.findAll()).thenReturn(List.of());

        List<? extends MapObjectInterface> result = mapObjectService.getFilteredMapObjects(null, false, null, null, null);

        assertThat(result).hasSize(1);
    }

    @Test
    void filterIsOpenTruePassesObjectsWithNoOpeningHours() {
        OfficialBuilding alwaysOpen = new OfficialBuilding();
        alwaysOpen.setName("AlwaysOpen");
        alwaysOpen.setOpeningHours(null);

        when(officialBuildingRepository.findAll()).thenReturn(List.of(alwaysOpen));
        when(restaurantRepository.findAll()).thenReturn(List.of());
        when(parkRepository.findAll()).thenReturn(List.of());
        when(sightsRepository.findAll()).thenReturn(List.of());

        List<? extends MapObjectInterface> result = mapObjectService.getFilteredMapObjects(null, true, null, null, null);

        assertThat(result).hasSize(1);
    }

    @Test
    void filterIsOpenTruePassesObjectsWithoutDash() {
        OfficialBuilding alwaysOpen = new OfficialBuilding();
        alwaysOpen.setName("AlwaysOpen");
        alwaysOpen.setOpeningHours("24/7");

        when(officialBuildingRepository.findAll()).thenReturn(List.of(alwaysOpen));
        when(restaurantRepository.findAll()).thenReturn(List.of());
        when(parkRepository.findAll()).thenReturn(List.of());
        when(sightsRepository.findAll()).thenReturn(List.of());

        List<? extends MapObjectInterface> result = mapObjectService.getFilteredMapObjects(null, true, null, null, null);

        assertThat(result).hasSize(1);
    }

    @Test
    void getFilterOptionsReturnsDistinctCategories() {
        OfficialBuilding b1 = new OfficialBuilding();
        OfficialBuilding b2 = new OfficialBuilding();
        Restaurant r = new Restaurant();

        when(officialBuildingRepository.findAll()).thenReturn(List.of(b1, b2));
        when(restaurantRepository.findAll()).thenReturn(List.of(r));
        when(parkRepository.findAll()).thenReturn(List.of());
        when(sightsRepository.findAll()).thenReturn(List.of());

        FilterOptionsDTO options = mapObjectService.getFilterOptions();

        assertThat(options.categories).containsExactlyInAnyOrder("OFFICIAL_BUILDING", "RESTAURANT");
        assertThat(options.maxRating).isEqualTo(5.0);
    }

    @Test
    void filterVisitedWithAuthHeaderFiltersCorrectly() {
        OfficialBuilding building = new OfficialBuilding();
        building.setName("Rathaus");
        building.setId(1L);
        User user = new User(1L, "alice", "alice@example.com", "Alice", "T", Instant.now(), 0, "hash");

        when(officialBuildingRepository.findAll()).thenReturn(List.of(building));
        when(restaurantRepository.findAll()).thenReturn(List.of());
        when(parkRepository.findAll()).thenReturn(List.of());
        when(sightsRepository.findAll()).thenReturn(List.of());
        when(jwtUtil.extractUserId("token")).thenReturn(1L);
        when(userService.getUser(1L)).thenReturn(Optional.of(user));
        when(userService.hasVisited(user, 1L, "OFFICIAL_BUILDING")).thenReturn(true);

        List<? extends MapObjectInterface> result = mapObjectService.getFilteredMapObjects(null, null, true, null, "Bearer token");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Rathaus");
    }
}
