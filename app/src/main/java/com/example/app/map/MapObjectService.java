package com.example.app.map;

import com.example.app.map.objects.OfficialBuildingRepository;
import com.example.app.map.objects.RestaurantRepository;
import com.example.app.map.objects.ParkRepository;
import com.example.app.map.objects.SightsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class MapObjectService {
  private final OfficialBuildingRepository officialBuildingRepository;
  private final RestaurantRepository restaurantRepository;
  private final ParkRepository parkRepository;
  private final SightsRepository sightsRepository;

  public List<? extends MapObjectInterface> getAllMapObjects() {
    return Stream.of(
                           officialBuildingRepository.findAll(),
                           restaurantRepository.findAll(),
                           parkRepository.findAll(),
                           sightsRepository.findAll()
                 )
                 .flatMap(Collection::stream)
                 .toList();
  }
}
