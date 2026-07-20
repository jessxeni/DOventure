package com.example.app.score;

import com.example.app.map.MapObjectType;
import com.example.app.user.User;

public record LocationVisitEvent(User user, Long mapObjectId, MapObjectType mapObjectType, int points) {}
