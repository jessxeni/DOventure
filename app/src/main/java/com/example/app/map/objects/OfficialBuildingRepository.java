package com.example.app.map.objects;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OfficialBuildingRepository extends JpaRepository<OfficialBuilding, Long> {
}
