package com.example.app;

import com.example.app.map.BuildingType;
import com.example.app.map.objects.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@RestController
@RequiredArgsConstructor
public class App {

    private final OfficialBuildingRepository officialBuildingRepository;
    private final RestaurantRepository restaurantRepository;

    @GetMapping("/api/hello")
    public MessageResponse hello() {
        return new MessageResponse("Replace this starter module with your project implementation.");
    }

    public static void main(String[] args) {
        System.out.println("App!");
        SpringApplication.run(App.class, args);
    }

    public record MessageResponse(String message) {
    }

    @Bean
    CommandLineRunner seed() {
        return args -> {
            var bahnhof = new OfficialBuilding();
            bahnhof.setName("Dortmund Hauptbahnhof");
            bahnhof.setOpeningHours("Mo-Su 0-24");
            bahnhof.setLink("https://www.bahnhof.de/bahnhof-de/bahnhof/Dortmund-1028728");
            bahnhof.setLatitude(51.5177);
            bahnhof.setLongitude(7.4594);
            bahnhof.setRating(4.0);
            bahnhof.setScorePoints(200);
            bahnhof.setIsAchievement(true);
            bahnhof.setType(BuildingType.TRAIN_STATION);
            officialBuildingRepository.save(bahnhof);
//            officialBuildingRepository.save(new OfficialBuilding("Dortmunder Rathaus", "Mo-Fr 8-18", "https://www.dortmund.de/rathaus/", 51.5142, 7.4653, 4.5, 100, true, BuildingType.OFFICE));
//            repo.save(new Park("Westfalenpark", "Mo-Su 6-22", "https://www.dortmund.de/westfalenpark/", 51.4908, 7.4542, 4.7, 300, true));
//            repo.save(new Park("Rombergpark", "Mo-Su 6-22", "https://www.dortmund.de/rombergpark/", 51.5167, 7.4667, 4.6, 150, true));
//            restaurantRepository.save(new Restaurant("Dortmunder U", "Mo-Su 10-22", "https://www.dortmunder-u.de/", 51.5145, 7.4650, 4.3, 250, true));
//            restaurantRepository.save(new Restaurant("Brauerei Zum Uerige", "Mo-Su 11-23", "https://www.uerige.de/", 51.5150, 7.4655, 4.4, 300, true));
//            repo.save(new Sights("Reinoldikirche", "Mo-Su 9-18", "https://www.dortmund.de/reinoldikirche/", 51.5155, 7.4658, 4.2, 120, true));
//            repo.save(new Sights("Florianturm", "Mo-Su 10-20", "https://www.dortmund.de/florianturm/", 51.4900, 7.4545, 4.5, 180, true));
        };
    }
}
