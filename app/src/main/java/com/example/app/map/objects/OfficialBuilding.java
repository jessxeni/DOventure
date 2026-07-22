package com.example.app.map.objects;

import com.example.app.map.BuildingType;
import com.example.app.map.MapObjectInterface;
import com.example.app.map.MapObjectType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OfficialBuilding implements MapObjectInterface {
  @Id
  @GeneratedValue
  private Long id;
  private String name;
  private String openingHours;
  private String link;
  private Double latitude;
  private Double longitude;
  private Double rating;
  private int scorePoints;
  private Boolean isAchievement;
  private BuildingType type;
  private String imageUrl;

  public MapObjectType getCategory() { return MapObjectType.OFFICIAL_BUILDING; }
}
