package com.example.app;

import com.example.app.map.BuildingType;
import com.example.app.map.objects.*;
import com.example.app.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import com.example.app.user.User;
import java.time.Instant;
// UUID not needed for seeding; let JPA generate the id

import java.util.List;

@SpringBootApplication
@RestController
@RequiredArgsConstructor
public class App {

    private final OfficialBuildingRepository officialBuildingRepository;
    private final RestaurantRepository restaurantRepository;
    private final ParkRepository parkRepository;
    private final SightsRepository sightsRepository;

    @GetMapping("/api/hello")
    public MessageResponse hello() {
        return new MessageResponse("Replace this starter module with your project implementation.");
    }

    public static void main(String[] args) {
        System.out.println("App!");
        SpringApplication.run(App.class, args);
    }

    @Bean
    CommandLineRunner seedUser(UserRepository userRepository) {
        return args -> {
            try {
                //Test User 1
                if (userRepository.findByUsername("test1").isEmpty()) {
                    BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
                    User u = new User(null, "test1", "test1@example.com", "test", "testName", Instant.now(), 0, passwordEncoder.encode("test1"));
                    userRepository.save(u);
                }
                //Test User 2
                if (userRepository.findByUsername("testUser2").isEmpty()) {
                    BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
                    User u = new User(null, "test2", "test2@example.com", "test2", "testName2", Instant.now(), 0, passwordEncoder.encode("test2"));
                    userRepository.save(u);
                }

                //Admin, but no extra rights
                if (userRepository.findByUsername("admin").isEmpty()) {
                    BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
                    User u = new User(null, "admin", "admin@example.com", "admin", "adminLastName", Instant.now(), 0, passwordEncoder.encode("admin"));
                    userRepository.save(u);
                }
            } catch (Exception ex) {
                // avoid failing startup/tests due to seeding race/optimistic lock issues
                System.err.println("Warning: could not seed sample user: " + ex.getMessage());
            }
        };
    }

    public record MessageResponse(String message) {
    }

