package com.example.app.user;

import com.example.app.security.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;


@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userManagement;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public UserController(UserService userManagement, JwtUtil jwtUtil) {
        this.userManagement = userManagement;
        this.jwtUtil = jwtUtil;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    @GetMapping
    public List<User> listUsers() {
        return userManagement.getAllUsers();
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUser(@PathVariable Long id) {
        return userManagement.getUser(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<User> createUser(@RequestBody User user) {
        User created = userManagement.createUser(user);
        URI location = URI.create("/api/users/" + created.getId());
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping
    public ResponseEntity<User> updateUser(@RequestBody User user) {
        return userManagement.updateUser(user)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        return userManagement.deleteUser(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest loginRequest) {
        if (loginRequest.getUsername() == null || loginRequest.getPassword() == null) {
            return ResponseEntity.badRequest().build();
        }

        return userManagement.getByUsername(loginRequest.getUsername())
                .filter(user -> user.getPassword() != null
                        && !user.getPassword().isBlank()
                        && passwordEncoder.matches(loginRequest.getPassword(), user.getPassword()))
                .map(user -> {
                    String token = jwtUtil.generateToken(user.getUsername(), user.getId());
                    LoginResponse response = new LoginResponse(token, user.getId(), user.getUsername(), user.getEmail());
                    return ResponseEntity.ok(response);
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }

    private record ScoreboardEntry(Long id, String username, Integer totalScore) {}

    @GetMapping("/scoreboard/top10")
    public ResponseEntity<List<ScoreboardEntry>> getScoreboard() {
        List<ScoreboardEntry> topUsers = userManagement.getTopScores().stream()
                .map(u -> new ScoreboardEntry(u.getId(), u.getUsername(), u.getTotalScore() != null ? u.getTotalScore() : 0))
                .toList();
        return ResponseEntity.ok(topUsers);
    }
}

