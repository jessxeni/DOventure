package com.example.app.achievement;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserAchievementRepository extends JpaRepository<UserAchievement, Long> {
    List<UserAchievement> findByUser_Id(Long userId);

    Optional<UserAchievement> findByUser_IdAndAchievement_Id(Long userId, Long achievementId);
}

