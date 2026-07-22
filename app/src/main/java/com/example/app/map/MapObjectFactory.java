package com.example.app.map;

import com.example.app.map.objects.*;
import org.springframework.stereotype.Component;

@Component
public class MapObjectFactory {

    public MapObjectInterface create(MapObjectType type) {
        return switch (type) {
            case OFFICIAL_BUILDING -> new OfficialBuilding();
            case PARK -> new Park();
            case RESTAURANT -> new Restaurant();
            case SIGHT -> new Sights();
        };
    }
}
