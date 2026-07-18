package com.example.app.achievement;

public record AchievementProgress(
        String id,
        String name,
        String description,
        String category,
        int requiredCount,
        int progress,
        boolean achieved
) {}
