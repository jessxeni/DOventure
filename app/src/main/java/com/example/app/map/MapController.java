package com.example.app.map;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/map")
public class MapController {

  private final MapObjectService service;

  @GetMapping()
  public ResponseEntity<List<? extends MapObjectInterface>> getFilteredMapObjects(@RequestHeader("Authorization") String authHeader,
                                                                                  @RequestParam(required = false) String category,
                                                                                  @RequestParam(required = false) Boolean isOpen,
                                                                                  @RequestParam(required = false) Boolean visited,
                                                                                  @RequestParam(required = false) Double rating) {
    return ResponseEntity.ok(service.getFilteredMapObjects(category, isOpen, visited, rating, authHeader));
  }


  @GetMapping("/filter-options")
  public ResponseEntity<FilterOptionsDTO> getFilterOptions() {
    return ResponseEntity.ok(service.getFilterOptions());
  }
}
