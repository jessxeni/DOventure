package com.example.app.score;

import com.example.app.user.User;

public record LocationVisitEvent(User user, Long mapObjectId, String mapObjectType, int points) {}
