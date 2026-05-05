package com.example.app.map.objects;

import com.example.app.map.MapObjectInterface;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.util.List;

@RequiredArgsConstructor
@Entity
@Getter
@Setter
public class Park implements MapObjectInterface {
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
  String description;
  Boolean dogsLeashed;
  Double areaSize;
  List<String> events;

  public Park(Long id, String name, String openingHours, String link, Double latitude, Double longitude, Double rating, int scorePoints,
              Boolean isAchievement, String description, Boolean dogsLeashed, Double areaSize, List<String> events) {
    this.id = id;
    this.name = name;
    this.openingHours = openingHours;
    this.link = link;
    this.latitude = latitude;
    this.longitude = longitude;
    this.rating = rating;
    this.scorePoints = scorePoints;
    this.isAchievement = isAchievement;
    this.description = description;
    this.dogsLeashed = dogsLeashed;
    this.areaSize = areaSize;
    this.events = events;
  }
}