    @Bean
    CommandLineRunner seed() {
        return args -> {
            var bahnhof = new OfficialBuilding();
            bahnhof.setName("Dortmund Hauptbahnhof");
            bahnhof.setOpeningHours("Mo-Su 0-24");
            bahnhof.setLink("https://www.bahnhof.de/dortmund-hbf");
            bahnhof.setLatitude(51.5177);
            bahnhof.setLongitude(7.4594);
            bahnhof.setRating(4.0);
            bahnhof.setScorePoints(200);
            bahnhof.setIsAchievement(true);
            bahnhof.setType(BuildingType.TRAIN_STATION);
            bahnhof.setImageUrl("https://www.bahnhof.de/cms/images/10a75674-2c5f-4624-bec7-135d3c7affeb");
            officialBuildingRepository.save(bahnhof);
            var rathaus = new OfficialBuilding();
            rathaus.setName("Dortmunder Rathaus");
            rathaus.setOpeningHours("Mo-Fr 8-18");
            rathaus.setLink("https://www.dortmund.de/rathaus/");
            rathaus.setLatitude(51.511440085429626);
            rathaus.setLongitude(7.465622580430636);
            rathaus.setRating(4.5);
            rathaus.setScorePoints(100);
            rathaus.setIsAchievement(true);
            rathaus.setType(BuildingType.OFFICE);
            rathaus.setImageUrl("https://upload.wikimedia.org/wikipedia/commons/7/70/Dortmund_Rathaus_IMGP6046.jpg");
            officialBuildingRepository.save(rathaus);
            var westfalenpark = new Park();
            westfalenpark.setName("Westfalenpark");
            westfalenpark.setOpeningHours("Mo-Su 6-22");
            westfalenpark.setLink("https://www.dortmund.de/themen/freizeit-und-kultur/parks-seen-und-zoo/westfalenpark/");
            westfalenpark.setLatitude(51.49562483372729);
            westfalenpark.setLongitude(7.478634105894857);
            westfalenpark.setRating(4.7);
            westfalenpark.setScorePoints(300);
            westfalenpark.setIsAchievement(true);
            westfalenpark.setDescription("");
            westfalenpark.setImageUrl("https://upload.wikimedia.org/wikipedia/commons/3/33/Westfalenpark_Dortmund%2C_Teich_am_Eingang.jpg");
            westfalenpark.setDogsLeashed(false);
            westfalenpark.setAreaSize(700000.0);
            westfalenpark.setEvents(List.of("Schaustelle Baustelle I","Dortmunder Kaspertheater", "Flo(h)rian Trödelmarkt"));
            parkRepository.save(westfalenpark);
            var rombergpark = new Park();
            rombergpark.setName("Rombergpark");
            rombergpark.setOpeningHours("Mo-Su 6-22");
            rombergpark.setLink("https://www.dortmund.de/themen/freizeit-und-kultur/parks-seen-und-zoo/botanischer-garten-rombergpark/");
            rombergpark.setLatitude(51.478077685195146);
            rombergpark.setLongitude(7.466094330601357);
            rombergpark.setRating(4.6);
            rombergpark.setScorePoints(150);
            rombergpark.setIsAchievement(true);
            rombergpark.setDescription("");
            rombergpark.setImageUrl("https://www.dortmund.de/dortmund/projekte/dortmund-erleben/botanischer-garten-rombergpark/bilder/homepage-standard-bilder/stoffregenallee_01_bgr_w632h576.webp");
            rombergpark.setDogsLeashed(false);
            rombergpark.setAreaSize(680000.0);
            rombergpark.setEvents(List.of("Festgottesdienst zu Fronleichnam"));
            parkRepository.save(rombergpark);
            var dortmunderU = new Restaurant();
            dortmunderU.setName("Dortmunder U");
            dortmunderU.setOpeningHours("Mo-Su 10-22");
            dortmunderU.setLink("https://dortmunder-u.de/");
            dortmunderU.setLatitude(51.5150117418132);
            dortmunderU.setLongitude(7.453323565969173);
            dortmunderU.setRating(4.3);
            dortmunderU.setScorePoints(250);
            dortmunderU.setIsAchievement(true);
            dortmunderU.setMenu("");
            dortmunderU.setImageUrl("https://dortmunder-u.de/wp-content/uploads/2022/05/Dortmunder-U-Allgemein-4.jpg");
            restaurantRepository.save(dortmunderU);
            var uerige = new Restaurant();
            uerige.setName("Gyros & More");
            uerige.setOpeningHours("Mo-Su 11-23");
            uerige.setLink("https://www.thiergalerie.de/gastronomie/gyros-more/");
            uerige.setLatitude(51.51300620926022);
            uerige.setLongitude(7.45935380952852);
            uerige.setRating(4.4);
            uerige.setScorePoints(300);
            uerige.setIsAchievement(true);
            uerige.setMenu("");
            restaurantRepository.save(uerige);
            var reinoldikirche = new Sights();
            reinoldikirche.setName("Reinoldikirche");
            reinoldikirche.setOpeningHours("Mo-Su 9-18");
            reinoldikirche.setLink("https://www.sanktreinoldi.de/start");
            reinoldikirche.setLatitude(51.514688917542);
            reinoldikirche.setLongitude(7.46715045270912);
            reinoldikirche.setRating(4.2);
            reinoldikirche.setScorePoints(120);
            reinoldikirche.setIsAchievement(true);
            reinoldikirche.setDescription("");
            reinoldikirche.setImageUrl("https://www.sanktreinoldi.de/fileadmin/_processed_/a/b/csm_bauwerk_01_L_b4bb72109a.jpg");
            sightsRepository.save(reinoldikirche);
            var florianturm = new Sights();
            florianturm.setName("Florianturm");
            florianturm.setOpeningHours("Mo-Su 10-20");
            florianturm.setLink("https://www.dortmund.de/themen/freizeit-und-kultur/parks-seen-und-zoo/westfalenpark/der-park/florianturm/");
            florianturm.setLatitude(51.49663322673436);
            florianturm.setLongitude(7.47651856118577);
            florianturm.setRating(4.5);
            florianturm.setScorePoints(180);
            florianturm.setIsAchievement(true);
            florianturm.setDescription("");
            florianturm.setImageUrl("https://www.dortmund.de/dortmund/projekte/dortmund-erleben/westfalenpark/bilder/der-park/florianturm-westfalenpark-dortmund-skyline_w632h576.webp");
            sightsRepository.save(florianturm);
        };
    }
}
