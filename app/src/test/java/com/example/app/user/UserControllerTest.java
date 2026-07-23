package com.example.app.user;

import com.example.app.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.util.Optional;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private UserController userController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(userController).build();
    }

    @Test
    void loginReturnsTokenForValidCredentials() throws Exception {
        User user = new User(7L, "alice", "alice@example.com", "Alice", "Tester", Instant.now(), 0, new BCryptPasswordEncoder().encode("secret"));
        when(userService.getByUsername("alice")).thenReturn(Optional.of(user));
        when(jwtUtil.generateToken("alice", 7L)).thenReturn("jwt-token");

        mockMvc.perform(post("/api/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"alice\",\"password\":\"secret\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt-token"))
                .andExpect(jsonPath("$.userId").value(7L))
                .andExpect(jsonPath("$.username").value("alice"))
                .andExpect(jsonPath("$.email").value("alice@example.com"));
        verify(jwtUtil).generateToken("alice", 7L);
    }

    @Test
    void loginRejectsWrongPassword() throws Exception {
        User user = new User(7L, "alice", "alice@example.com", "Alice", "Tester", Instant.now(), 0, new BCryptPasswordEncoder().encode("secret"));
        when(userService.getByUsername("alice")).thenReturn(Optional.of(user));

        mockMvc.perform(post("/api/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"alice\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized());
        verify(jwtUtil, never()).generateToken("alice", 7L);
    }

    @Test
    void loginRejectsMissingPassword() throws Exception {
        mockMvc.perform(post("/api/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"alice\"}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(userService);
        verifyNoInteractions(jwtUtil);
    }

    @Test
    void loginRejectsMissingUsername() throws Exception {
        mockMvc.perform(post("/api/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"password\":\"secret\"}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(userService);
        verifyNoInteractions(jwtUtil);
    }

    @Test
    void createUserReturnsCreatedUser() throws Exception {
        User created = new User(9L, "charlie", "charlie@example.com", "Charlie", "Tester", Instant.parse("2026-07-20T00:00:00Z"), 5, "hashed");
        when(userService.createUser(org.mockito.ArgumentMatchers.any(User.class))).thenReturn(created);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"charlie\",\"email\":\"charlie@example.com\",\"firstName\":\"Charlie\",\"lastName\":\"Tester\",\"totalScore\":5,\"password\":\"secret\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(9L))
                .andExpect(jsonPath("$.username").value("charlie"))
                .andExpect(jsonPath("$.email").value("charlie@example.com"));
    }

    @Test
    void updateUserReturnsUpdatedUser() throws Exception {
        User updated = new User(7L, "alice", "alice-new@example.com", "Alice", "Tester", Instant.parse("2026-07-20T00:00:00Z"), 10, "hashed-new");
        when(userService.updateUser(org.mockito.ArgumentMatchers.any(User.class))).thenReturn(Optional.of(updated));

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":7,\"username\":\"alice\",\"email\":\"alice-new@example.com\",\"firstName\":\"Alice\",\"lastName\":\"Tester\",\"totalScore\":10,\"password\":\"new-secret\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7L))
                .andExpect(jsonPath("$.email").value("alice-new@example.com"))
                .andExpect(jsonPath("$.totalScore").value(10));
    }
}
