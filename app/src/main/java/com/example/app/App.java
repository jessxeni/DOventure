package com.example.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.CommandLineRunner;
import com.example.app.usermanagment.UserRepository;
import com.example.app.usermanagment.User;
import java.time.Instant;
// UUID not needed for seeding; let JPA generate the id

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

    @Bean
    CommandLineRunner seed(UserRepository userRepository) {
        return args -> {
            try {
                if (userRepository.findByUsername("jdoe").isEmpty()) {
                    // let JPA generate the id by passing null
                    User u = new User(null, "jdoe", "jdoe@example.com", "John", "Doe", Instant.now());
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
}
