package com.example.app.map;

public interface MapObjectInterface {
  Long getId();
  String getName();
  String getOpeningHours();
  String getLink();
  Double getLatitude();
  Double getLongitude();
  Double getRating();
  int getScorePoints();
  Boolean getIsAchievement();
  MapObjectType getCategory();
}
