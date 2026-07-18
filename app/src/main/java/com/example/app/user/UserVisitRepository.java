package com.example.app.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserVisitRepository extends JpaRepository<UserVisit, Long> {
  Optional<UserVisit> findByUserAndMapObjectIdAndMapObjectType(User user, Long mapObjectId, String type);
}