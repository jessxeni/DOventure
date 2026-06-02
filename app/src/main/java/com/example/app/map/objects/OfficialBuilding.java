package com.example.app.map.objects;

import com.example.app.map.BuildingType;
import com.example.app.map.MapObjectInterface;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@RequiredArgsConstructor
@Entity
@Getter
@Setter
public class OfficialBuilding implements MapObjectInterface {
  @Id
  @GeneratedValue
  Long id;
  String name;
  String openingHours;
  String link;
  Double latitude;
  Double longitude;
  Double rating;
  int scorePoints;
  Boolean isAchievement;
  BuildingType type;
  String imageUrl;

  public String getCategory() { return "OFFICIAL_BUILDING"; }
}
