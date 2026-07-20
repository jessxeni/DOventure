package com.example.app.user;

import com.example.app.map.MapObjectType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserVisitRepository extends JpaRepository<UserVisit, Long> {
  Optional<UserVisit> findByUserAndMapObjectIdAndMapObjectType(User user, Long mapObjectId, MapObjectType type);
  List<UserVisit> findByVisitedAtAfter(Instant since);
  List<UserVisit> findByUser(User user);
}