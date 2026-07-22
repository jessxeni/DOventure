package com.example.app.map.objects;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MapObjectsTest {

    @Test
    void officialBuildingGetCategory() {
        OfficialBuilding b = new OfficialBuilding();
        assertThat(b.getCategory()).isEqualTo("OFFICIAL_BUILDING");
    }

    @Test
    void restaurantGetCategory() {
        Restaurant r = new Restaurant();
        assertThat(r.getCategory()).isEqualTo("RESTAURANT");
    }

    @Test
    void parkGetCategory() {
        Park p = new Park();
        assertThat(p.getCategory()).isEqualTo("PARK");
    }

    @Test
    void sightsGetCategory() {
        Sights s = new Sights();
        assertThat(s.getCategory()).isEqualTo("SIGHTS");
    }
}
