package com.example.app.map.objects;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SightsRepository extends JpaRepository<Sights, Long> {
    List<Sights> findAll();
}
