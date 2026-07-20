package com.example.app.user;

public record LoginResponse(String token, Long userId, String username, String email) {}

