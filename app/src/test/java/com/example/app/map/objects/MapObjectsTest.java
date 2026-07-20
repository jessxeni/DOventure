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

    @Test
    void officialBuildingSettersAndGetters() {
        OfficialBuilding b = new OfficialBuilding();
        b.setName("Rathaus");
        b.setRating(4.5);
        b.setOpeningHours("08:00-17:00");
        b.setLatitude(48.0);
        b.setLongitude(11.0);
        b.setScorePoints(10);

        assertThat(b.getName()).isEqualTo("Rathaus");
        assertThat(b.getRating()).isEqualTo(4.5);
        assertThat(b.getOpeningHours()).isEqualTo("08:00-17:00");
        assertThat(b.getLatitude()).isEqualTo(48.0);
        assertThat(b.getLongitude()).isEqualTo(11.0);
        assertThat(b.getScorePoints()).isEqualTo(10);
    }

    @Test
    void restaurantSettersAndGetters() {
        Restaurant r = new Restaurant();
        r.setName("Cafe");
        r.setRating(3.8);
        r.setOpeningHours("09:00-22:00");

        assertThat(r.getName()).isEqualTo("Cafe");
        assertThat(r.getRating()).isEqualTo(3.8);
        assertThat(r.getOpeningHours()).isEqualTo("09:00-22:00");
    }

    @Test
    void parkSettersAndGetters() {
        Park p = new Park();
        p.setName("Stadtpark");
        p.setDogsLeashed(true);
        p.setAreaSize(5000.0);

        assertThat(p.getName()).isEqualTo("Stadtpark");
        assertThat(p.getDogsLeashed()).isTrue();
        assertThat(p.getAreaSize()).isEqualTo(5000.0);
    }

    @Test
    void sightsSettersAndGetters() {
        Sights s = new Sights();
        s.setName("Kirche");
        s.setRating(5.0);
        s.setScorePoints(25);

        assertThat(s.getName()).isEqualTo("Kirche");
        assertThat(s.getRating()).isEqualTo(5.0);
        assertThat(s.getScorePoints()).isEqualTo(25);
    }
}
