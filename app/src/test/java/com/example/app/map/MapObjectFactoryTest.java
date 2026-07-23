package com.example.app.map;

import com.example.app.map.objects.OfficialBuilding;
import com.example.app.map.objects.Park;
import com.example.app.map.objects.Restaurant;
import com.example.app.map.objects.Sights;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MapObjectFactoryTest {

    private final MapObjectFactory factory = new MapObjectFactory();

    @Test
    void createReturnsCorrectObjectType() {
        assertThat(factory.create(MapObjectType.OFFICIAL_BUILDING)).isInstanceOf(OfficialBuilding.class);
        assertThat(factory.create(MapObjectType.PARK)).isInstanceOf(Park.class);
        assertThat(factory.create(MapObjectType.RESTAURANT)).isInstanceOf(Restaurant.class);
        assertThat(factory.create(MapObjectType.SIGHT)).isInstanceOf(Sights.class);
    }
}

