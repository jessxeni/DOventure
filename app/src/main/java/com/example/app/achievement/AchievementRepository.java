package com.example.app.achievement;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AchievementRepository extends JpaRepository<Achievement, Long> {
    @SuppressWarnings("unused")
    Optional<Achievement> findByCode(String code);
}

