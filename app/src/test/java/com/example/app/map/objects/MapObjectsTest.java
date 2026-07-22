package com.example.app.map.objects;

import com.example.app.map.MapObjectType;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MapObjectsTest {

    @Test
    void officialBuildingGetCategory() {
        OfficialBuilding b = new OfficialBuilding();
        assertThat(b.getCategory()).isEqualTo(MapObjectType.OFFICIAL_BUILDING);
    }

    @Test
    void restaurantGetCategory() {
        Restaurant r = new Restaurant();
        assertThat(r.getCategory()).isEqualTo(MapObjectType.RESTAURANT);
    }

    @Test
    void parkGetCategory() {
        Park p = new Park();
        assertThat(p.getCategory()).isEqualTo(MapObjectType.PARK);
    }

    @Test
    void sightsGetCategory() {
        Sights s = new Sights();
        assertThat(s.getCategory()).isEqualTo(MapObjectType.SIGHT);
    }
}
