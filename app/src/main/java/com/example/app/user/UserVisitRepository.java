package com.example.app.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserVisitRepository extends JpaRepository<UserVisit, Long> {
    List<UserVisit> findByUser(User user);
    Optional<UserVisit> findByUserAndMapObjectIdAndMapObjectType(User user, Long mapObjectId, String type);
    List<UserVisit> findByVisitedAtAfter(Instant since);
}