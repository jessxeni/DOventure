package com.example.app.map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MapController {

private final MapObjectService service;

  @GetMapping("/map")
  public ResponseEntity<> getMapObjects() {
    return ResponseEntity.ok().build(service.getAllMapObjects());
  }
}
