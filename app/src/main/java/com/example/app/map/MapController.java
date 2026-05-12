package com.example.app.map;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class MapController {

private final MapObjectService service;

  @GetMapping("/map")
  public ResponseEntity<List<? extends MapObjectInterface>> getMapObjects() {
    return ResponseEntity.ok(service.getAllMapObjects());
  }
}
