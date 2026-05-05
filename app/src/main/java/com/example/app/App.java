package com.example.app;

import com.example.app.map.BuildingType;
import com.example.app.map.objects.OfficialBuilding;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@RestController
public class App {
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
            repo.save(new OfficialBuilding("Rathaus", "Mo-Fr 8-18", "https://www.berlin.de/rathaus/", 52.518611, 13.376111, 4.5, 100, true, BuildingType.OFFICE));

        };
    }
}
