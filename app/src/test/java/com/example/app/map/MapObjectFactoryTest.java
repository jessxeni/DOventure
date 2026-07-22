package com.example.app.map;

import com.example.app.map.objects.*;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MapObjectFactoryTest {

    private final MapObjectFactory factory = new MapObjectFactory();

    @Test
    void createOfficialBuilding() {
        MapObjectInterface obj = factory.create(MapObjectType.OFFICIAL_BUILDING);
        assertThat(obj).isInstanceOf(OfficialBuilding.class);
        assertThat(obj.getCategory()).isEqualTo(MapObjectType.OFFICIAL_BUILDING);
    }

    @Test
    void createPark() {
        MapObjectInterface obj = factory.create(MapObjectType.PARK);
        assertThat(obj).isInstanceOf(Park.class);
        assertThat(obj.getCategory()).isEqualTo(MapObjectType.PARK);
    }

    @Test
    void createRestaurant() {
        MapObjectInterface obj = factory.create(MapObjectType.RESTAURANT);
        assertThat(obj).isInstanceOf(Restaurant.class);
        assertThat(obj.getCategory()).isEqualTo(MapObjectType.RESTAURANT);
    }

    @Test
    void createSight() {
        MapObjectInterface obj = factory.create(MapObjectType.SIGHT);
        assertThat(obj).isInstanceOf(Sights.class);
        assertThat(obj.getCategory()).isEqualTo(MapObjectType.SIGHT);
    }

    @Test
    void createCoversEveryMapObjectType() {
        for (MapObjectType type : MapObjectType.values()) {
            assertThat(factory.create(type).getCategory()).isEqualTo(type);
        }
    }
}
