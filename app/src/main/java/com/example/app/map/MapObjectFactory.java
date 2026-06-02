package com.example.app.map;

import com.example.app.map.objects.*;
import org.springframework.stereotype.Component;

@Component
public class MapObjectFactory {

    public MapObjectInterface create(String category) {
        return switch (category.toUpperCase()) {
            case "OFFICIAL_BUILDING" -> new OfficialBuilding();
            case "PARK" -> new Park();
            case "RESTAURANT" -> new Restaurant();
            case "SIGHTS" -> new Sights();
            default -> throw new IllegalArgumentException("Unknown map object category: " + category);
        };
    }
}
