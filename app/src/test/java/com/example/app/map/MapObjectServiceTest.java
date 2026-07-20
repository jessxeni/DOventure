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
import com.example.app.user.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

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
}
