package com.example.app.map;

import com.example.app.map.objects.*;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MapObjectFactoryTest {

    private final MapObjectFactory factory = new MapObjectFactory();

    @Test
    void createOfficialBuilding() {
        MapObjectInterface obj = factory.create("OFFICIAL_BUILDING");
        assertThat(obj).isInstanceOf(OfficialBuilding.class);
        assertThat(obj.getCategory()).isEqualTo("OFFICIAL_BUILDING");
    }

    @Test
    void createPark() {
        MapObjectInterface obj = factory.create("PARK");
        assertThat(obj).isInstanceOf(Park.class);
        assertThat(obj.getCategory()).isEqualTo("PARK");
    }

    @Test
    void createRestaurant() {
        MapObjectInterface obj = factory.create("RESTAURANT");
        assertThat(obj).isInstanceOf(Restaurant.class);
        assertThat(obj.getCategory()).isEqualTo("RESTAURANT");
    }

    @Test
    void createSights() {
        MapObjectInterface obj = factory.create("SIGHTS");
        assertThat(obj).isInstanceOf(Sights.class);
        assertThat(obj.getCategory()).isEqualTo("SIGHTS");
    }

    @Test
    void createUnknownCategoryThrowsException() {
        assertThatThrownBy(() -> factory.create("UNKNOWN"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("UNKNOWN");
    }

    @Test
    void createIsCaseInsensitive() {
        assertThat(factory.create("park")).isInstanceOf(Park.class);
        assertThat(factory.create("Restaurant")).isInstanceOf(Restaurant.class);
    }
}
